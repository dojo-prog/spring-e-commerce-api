package com.doj0.e_commerce_api.discount_coupon.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.DiscountCouponNotFoundException;
import com.doj0.e_commerce_api.discount_coupon.dto.request.DiscountCouponSearchRequest;
import com.doj0.e_commerce_api.discount_coupon.entity.DiscountCoupon;
import com.doj0.e_commerce_api.discount_coupon.repository.DiscountCouponRepository;
import com.doj0.e_commerce_api.discount_coupon.specification.DiscountCouponSpecification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DiscountCouponService {

    private final DiscountCouponRepository discountCouponRepository;

    public Page<DiscountCoupon> getCoupons(
        DiscountCouponSearchRequest req
    ) {
        Specification<DiscountCoupon> spec =
            DiscountCouponSpecification.active(true);

        if (req.getKeyword() != null) {
            spec = spec.and(
                DiscountCouponSpecification.hasKeyword(req.getKeyword())
            );
        }

        if (req.getType() != null) {
            spec = spec.and(
                DiscountCouponSpecification.hasType(req.getType())
            );
        }

        if (req.getValidOn() != null) {
            spec = spec.and(
                DiscountCouponSpecification.validOn(req.getValidOn())
            );
        }

        Pageable pageable = PageRequest.of(
            req.getPage(),
            req.getSize(),
            Sort.by(
                req.getDirection(),
                req.getSortBy().getField()
            )
        );

        return discountCouponRepository.findAll(spec, pageable);
    }

    public DiscountCoupon getCouponById(UUID id) {
        return discountCouponRepository.findByIdAndIsActive(id)
            .orElseThrow(() ->
                new DiscountCouponNotFoundException(
                    "Discount coupon not found"
                )
            );
    }
}
