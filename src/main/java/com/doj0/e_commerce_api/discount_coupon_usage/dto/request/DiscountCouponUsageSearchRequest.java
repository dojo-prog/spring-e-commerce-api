package com.doj0.e_commerce_api.discount_coupon_usage.dto.request;

import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;
import com.doj0.e_commerce_api.discount_coupon_usage.enums.DiscountCouponUsageSortField;
import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Sort;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DiscountCouponUsageSearchRequest extends PaginatedSearch {

    private UUID couponId;

    private UUID userId;

    private UUID orderId;

    private Instant usedFrom;

    private Instant usedTo;

    private DiscountCouponUsageSortField sortBy = DiscountCouponUsageSortField.USED_AT;

    private Sort.Direction direction = Sort.Direction.DESC;
}
