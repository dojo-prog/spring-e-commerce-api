package com.doj0.e_commerce_api.discount_coupon.dto.response;

import com.doj0.e_commerce_api.discount_coupon.enums.DiscountType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DiscountCouponResponse {

    private UUID id;

    private String code;

    private DiscountType type;

    private BigDecimal value;

    private BigDecimal minOrderAmount;

    private BigDecimal maxDiscount;

    private int usageLimit;

    private int usageCount;

    private boolean active;

    private LocalDate startDate;

    private LocalDate endDate;
}
