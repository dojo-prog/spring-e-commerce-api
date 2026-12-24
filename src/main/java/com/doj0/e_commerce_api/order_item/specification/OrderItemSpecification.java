package com.doj0.e_commerce_api.order_item.specification;

import java.util.Locale;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.order_item.entity.OrderItem;

public class OrderItemSpecification {

    public static Specification<OrderItem> hasOrder(UUID orderId) {
        return (root, query, cb) ->
            cb.equal(root.get("order").get("id"), orderId);
    }

    public static Specification<OrderItem> hasProduct(UUID productId) {
        return (root, query, cb) ->
            cb.equal(root.get("product").get("id"), productId);
    }

    public static Specification<OrderItem> hasSku(String sku) {
        return (root, query, cb) -> {
            if (sku == null || sku.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + sku.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.like(cb.lower(root.get("sku")), pattern);
        };
    }

    public static Specification<OrderItem> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.or(
                cb.like(cb.lower(root.get("productName")), pattern),
                cb.like(cb.lower(root.get("sku")), pattern)
            );
        };
    }
}
