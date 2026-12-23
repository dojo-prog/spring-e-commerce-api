package com.doj0.e_commerce_api.discount_coupon.dto.request;

import com.doj0.e_commerce_api.discount_coupon.enums.DiscountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateDiscountCouponRequest {

    @NotBlank(message = "Coupon code is required")
    @Size(max = 150, message = "Coupon code must not exceed 150 characters")
    private String code;

    @NotNull(message = "Discount type is required")
    private DiscountType type;

    @NotNull(message = "Discount value is required")
    @DecimalMin(value = "0.01", message = "Discount value must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Discount value must have at most 10 integer digits and 2 decimal places")
    private BigDecimal value;

    @NotNull(message = "Minimum order amount is required")
    @DecimalMin(value = "0.00", message = "Minimum order amount must not be negative")
    @Digits(integer = 10, fraction = 2, message = "Minimum order amount must have at most 10 integer digits and 2 decimal places")
    private BigDecimal minOrderAmount;

    @NotNull(message = "Maximum discount is required")
    @DecimalMin(value = "0.00", message = "Maximum discount must not be negative")
    @Digits(integer = 10, fraction = 2, message = "Maximum discount must have at most 10 integer digits and 2 decimal places")
    private BigDecimal maxDiscount;

    @NotNull(message = "Usage limit is required")
    @Min(value = 1, message = "Usage limit must be at least 1")
    private Integer usageLimit;

    @NotNull(message = "Is active field is required")
    private Boolean active;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;
}
