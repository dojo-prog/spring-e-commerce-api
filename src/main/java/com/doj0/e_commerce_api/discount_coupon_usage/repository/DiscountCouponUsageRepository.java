package com.doj0.e_commerce_api.discount_coupon_usage.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.doj0.e_commerce_api.discount_coupon_usage.entity.DiscountCouponUsage;

public interface DiscountCouponUsageRepository 
    extends JpaRepository<DiscountCouponUsage, UUID>,
    JpaSpecificationExecutor<DiscountCouponUsage> {

    boolean existsByCouponIdAndOrderId(UUID couponId, UUID discountId);
}
