package com.doj0.e_commerce_api.inventory.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.common.dto.response.ApiResponse;
import com.doj0.e_commerce_api.inventory.dto.request.InventorySearchRequest;
import com.doj0.e_commerce_api.inventory.dto.request.UpdateInventoryRequest;
import com.doj0.e_commerce_api.inventory.dto.response.InventoryResponse;
import com.doj0.e_commerce_api.inventory.entity.Inventory;
import com.doj0.e_commerce_api.inventory.mapper.InventoryMapper;
import com.doj0.e_commerce_api.inventory.service.AdminInventoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/inventories")
@PreAuthorize("hasAnyRole('ADMIN', 'INVENTORY_MANAGER')")
@RequiredArgsConstructor
public class AdminInventoryController {

    private final AdminInventoryService adminInventoryService;
    private final InventoryMapper inventoryMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<InventoryResponse>>> getInventories(
        @Valid @ModelAttribute InventorySearchRequest req
    ) {
        Page<InventoryResponse> response = adminInventoryService
            .getInventories(req)
            .map(inventoryMapper::toResponse);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Inventories retrieved successfully",
                response
            )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InventoryResponse>> getInventoryById(
        @PathVariable UUID id
    ) {
        Inventory inventory = adminInventoryService.getInventoryById(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Inventory retrieved successfully",
                inventoryMapper.toResponse(inventory)
            )
        );
    }

    @PostMapping("/{id}/stock-in")
    public ResponseEntity<ApiResponse<InventoryResponse>> stockIn(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateInventoryRequest req
    ) {
        Inventory inventory = adminInventoryService.stockIn(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Stock added successfully",
                inventoryMapper.toResponse(inventory)
            )
        );
    }

    @PostMapping("/{id}/stock-out")
    public ResponseEntity<ApiResponse<InventoryResponse>> stockOut(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateInventoryRequest req
    ) {
        Inventory inventory = adminInventoryService.stockOut(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Stock removed successfully",
                inventoryMapper.toResponse(inventory)
            )
        );
    }

    @PostMapping("/{id}/reservations")
    public ResponseEntity<ApiResponse<InventoryResponse>> addReservation(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateInventoryRequest req
    ) {
        Inventory inventory = adminInventoryService.addReservation(
            id,
            req
        );

        return ResponseEntity.ok(
            ApiResponse.success(
                "Stock reserved successfully",
                inventoryMapper.toResponse(inventory)
            )
        );
    }

    @PostMapping("/{id}/reservations/release")
    public ResponseEntity<ApiResponse<InventoryResponse>> releaseReservation(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateInventoryRequest req
    ) {
        Inventory inventory = adminInventoryService.releaseReservation(
            id,
            req
        );

        return ResponseEntity.ok(
            ApiResponse.success(
                "Stock reservation released successfully",
                inventoryMapper.toResponse(inventory)
            )
        );
    }

    @PostMapping("/{id}/reservations/move-to-stock")
    public ResponseEntity<ApiResponse<InventoryResponse>> moveReservationToStock(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateInventoryRequest req
    ) {
        Inventory inventory = adminInventoryService
            .moveReservationToStock(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Reserved stock moved to on-hand stock successfully",
                inventoryMapper.toResponse(inventory)
            )
        );
    }

    @PatchMapping("/{id}/adjust")
    public ResponseEntity<ApiResponse<InventoryResponse>> adjustInventory(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateInventoryRequest req
    ) {
        Inventory inventory = adminInventoryService.adjust(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Inventory adjusted successfully",
                inventoryMapper.toResponse(inventory)
            )
        );
    }
}
