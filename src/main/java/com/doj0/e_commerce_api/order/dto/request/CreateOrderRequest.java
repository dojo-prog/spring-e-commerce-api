package com.doj0.e_commerce_api.order.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateOrderRequest {

    private UUID userId;

    @NotEmpty(message = "Shipping address snapshot is required")
    private Map<String, Object> shippingAddressSnapshot;

    @DecimalMin(value = "0.00", message = "Shipping fee must not be negative")
    @Digits(integer = 10, fraction = 2, message = "Shipping fee must have at most 10 integer digits and 2 decimal places")
    private BigDecimal shippingFee;

    @DecimalMin(value = "0.00", message = "Discount amount must not be negative")
    @Digits(integer = 10, fraction = 2, message = "Discount amount must have at most 10 integer digits and 2 decimal places")
    private BigDecimal discountAmount;

    @Size(max = 150, message = "Coupon code must not exceed 150 characters")
    private String couponCode;
}
