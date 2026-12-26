package com.doj0.e_commerce_api.order.validation;

import java.util.EnumSet;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.common.exception.custom.order.InvalidOrderStatusException;
import com.doj0.e_commerce_api.common.exception.custom.order.InvalidOrderStatusTransitionException;
import com.doj0.e_commerce_api.order.enums.OrderStatus;

@Component
public class OrderValidator {


    public void validateStatusTransition(
        OrderStatus currentStatus,
        OrderStatus newStatus
    ) {
        if (newStatus == null) {
            throw new InvalidOrderStatusException(
                "Order status is required"
            );
        }

        if (currentStatus == newStatus) {
            return;
        }

        if (currentStatus == null ||
            !getAllowedTransitions(currentStatus).contains(newStatus)
        ) {
            throw new InvalidOrderStatusTransitionException(
                "Cannot transition order status from " +
                currentStatus + " to " + newStatus
            );
        }
    }

    private Set<OrderStatus> getAllowedTransitions(
        OrderStatus status
    ) {
        return switch (status) {
            case PENDING_PAYMENT -> EnumSet.of(
                OrderStatus.PAID,
                OrderStatus.PAYMENT_FAILED,
                OrderStatus.CANCELLED,
                OrderStatus.CANCELLATION_PENDING
            );
            case PAYMENT_FAILED -> EnumSet.of(
                OrderStatus.PAID,
                OrderStatus.CANCELLED,
                OrderStatus.CANCELLATION_PENDING
            );
            case PAID -> EnumSet.of(
                OrderStatus.PROCESSING,
                OrderStatus.CANCELLATION_PENDING
            );
            case PROCESSING -> EnumSet.of(
                OrderStatus.SHIPPED,
                OrderStatus.CANCELLATION_PENDING
            );
            case SHIPPED -> EnumSet.of(
                OrderStatus.DELIVERED
            );
            case CANCELLATION_PENDING -> EnumSet.of(
                OrderStatus.CANCELLED
            );
            case DELIVERED, CANCELLED -> EnumSet.noneOf(
                OrderStatus.class
            );
        };
    }
}
