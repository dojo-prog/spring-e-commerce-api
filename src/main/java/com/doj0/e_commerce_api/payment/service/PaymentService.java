package com.doj0.e_commerce_api.payment.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.order.OrderNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.payment.InvalidPaymentMethodException;
import com.doj0.e_commerce_api.common.exception.custom.payment.PaymentNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.payment.PaymentProviderException;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.enums.OrderStatus;
import com.doj0.e_commerce_api.order.repository.OrderRepository;
import com.doj0.e_commerce_api.order.validation.OrderValidator;
import com.doj0.e_commerce_api.payment.dto.request.PayOrderRequest;
import com.doj0.e_commerce_api.payment.dto.request.PaymentSearchRequest;
import com.doj0.e_commerce_api.payment.entity.Payment;
import com.doj0.e_commerce_api.payment.enums.PaymentMethod;
import com.doj0.e_commerce_api.payment.enums.PaymentStatus;
import com.doj0.e_commerce_api.payment.provider.PaymentProvider;
import com.doj0.e_commerce_api.payment.provider.dto.request.PaymentProviderChargeRequest;
import com.doj0.e_commerce_api.payment.provider.dto.request.PaymentProviderRefundRequest;
import com.doj0.e_commerce_api.payment.provider.dto.result.PaymentProviderResult;
import com.doj0.e_commerce_api.payment.provider.enums.PaymentProviderOutcome;
import com.doj0.e_commerce_api.payment.repository.PaymentRepository;
import com.doj0.e_commerce_api.payment.specification.PaymentSpecification;
import com.doj0.e_commerce_api.payment.validation.PaymentValidator;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    private final PaymentValidator paymentValidator;
    private final OrderValidator orderValidator;

    private final PaymentProvider paymentProvider;
    private final PaymentTransactionService paymentTransactionService;

    public Page<Payment> getPayments(
        PaymentSearchRequest req
    ) {
        Specification<Payment> spec =
            (root, query, cb) -> cb.conjunction();

        if (req.getOrderId() != null) {
            spec = spec.and(
                PaymentSpecification.hasOrder(req.getOrderId())
            );
        }

        if (req.getStatus() != null) {
            spec = spec.and(
                PaymentSpecification.hasStatus(req.getStatus())
            );
        }

        if (req.getPaymentMethod() != null) {
            spec = spec.and(
                PaymentSpecification.hasPaymentMethod(
                    req.getPaymentMethod()
                )
            );
        }

        if (req.getTransactionReference() != null) {
            spec = spec.and(
                PaymentSpecification.hasTransactionReference(
                    req.getTransactionReference()
                )
            );
        }

        if (req.getMinAmount() != null) {
            spec = spec.and(
                PaymentSpecification.minAmount(req.getMinAmount())
            );
        }

        if (req.getMaxAmount() != null) {
            spec = spec.and(
                PaymentSpecification.maxAmount(req.getMaxAmount())
            );
        }

        if (req.getCreatedFrom() != null) {
            spec = spec.and(
                PaymentSpecification.createdFrom(req.getCreatedFrom())
            );
        }

        if (req.getCreatedTo() != null) {
            spec = spec.and(
                PaymentSpecification.createdTo(req.getCreatedTo())
            );
        }

        Pageable pageable = PageRequest.of(
            req.getPage(),
            req.getSize(),
            Sort.by(
                req.getDirection(),
                req.getSortBy().getField()
            )
        );

        return paymentRepository.findAll(spec, pageable);
    }

    public Payment payOrder(
        Authentication authentication,
        PayOrderRequest req
    ) {
        PaymentTransactionService.ChargeContext ctx =
            paymentTransactionService.prepareCharge(
                authentication,
                req
            );

        if (!ctx.requiresProvider()) {
            return ctx.resolvedPayment();
        }

        PaymentProviderChargeRequest providerReq =
            new PaymentProviderChargeRequest();

        providerReq.setPaymentId(ctx.paymentId());
        providerReq.setOrderId(ctx.orderId());
        providerReq.setOrderNumber(ctx.orderNumber());
        providerReq.setAmount(ctx.amount());
        providerReq.setPaymentMethod(ctx.paymentMethod());
        providerReq.setIdempotencyKey(ctx.idempotencyKey());

        PaymentProviderResult result =
            paymentProvider.charge(providerReq);

        return paymentTransactionService.completeCharge(
            ctx,
            result
        );
    }

    @Transactional
    public Payment confirmCashOnDeliveryPaid(
        UUID orderId
    ) {
        Order order = orderRepository
            .findByIdForUpdate(orderId)
            .orElseThrow(() ->
                new OrderNotFoundException("Order not found")
            );

        Payment payment = paymentRepository
            .findByOrderIdForUpdate(orderId)
            .orElseThrow(() ->
                new PaymentNotFoundException("Payment not found")
            );

        if (payment.getPaymentMethod() !=
            PaymentMethod.CASH_ON_DELIVERY
        ) {
            throw new InvalidPaymentMethodException(
                "Payment is not cash on delivery"
            );
        }

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return payment;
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
        order.setStatus(OrderStatus.PAID);

        return payment;
    }

    public Payment refundPayment(UUID paymentId) {
        PaymentTransactionService.RefundContext ctx =
            paymentTransactionService.prepareRefund(paymentId);

        if (ctx.paymentMethod() == PaymentMethod.CASH_ON_DELIVERY) {
            return paymentTransactionService.completeRefund(ctx);
        }

        PaymentProviderRefundRequest providerReq =
            new PaymentProviderRefundRequest();

        providerReq.setPaymentId(ctx.paymentId());
        providerReq.setOrderId(ctx.orderId());
        providerReq.setOrderNumber(ctx.orderNumber());
        providerReq.setAmount(ctx.amount());
        providerReq.setProviderReference(ctx.providerReference());
        providerReq.setIdempotencyKey(ctx.idempotencyKey());

        PaymentProviderResult result =
            paymentProvider.refund(providerReq);

        if (result == null ||
            result.getOutcome() != PaymentProviderOutcome.SUCCESS
        ) {
            String reason = result != null
                ? result.getFailureReason()
                : "No provider result";

            log.warn(
                "Refund failed for payment {}: {}",
                paymentId,
                reason
            );

            throw new PaymentProviderException(
                "Payment refund failed" +
                (reason != null ? ": " + reason : "")
            );
        }

        return paymentTransactionService.completeRefund(ctx);
    }
}
