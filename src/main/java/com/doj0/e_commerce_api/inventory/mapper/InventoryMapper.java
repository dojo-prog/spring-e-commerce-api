package com.doj0.e_commerce_api.inventory.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.inventory.dto.request.CreateInventoryRequest;
import com.doj0.e_commerce_api.inventory.dto.request.UpdateInventoryRequest;
import com.doj0.e_commerce_api.inventory.dto.response.InventoryResponse;
import com.doj0.e_commerce_api.inventory.entity.Inventory;
import com.doj0.e_commerce_api.product.entity.Product;
import com.doj0.e_commerce_api.product.mapper.ProductMapper;

@Component
public class InventoryMapper {

    private final ProductMapper productMapper;

    public InventoryMapper(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public Inventory toEntity(
        CreateInventoryRequest dto,
        Product product
    ) {
        Inventory inventory = new Inventory();

        inventory.setProduct(product);
        inventory.setQuantityOnHand(dto.getQuantityOnHand());

        if (dto.getReservedQuantity() != null) {
            inventory.setReservedQuantity(dto.getReservedQuantity());
        }

        return inventory;
    }

    public void updateEntity(
        UpdateInventoryRequest dto,
        Inventory inventory
    ) {
        inventory.setQuantityOnHand(dto.getQuantityOnHand());
        inventory.setReservedQuantity(dto.getReservedQuantity());
    }

    public InventoryResponse toResponse(
        Inventory inventory
    ) {
        if (inventory == null) return null;

        InventoryResponse res = new InventoryResponse();

        res.setId(inventory.getId());
        res.setProduct(productMapper.toReference(inventory.getProduct()));
        res.setQuantityOnHand(inventory.getQuantityOnHand());
        res.setReservedQuantity(inventory.getReservedQuantity());
        res.setUpdatedAt(inventory.getUpdatedAt());

        return res;
    }
}
