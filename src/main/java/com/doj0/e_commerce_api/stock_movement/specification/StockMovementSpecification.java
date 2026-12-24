package com.doj0.e_commerce_api.stock_movement.specification;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.stock_movement.entity.StockMovement;
import com.doj0.e_commerce_api.stock_movement.enums.MovementType;

public class StockMovementSpecification {

    public static Specification<StockMovement> hasProduct(UUID productId) {
        return (root, query, cb) ->
            cb.equal(root.get("product").get("id"), productId);
    }

    public static Specification<StockMovement> hasType(MovementType type) {
        return (root, query, cb) ->
            cb.equal(root.get("type"), type);
    }

    public static Specification<StockMovement> hasReferenceId(String referenceId) {
        return (root, query, cb) -> {
            if (referenceId == null || referenceId.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + referenceId.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.like(cb.lower(root.get("referenceId")), pattern);
        };
    }

    public static Specification<StockMovement> createdFrom(Instant createdFrom) {
        return (root, query, cb) ->
            cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom);
    }

    public static Specification<StockMovement> createdTo(Instant createdTo) {
        return (root, query, cb) ->
            cb.lessThanOrEqualTo(root.get("createdAt"), createdTo);
    }
}
