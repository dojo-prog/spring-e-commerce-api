package com.doj0.e_commerce_api.payment.validation;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.common.exception.custom.payment.InvalidPaymentAmountException;
import com.doj0.e_commerce_api.common.exception.custom.payment.InvalidPaymentMethodException;
import com.doj0.e_commerce_api.common.exception.custom.payment.InvalidPaymentStatusException;
import com.doj0.e_commerce_api.common.exception.custom.payment.InvalidPaymentStatusTransitionException;
import com.doj0.e_commerce_api.common.exception.custom.payment.PaymentAmountMismatchException;
import com.doj0.e_commerce_api.payment.enums.PaymentMethod;
import com.doj0.e_commerce_api.payment.enums.PaymentStatus;

@Component
public class PaymentValidator {

    public void validatePaymentMethod(
        PaymentMethod paymentMethod
    ) {
        if (paymentMethod == null) {
            throw new InvalidPaymentMethodException(
                "Payment method is required"
            );
        }
    }

    public void validateAmount(BigDecimal amount) {
        if (amount == null ||
            amount.compareTo(BigDecimal.ZERO) <= 0
        ) {
            throw new InvalidPaymentAmountException(
                "Payment amount must be greater than zero"
            );
        }
    }

    public void validateAmountMatches(
        BigDecimal paymentAmount,
        BigDecimal orderTotal
    ) {
        if (paymentAmount == null ||
            orderTotal == null ||
            paymentAmount.compareTo(orderTotal) != 0
        ) {
            throw new PaymentAmountMismatchException(
                "Payment amount does not match order total"
            );
        }
    }

    public void validateStatusTransition(
        PaymentStatus currentStatus,
        PaymentStatus newStatus
    ) {
        if (newStatus == null) {
            throw new InvalidPaymentStatusException(
                "Payment status is required"
            );
        }

        if (currentStatus == newStatus) {
            return;
        }

        if (currentStatus == null ||
            !getAllowedTransitions(currentStatus).contains(newStatus)
        ) {
            throw new InvalidPaymentStatusTransitionException(
                "Cannot transition payment status from " +
                currentStatus + " to " + newStatus
            );
        }
    }

    private Set<PaymentStatus> getAllowedTransitions(
        PaymentStatus status
    ) {
        return switch (status) {
            case PENDING -> EnumSet.of(
                PaymentStatus.SUCCESS,
                PaymentStatus.FAILED
            );
            case FAILED -> EnumSet.of(
                PaymentStatus.PENDING
            );
            case SUCCESS -> EnumSet.of(
                PaymentStatus.REFUNDED
            );
            case REFUNDED -> EnumSet.noneOf(
                PaymentStatus.class
            );
        };
    }
}
