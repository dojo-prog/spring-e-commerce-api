package com.doj0.e_commerce_api.checkout.dto.request;

import java.util.UUID;

import com.doj0.e_commerce_api.payment.enums.PaymentMethod;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CheckoutRequest {

    @NotNull(message = "Shipping address ID is required")
    private UUID addressId;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    @Size(max = 150, message = "Coupon code must not exceed 150 characters")
    private String couponCode;
}
