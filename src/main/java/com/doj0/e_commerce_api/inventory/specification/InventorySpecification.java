package com.doj0.e_commerce_api.inventory.specification;

import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.inventory.entity.Inventory;

public class InventorySpecification {

    public static Specification<Inventory> hasProduct(UUID productId) {
        return (root, query, cb) ->
            cb.equal(root.get("product").get("id"), productId);
    }

    public static Specification<Inventory> minQuantityOnHand(Integer minQuantityOnHand) {
        return (root, query, cb) ->
            cb.greaterThanOrEqualTo(root.get("quantityOnHand"), minQuantityOnHand);
    }

    public static Specification<Inventory> maxQuantityOnHand(Integer maxQuantityOnHand) {
        return (root, query, cb) ->
            cb.lessThanOrEqualTo(root.get("quantityOnHand"), maxQuantityOnHand);
    }

    public static Specification<Inventory> minReservedQuantity(Integer minReservedQuantity) {
        return (root, query, cb) ->
            cb.greaterThanOrEqualTo(root.get("reservedQuantity"), minReservedQuantity);
    }

    public static Specification<Inventory> maxReservedQuantity(Integer maxReservedQuantity) {
        return (root, query, cb) ->
            cb.lessThanOrEqualTo(root.get("reservedQuantity"), maxReservedQuantity);
    }
}
