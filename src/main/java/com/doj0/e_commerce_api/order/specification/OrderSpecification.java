package com.doj0.e_commerce_api.order.specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.enums.OrderStatus;

public class OrderSpecification {

    public static Specification<Order> hasOrderNumber(String orderNumber) {
        return (root, query, cb) -> {
            if (orderNumber == null || orderNumber.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + orderNumber.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.like(cb.lower(root.get("orderNumber")), pattern);
        };
    }

    public static Specification<Order> hasUser(UUID userId) {
        return (root, query, cb) ->
            cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Order> hasStatus(OrderStatus status) {
        return (root, query, cb) ->
            cb.equal(root.get("status"), status);
    }

    public static Specification<Order> minTotalAmount(BigDecimal minTotalAmount) {
        return (root, query, cb) ->
            cb.greaterThanOrEqualTo(root.get("totalAmount"), minTotalAmount);
    }

    public static Specification<Order> maxTotalAmount(BigDecimal maxTotalAmount) {
        return (root, query, cb) ->
            cb.lessThanOrEqualTo(root.get("totalAmount"), maxTotalAmount);
    }

    public static Specification<Order> createdFrom(Instant createdFrom) {
        return (root, query, cb) ->
            cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom);
    }

    public static Specification<Order> createdTo(Instant createdTo) {
        return (root, query, cb) ->
            cb.lessThanOrEqualTo(root.get("createdAt"), createdTo);
    }
}
