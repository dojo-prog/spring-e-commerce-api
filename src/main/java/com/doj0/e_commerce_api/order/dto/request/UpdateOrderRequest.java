package com.doj0.e_commerce_api.order.dto.request;

import com.doj0.e_commerce_api.order.enums.OrderStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateOrderRequest {

    @NotNull(message = "Order status is required")
    private OrderStatus status;

    @NotEmpty(message = "Shipping address snapshot is required")
    private Map<String, Object> shippingAddressSnapshot;

    @NotNull(message = "Shipping fee is required")
    @DecimalMin(value = "0.00", message = "Shipping fee must not be negative")
    @Digits(integer = 10, fraction = 2, message = "Shipping fee must have at most 10 integer digits and 2 decimal places")
    private BigDecimal shippingFee;

    @NotNull(message = "Discount amount is required")
    @DecimalMin(value = "0.00", message = "Discount amount must not be negative")
    @Digits(integer = 10, fraction = 2, message = "Discount amount must have at most 10 integer digits and 2 decimal places")
    private BigDecimal discountAmount;
}
