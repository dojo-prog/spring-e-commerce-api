package com.doj0.e_commerce_api.payment.specification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.payment.entity.Payment;
import com.doj0.e_commerce_api.payment.enums.PaymentMethod;
import com.doj0.e_commerce_api.payment.enums.PaymentStatus;

public class PaymentSpecification {

    public static Specification<Payment> hasOrder(UUID orderId) {
        return (root, query, cb) ->
            cb.equal(root.get("order").get("id"), orderId);
    }

    public static Specification<Payment> hasStatus(PaymentStatus status) {
        return (root, query, cb) ->
            cb.equal(root.get("status"), status);
    }

    public static Specification<Payment> hasPaymentMethod(PaymentMethod paymentMethod) {
        return (root, query, cb) ->
            cb.equal(root.get("paymentMethod"), paymentMethod);
    }

    public static Specification<Payment> hasTransactionReference(String transactionReference) {
        return (root, query, cb) -> {
            if (transactionReference == null || transactionReference.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + transactionReference.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.like(cb.lower(root.get("transactionReference")), pattern);
        };
    }

    public static Specification<Payment> minAmount(BigDecimal minAmount) {
        return (root, query, cb) ->
            cb.greaterThanOrEqualTo(root.get("amount"), minAmount);
    }

    public static Specification<Payment> maxAmount(BigDecimal maxAmount) {
        return (root, query, cb) ->
            cb.lessThanOrEqualTo(root.get("amount"), maxAmount);
    }

    public static Specification<Payment> createdFrom(Instant createdFrom) {
        return (root, query, cb) ->
            cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom);
    }

    public static Specification<Payment> createdTo(Instant createdTo) {
        return (root, query, cb) ->
            cb.lessThanOrEqualTo(root.get("createdAt"), createdTo);
    }
}
