package com.doj0.e_commerce_api.checkout.dto.response;

import java.util.List;

import com.doj0.e_commerce_api.discount_coupon.dto.response.DiscountCouponReference;
import com.doj0.e_commerce_api.order.dto.response.OrderResponse;
import com.doj0.e_commerce_api.order_item.dto.response.OrderItemResponse;
import com.doj0.e_commerce_api.payment.dto.response.PaymentResponse;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CheckoutResponse {

    private OrderResponse order;

    private PaymentResponse payment;

    private List<OrderItemResponse> items;

    private DiscountCouponReference coupon;
}
