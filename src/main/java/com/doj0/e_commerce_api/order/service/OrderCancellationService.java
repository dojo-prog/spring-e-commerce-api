package com.doj0.e_commerce_api.order.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.payment.PaymentAlreadyCompletedException;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderCancellationService {

    private final OrderCancellationTransactionService cancellationTransactionService;
    private final PaymentService paymentService;

    public Order cancelOrder(UUID orderId) {
        OrderCancellationTransactionService.CancellationContext ctx =
            cancellationTransactionService.prepareCancellation(orderId);

        if (ctx.requiresRefund()) {
            try {
                paymentService.refundPayment(ctx.paymentId());
            } catch (PaymentAlreadyCompletedException ignored) {
            }
        }

        return cancellationTransactionService.completeCancellation(ctx);
    }
}
