package com.doj0.e_commerce_api.discount_coupon.dto.response;

import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DiscountCouponReference {

    private UUID id;

    private String code;
}
