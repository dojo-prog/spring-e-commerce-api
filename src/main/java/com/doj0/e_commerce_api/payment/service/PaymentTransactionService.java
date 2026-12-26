package com.doj0.e_commerce_api.payment.service;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.order.InvalidOrderStatusException;
import com.doj0.e_commerce_api.common.exception.custom.order.OrderAccessDeniedException;
import com.doj0.e_commerce_api.common.exception.custom.order.OrderNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.payment.InvalidPaymentStatusTransitionException;
import com.doj0.e_commerce_api.common.exception.custom.payment.PaymentAlreadyCompletedException;
import com.doj0.e_commerce_api.common.exception.custom.payment.PaymentNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.payment.PaymentProviderException;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.enums.OrderStatus;
import com.doj0.e_commerce_api.order.repository.OrderRepository;
import com.doj0.e_commerce_api.order.validation.OrderValidator;
import com.doj0.e_commerce_api.payment.dto.request.PayOrderRequest;
import com.doj0.e_commerce_api.payment.entity.Payment;
import com.doj0.e_commerce_api.payment.enums.PaymentMethod;
import com.doj0.e_commerce_api.payment.enums.PaymentStatus;
import com.doj0.e_commerce_api.payment.mapper.PaymentMapper;
import com.doj0.e_commerce_api.payment.provider.dto.result.PaymentProviderResult;
import com.doj0.e_commerce_api.payment.provider.enums.PaymentProviderOutcome;
import com.doj0.e_commerce_api.payment.repository.PaymentRepository;
import com.doj0.e_commerce_api.payment.validation.PaymentValidator;
import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.service.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentTransactionService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    private final UserService userService;

    private final PaymentMapper paymentMapper;

    private final PaymentValidator paymentValidator;
    private final OrderValidator orderValidator;

    @Transactional
    public ChargeContext prepareCharge(
        Authentication authentication,
        PayOrderRequest req
    ) {
        User currentUser = userService.getCurrentUser(authentication);

        Order order = orderRepository
            .findByIdForUpdate(req.getOrderId())
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
            );

        if (order.getUser() == null ||
            !Objects.equals(
                order.getUser().getId(),
                currentUser.getId()
            )
        ) {
            throw new OrderAccessDeniedException(
                "Order does not belong to current user"
            );
        }

        Payment payment = paymentRepository
            .findByOrderIdForUpdate(order.getId())
            .orElse(null);

        if (payment != null) {
            if (payment.getStatus() == PaymentStatus.SUCCESS) {
                payment.setOrder(order);
                initializeOrderUser(order);

                return new ChargeContext(
                    payment.getId(),
                    order.getId(),
                    order.getOrderNumber(),
                    payment.getAmount(),
                    payment.getPaymentMethod(),
                    null,
                    payment
                );
            }

            if (payment.getStatus() == PaymentStatus.REFUNDED) {
                throw new PaymentAlreadyCompletedException(
                    "Payment has already been refunded"
                );
            }
        }

        paymentValidator.validatePaymentMethod(
            req.getPaymentMethod()
        );

        if (order.getStatus() != OrderStatus.PENDING_PAYMENT &&
            order.getStatus() != OrderStatus.PAYMENT_FAILED
        ) {
            throw new InvalidOrderStatusException(
                "Order is not awaiting payment"
            );
        }

        if (payment == null) {
            paymentValidator.validateAmount(
                order.getTotalAmount()
            );

            payment = paymentMapper.toEntity(
                order,
                order.getTotalAmount(),
                req.getPaymentMethod()
            );

            payment = paymentRepository.saveAndFlush(payment);
        } else {
            paymentValidator.validateAmount(payment.getAmount());
            paymentValidator.validateAmountMatches(
                payment.getAmount(),
                order.getTotalAmount()
            );

            payment.setPaymentMethod(req.getPaymentMethod());

            if (payment.getStatus() == PaymentStatus.FAILED) {
                paymentValidator.validateStatusTransition(
                    PaymentStatus.FAILED,
                    PaymentStatus.PENDING
                );

                payment.setStatus(PaymentStatus.PENDING);
                payment.setTransactionReference(null);
            }

            paymentRepository.saveAndFlush(payment);
        }

        if (req.getPaymentMethod() == PaymentMethod.CASH_ON_DELIVERY) {
            payment.setOrder(order);
            initializeOrderUser(order);

            return new ChargeContext(
                payment.getId(),
                order.getId(),
                order.getOrderNumber(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                null,
                payment
            );
        }

        return new ChargeContext(
            payment.getId(),
            order.getId(),
            order.getOrderNumber(),
            payment.getAmount(),
            payment.getPaymentMethod(),
            "charge-" + payment.getId(),
            null
        );
    }

    @Transactional
    public Payment completeCharge(
        ChargeContext ctx,
        PaymentProviderResult result
    ) {
        Order order = orderRepository
            .findByIdForUpdate(ctx.orderId())
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
            );

        Payment payment = paymentRepository
            .findByIdForUpdate(ctx.paymentId())
            .orElseThrow(() ->
                new PaymentNotFoundException("Payment not found")
            );

        applyChargeResult(payment, order, result);

        payment.setOrder(order);
        initializeOrderUser(order);

        return payment;
    }

    @Transactional
    public RefundContext prepareRefund(UUID paymentId) {
        Payment snapshot = paymentRepository
            .findById(paymentId)
            .orElseThrow(() ->
                new PaymentNotFoundException("Payment not found")
            );

        UUID orderId = snapshot.getOrder().getId();

        Order order = orderRepository
            .findByIdForUpdate(orderId)
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
            );

        Payment payment = paymentRepository
            .findByIdForUpdate(paymentId)
            .orElseThrow(() ->
                new PaymentNotFoundException("Payment not found")
            );

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            throw new PaymentAlreadyCompletedException(
                "Payment has already been refunded"
            );
        }

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new InvalidPaymentStatusTransitionException(
                "Only successful payments can be refunded"
            );
        }

        paymentValidator.validateStatusTransition(
            PaymentStatus.SUCCESS,
            PaymentStatus.REFUNDED
        );

        return new RefundContext(
            payment.getId(),
            order.getId(),
            order.getOrderNumber(),
            payment.getAmount(),
            payment.getPaymentMethod(),
            payment.getTransactionReference(),
            "refund-" + payment.getId()
        );
    }

    @Transactional
    public Payment completeRefund(RefundContext ctx) {
        Order order = orderRepository
            .findByIdForUpdate(ctx.orderId())
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
            );

        Payment payment = paymentRepository
            .findByIdForUpdate(ctx.paymentId())
            .orElseThrow(() ->
                new PaymentNotFoundException("Payment not found")
            );

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            payment.setOrder(order);
            initializeOrderUser(order);

            return payment;
        }

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new InvalidPaymentStatusTransitionException(
                "Only successful payments can be refunded"
            );
        }

        paymentValidator.validateStatusTransition(
            PaymentStatus.SUCCESS,
            PaymentStatus.REFUNDED
        );

        payment.setStatus(PaymentStatus.REFUNDED);
        payment.setOrder(order);
        initializeOrderUser(order);

        return payment;
    }


    // Helpers

    private void applyChargeResult(
        Payment payment,
        Order order,
        PaymentProviderResult result
    ) {
        if (result == null ||
            result.getOutcome() == null
        ) {
            throw new PaymentProviderException(
                "Payment provider returned no result"
            );
        }

        if (result.getOutcome() ==
            PaymentProviderOutcome.SUCCESS
        ) {
            String reference = result.getProviderReference();

            if (reference == null || reference.isBlank()) {
                throw new PaymentProviderException(
                    "Payment provider did not return a reference"
                );
            }

            paymentValidator.validateStatusTransition(
                payment.getStatus(),
                PaymentStatus.SUCCESS
            );

            orderValidator.validateStatusTransition(
                order.getStatus(),
                OrderStatus.PAID
            );

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setTransactionReference(reference.trim());
            order.setStatus(OrderStatus.PAID);

            return;
        }

        paymentValidator.validateStatusTransition(
            payment.getStatus(),
            PaymentStatus.FAILED
        );

        payment.setStatus(PaymentStatus.FAILED);
        payment.setTransactionReference(null);

        if (order.getStatus() == OrderStatus.PENDING_PAYMENT) {
            orderValidator.validateStatusTransition(
                order.getStatus(),
                OrderStatus.PAYMENT_FAILED
            );

            order.setStatus(OrderStatus.PAYMENT_FAILED);
        }

        log.warn(
            "Payment {} failed: {}",
            payment.getId(),
            result.getFailureReason()
        );
    }

    private void initializeOrderUser(Order order) {
        if (order.getUser() != null) {
            order.getUser().getEmail();
        }
    }

    // Results

    public record ChargeContext(
        UUID paymentId,
        UUID orderId,
        String orderNumber,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String idempotencyKey,
        Payment resolvedPayment
    ) {
        public boolean requiresProvider() {
            return resolvedPayment == null;
        }
    }

    public record RefundContext(
        UUID paymentId,
        UUID orderId,
        String orderNumber,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String providerReference,
        String idempotencyKey
    ) {}
}
