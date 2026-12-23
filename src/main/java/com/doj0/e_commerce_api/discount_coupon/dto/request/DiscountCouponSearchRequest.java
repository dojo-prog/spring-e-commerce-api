package com.doj0.e_commerce_api.discount_coupon.dto.request;

import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;
import com.doj0.e_commerce_api.discount_coupon.enums.DiscountCouponSortField;
import com.doj0.e_commerce_api.discount_coupon.enums.DiscountType;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

import org.springframework.data.domain.Sort;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DiscountCouponSearchRequest extends PaginatedSearch {

    @Size(max = 150, message = "Keyword must not exceed 150 characters")
    private String keyword;

    private DiscountType type;

    private Boolean active;

    private LocalDate validOn;

    private DiscountCouponSortField sortBy = DiscountCouponSortField.START_DATE;

    private Sort.Direction direction = Sort.Direction.DESC;
}
