package com.doj0.e_commerce_api.inventory.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.inventory.InsufficientStockException;
import com.doj0.e_commerce_api.common.exception.custom.inventory.InvalidInventoryQuantityException;
import com.doj0.e_commerce_api.common.exception.custom.inventory.InventoryNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.stock_movement.InvalidStockMovementException;
import com.doj0.e_commerce_api.inventory.dto.request.InventorySearchRequest;
import com.doj0.e_commerce_api.inventory.dto.request.UpdateInventoryRequest;
import com.doj0.e_commerce_api.inventory.entity.Inventory;
import com.doj0.e_commerce_api.inventory.repository.InventoryRepository;
import com.doj0.e_commerce_api.inventory.specification.InventorySpecification;
import com.doj0.e_commerce_api.stock_movement.entity.StockMovement;
import com.doj0.e_commerce_api.stock_movement.enums.MovementType;
import com.doj0.e_commerce_api.stock_movement.repository.StockMovementRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminInventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;

    public Page<Inventory> getInventories(
        InventorySearchRequest req
    ) {
        Specification<Inventory> spec =
            (root, query, cb) -> cb.conjunction();

        if (req.getProductId() != null) {
            spec = spec.and(
                InventorySpecification.hasProduct(req.getProductId())
            );
        }

        if (req.getMinQuantityOnHand() != null) {
            spec = spec.and(
                InventorySpecification.minQuantityOnHand(
                    req.getMinQuantityOnHand()
                )
            );
        }

        if (req.getMaxQuantityOnHand() != null) {
            spec = spec.and(
                InventorySpecification.maxQuantityOnHand(
                    req.getMaxQuantityOnHand()
                )
            );
        }

        if (req.getMinReservedQuantity() != null) {
            spec = spec.and(
                InventorySpecification.minReservedQuantity(
                    req.getMinReservedQuantity()
                )
            );
        }

        if (req.getMaxReservedQuantity() != null) {
            spec = spec.and(
                InventorySpecification.maxReservedQuantity(
                    req.getMaxReservedQuantity()
                )
            );
        }

        Pageable pageable = PageRequest.of(
            req.getPage(),
            req.getSize(),
            Sort.by(
                req.getDirection(),
                req.getSortBy().getField()
            )
        );

        return inventoryRepository.findAll(spec, pageable);
    }

    public Inventory getInventoryById(UUID id) {
        return inventoryRepository.findById(id)
            .orElseThrow(() ->
                new InventoryNotFoundException("Inventory not found")
            );
    }

    @Transactional
    public Inventory stockIn(
        UUID id,
        UpdateInventoryRequest req
    ) {
        int quantity = req.getQuantity();
        String reason = req.getReason();

        validateMovementInput(quantity, reason);

        Inventory inventory = getInventoryForUpdate(id);

        inventory.setQuantityOnHand(
            inventory.getQuantityOnHand() + quantity
        );

        saveMovement(
            inventory,
            MovementType.STOCK_IN,
            quantity,
            req.getReferenceId(),
            reason
        );

        return inventory;
    }

    @Transactional
    public Inventory stockOut(
        UUID id,
        UpdateInventoryRequest req
    ) {
        int quantity = req.getQuantity();
        String reason = req.getReason();

        validateMovementInput(quantity, reason);

        Inventory inventory = getInventoryForUpdate(id);

        int availableQuantity =
            inventory.getQuantityOnHand() - inventory.getReservedQuantity();

        if (quantity > availableQuantity) {
            throw new InsufficientStockException(
                "Insufficient available stock"
            );
        }

        inventory.setQuantityOnHand(
            inventory.getQuantityOnHand() - quantity
        );

        saveMovement(
            inventory,
            MovementType.STOCK_OUT,
            quantity,
            req.getReferenceId(),
            reason
        );

        return inventory;
    }

    @Transactional
    public Inventory addReservation(
        UUID id,
        UpdateInventoryRequest req
    ) {
        int quantity = req.getQuantity();
        String reason = req.getReason();

        validateMovementInput(quantity, reason);

        Inventory inventory = getInventoryForUpdate(id);

        int availableQuantity =
            inventory.getQuantityOnHand() - inventory.getReservedQuantity();

        if (quantity > availableQuantity) {
            throw new InsufficientStockException(
                "Insufficient available stock to reserve"
            );
        }

        inventory.setReservedQuantity(
            inventory.getReservedQuantity() + quantity
        );

        saveMovement(
            inventory,
            MovementType.RESERVATION,
            quantity,
            req.getReferenceId(),
            reason
        );

        return inventory;
    }

    @Transactional
    public Inventory releaseReservation(
        UUID id,
        UpdateInventoryRequest req
    ) {
        int quantity = req.getQuantity();
        String reason = req.getReason();

        validateMovementInput(quantity, reason);

        Inventory inventory = getInventoryForUpdate(id);

        if (quantity > inventory.getReservedQuantity()) {
            throw new InvalidInventoryQuantityException(
                "Cannot release more than the reserved quantity"
            );
        }

        inventory.setReservedQuantity(
            inventory.getReservedQuantity() - quantity
        );

        saveMovement(
            inventory,
            MovementType.RELEASE,
            quantity,
            req.getReferenceId(),
            reason
        );

        return inventory;
    }

    @Transactional
    public Inventory moveReservationToStock(
        UUID id,
        UpdateInventoryRequest req
    ) {
        int quantity = req.getQuantity();
        String reason = req.getReason();

        validateMovementInput(quantity, reason);

        Inventory inventory = getInventoryForUpdate(id);

        if (quantity > inventory.getReservedQuantity()) {
            throw new InvalidInventoryQuantityException(
                "Cannot move more than the reserved quantity"
            );
        }

        inventory.setReservedQuantity(
            inventory.getReservedQuantity() - quantity
        );
        inventory.setQuantityOnHand(
            inventory.getQuantityOnHand() + quantity
        );

        saveMovement(
            inventory,
            MovementType.RELEASE,
            quantity,
            req.getReferenceId(),
            reason
        );

        return inventory;
    }

    @Transactional
    public Inventory adjust(
        UUID id,
        UpdateInventoryRequest req
    ) {
        int newQuantity = req.getQuantity();
        String reason = req.getReason();

        if (reason == null || reason.isBlank()) {
            throw new InvalidStockMovementException(
                "Stock movement reason is required"
            );
        }

        Inventory inventory = getInventoryForUpdate(id);

        validateQuantities(
            newQuantity,
            inventory.getReservedQuantity()
        );

        int difference = newQuantity - inventory.getQuantityOnHand();

        if (difference == 0) {
            throw new InvalidStockMovementException(
                "Adjusted quantity must differ from current quantity"
            );
        }

        inventory.setQuantityOnHand(newQuantity);

        saveMovement(
            inventory,
            MovementType.ADJUSTMENT,
            Math.abs(difference),
            req.getReferenceId(),
            reason
        );

        return inventory;
    }

    // Helper

    private Inventory getInventoryForUpdate(UUID id) {
        return inventoryRepository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new InventoryNotFoundException("Inventory not found")
            );
    }

    private void saveMovement(
        Inventory inventory,
        MovementType type,
        int quantity,
        String referenceId,
        String reason
    ) {
        StockMovement movement = new StockMovement();

        movement.setProduct(inventory.getProduct());
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setReferenceId(
            referenceId != null ? referenceId.trim() : null
        );
        movement.setReason(reason.trim());

        stockMovementRepository.save(movement);
    }

    private void validateMovementInput(
        int quantity,
        String reason
    ) {
        if (quantity <= 0) {
            throw new InvalidStockMovementException(
                "Stock movement quantity must be greater than zero"
            );
        }

        if (reason == null || reason.isBlank()) {
            throw new InvalidStockMovementException(
                "Stock movement reason is required"
            );
        }
    }

    private void validateQuantities(
        int quantityOnHand,
        int reservedQuantity
    ) {
        if (quantityOnHand < 0) {
            throw new InvalidInventoryQuantityException(
                "Quantity on hand must not be negative"
            );
        }

        if (reservedQuantity < 0) {
            throw new InvalidInventoryQuantityException(
                "Reserved quantity must not be negative"
            );
        }

        if (quantityOnHand < reservedQuantity) {
            throw new InvalidInventoryQuantityException(
                "Quantity on hand must not be less than reserved quantity"
            );
        }
    }
}
