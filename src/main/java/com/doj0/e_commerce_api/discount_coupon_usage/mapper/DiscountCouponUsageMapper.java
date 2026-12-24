package com.doj0.e_commerce_api.discount_coupon_usage.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.discount_coupon.entity.DiscountCoupon;
import com.doj0.e_commerce_api.discount_coupon.mapper.DiscountCouponMapper;
import com.doj0.e_commerce_api.discount_coupon_usage.dto.request.CreateDiscountCouponUsageRequest;
import com.doj0.e_commerce_api.discount_coupon_usage.dto.request.UpdateDiscountCouponUsageRequest;
import com.doj0.e_commerce_api.discount_coupon_usage.dto.response.DiscountCouponUsageResponse;
import com.doj0.e_commerce_api.discount_coupon_usage.entity.DiscountCouponUsage;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.mapper.OrderMapper;
import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.mapper.UserMapper;

@Component
public class DiscountCouponUsageMapper {

    private final DiscountCouponMapper discountCouponMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;

    public DiscountCouponUsageMapper(
        DiscountCouponMapper discountCouponMapper,
        UserMapper userMapper,
        OrderMapper orderMapper
    ) {
        this.discountCouponMapper = discountCouponMapper;
        this.userMapper = userMapper;
        this.orderMapper = orderMapper;
    }

    public DiscountCouponUsage toEntity(
        CreateDiscountCouponUsageRequest dto,
        DiscountCoupon coupon,
        User user,
        Order order
    ) {
        DiscountCouponUsage usage = new DiscountCouponUsage();

        usage.setCoupon(coupon);
        usage.setUser(user);
        usage.setOrder(order);

        return usage;
    }

    public void updateEntity(
        UpdateDiscountCouponUsageRequest dto,
        DiscountCouponUsage usage,
        DiscountCoupon coupon,
        User user,
        Order order
    ) {
        usage.setCoupon(coupon);
        usage.setUser(user);
        usage.setOrder(order);
    }

    public DiscountCouponUsageResponse toResponse(
        DiscountCouponUsage usage
    ) {
        if (usage == null) return null;

        DiscountCouponUsageResponse res = new DiscountCouponUsageResponse();

        res.setId(usage.getId());
        res.setCoupon(discountCouponMapper.toReference(usage.getCoupon()));
        res.setUser(userMapper.toReference(usage.getUser()));
        res.setOrder(orderMapper.toReference(usage.getOrder()));
        res.setUsedAt(usage.getUsedAt());

        return res;
    }
}
