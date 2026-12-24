package com.doj0.e_commerce_api.payment.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.mapper.OrderMapper;
import com.doj0.e_commerce_api.payment.dto.request.CreatePaymentRequest;
import com.doj0.e_commerce_api.payment.dto.request.UpdatePaymentRequest;
import com.doj0.e_commerce_api.payment.dto.response.PaymentResponse;
import com.doj0.e_commerce_api.payment.entity.Payment;

@Component
public class PaymentMapper {

    private final OrderMapper orderMapper;

    public PaymentMapper(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    public Payment toEntity(
        CreatePaymentRequest dto,
        Order order
    ) {
        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setAmount(dto.getAmount());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setTransactionReference(dto.getTransactionReference());

        return payment;
    }

    public void updateEntity(
        UpdatePaymentRequest dto,
        Payment payment
    ) {
        payment.setStatus(dto.getStatus());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setTransactionReference(dto.getTransactionReference());
        payment.setAmount(dto.getAmount());
    }

    public PaymentResponse toResponse(
        Payment payment
    ) {
        if (payment == null) return null;

        PaymentResponse res = new PaymentResponse();

        res.setId(payment.getId());
        res.setOrder(orderMapper.toReference(payment.getOrder()));
        res.setAmount(payment.getAmount());
        res.setStatus(payment.getStatus());
        res.setPaymentMethod(payment.getPaymentMethod());
        res.setTransactionReference(payment.getTransactionReference());
        res.setCreatedAt(payment.getCreatedAt());
        res.setUpdatedAt(payment.getUpdatedAt());

        return res;
    }
}
