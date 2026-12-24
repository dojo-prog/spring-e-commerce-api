package com.doj0.e_commerce_api.discount_coupon.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.discount_coupon.dto.request.CreateDiscountCouponRequest;
import com.doj0.e_commerce_api.discount_coupon.dto.request.UpdateDiscountCouponRequest;
import com.doj0.e_commerce_api.discount_coupon.dto.response.DiscountCouponReference;
import com.doj0.e_commerce_api.discount_coupon.dto.response.DiscountCouponResponse;
import com.doj0.e_commerce_api.discount_coupon.entity.DiscountCoupon;

@Component
public class DiscountCouponMapper {

    public DiscountCoupon toEntity(
        CreateDiscountCouponRequest dto
    ) {
        DiscountCoupon coupon = new DiscountCoupon();

        coupon.setCode(dto.getCode() != null ? dto.getCode().trim() : null);
        coupon.setType(dto.getType());
        coupon.setValue(dto.getValue());
        coupon.setMinOrderAmount(dto.getMinOrderAmount());
        coupon.setMaxDiscount(dto.getMaxDiscount());
        coupon.setUsageLimit(dto.getUsageLimit());
        coupon.setStartDate(dto.getStartDate());
        coupon.setEndDate(dto.getEndDate());

        if (dto.getActive() != null) {
            coupon.setActive(dto.getActive());
        }

        return coupon;
    }

    public void updateEntity(
        UpdateDiscountCouponRequest dto,
        DiscountCoupon coupon
    ) {
        coupon.setCode(dto.getCode() != null ? dto.getCode().trim() : null);
        coupon.setType(dto.getType());
        coupon.setValue(dto.getValue());
        coupon.setMinOrderAmount(dto.getMinOrderAmount());
        coupon.setMaxDiscount(dto.getMaxDiscount());
        coupon.setUsageLimit(dto.getUsageLimit());
        coupon.setActive(dto.getActive());
        coupon.setStartDate(dto.getStartDate());
        coupon.setEndDate(dto.getEndDate());
    }

    public DiscountCouponResponse toResponse(
        DiscountCoupon coupon
    ) {
        if (coupon == null) return null;

        DiscountCouponResponse res = new DiscountCouponResponse();

        res.setId(coupon.getId());
        res.setCode(coupon.getCode());
        res.setType(coupon.getType());
        res.setValue(coupon.getValue());
        res.setMinOrderAmount(coupon.getMinOrderAmount());
        res.setMaxDiscount(coupon.getMaxDiscount());
        res.setUsageLimit(coupon.getUsageLimit());
        res.setUsageCount(coupon.getUsageCount());
        res.setActive(coupon.isActive());
        res.setStartDate(coupon.getStartDate());
        res.setEndDate(coupon.getEndDate());

        return res;
    }

    public DiscountCouponReference toReference(
        DiscountCoupon coupon
    ) {
        if (coupon == null) return null;

        DiscountCouponReference ref = new DiscountCouponReference();

        ref.setId(coupon.getId());
        ref.setCode(coupon.getCode());

        return ref;
    }
}
