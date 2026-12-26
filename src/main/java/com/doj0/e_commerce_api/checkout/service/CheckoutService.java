package com.doj0.e_commerce_api.checkout.service;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.checkout.dto.request.CheckoutRequest;
import com.doj0.e_commerce_api.checkout.dto.response.CheckoutResponse;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.mapper.OrderMapper;
import com.doj0.e_commerce_api.payment.dto.request.PayOrderRequest;
import com.doj0.e_commerce_api.payment.entity.Payment;
import com.doj0.e_commerce_api.payment.mapper.PaymentMapper;
import com.doj0.e_commerce_api.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final CheckoutTransactionService checkoutTransactionService;
    private final PaymentService paymentService;

    private final OrderMapper orderMapper;
    private final PaymentMapper paymentMapper;

    public CheckoutResponse checkout(
        Authentication authentication,
        CheckoutRequest req
    ) {
        CheckoutTransactionService.CheckoutDraft draft =
            checkoutTransactionService.createCheckoutOrder(
                authentication,
                req
            );

        PayOrderRequest payOrderReq = new PayOrderRequest();

        payOrderReq.setOrderId(draft.orderId());
        payOrderReq.setPaymentMethod(req.getPaymentMethod());

        Payment payment = paymentService.payOrder(
            authentication,
            payOrderReq
        );

        Order order = payment.getOrder();

        CheckoutResponse response = new CheckoutResponse();

        response.setOrder(orderMapper.toResponse(order));
        response.setPayment(paymentMapper.toResponse(payment));
        response.setItems(draft.items());
        response.setCoupon(draft.coupon());

        return response;
    }
}
