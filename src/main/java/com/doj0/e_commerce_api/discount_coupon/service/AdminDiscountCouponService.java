package com.doj0.e_commerce_api.discount_coupon.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.CouponCodeAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.DiscountCouponNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.InvalidCouponDateRangeException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.InvalidCouponTypeException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.InvalidCouponUsageLimitException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.InvalidCouponValueException;
import com.doj0.e_commerce_api.discount_coupon.dto.request.CreateDiscountCouponRequest;
import com.doj0.e_commerce_api.discount_coupon.dto.request.DiscountCouponSearchRequest;
import com.doj0.e_commerce_api.discount_coupon.dto.request.UpdateDiscountCouponRequest;
import com.doj0.e_commerce_api.discount_coupon.entity.DiscountCoupon;
import com.doj0.e_commerce_api.discount_coupon.enums.DiscountType;
import com.doj0.e_commerce_api.discount_coupon.mapper.DiscountCouponMapper;
import com.doj0.e_commerce_api.discount_coupon.repository.DiscountCouponRepository;
import com.doj0.e_commerce_api.discount_coupon.specification.DiscountCouponSpecification;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminDiscountCouponService {

    private final DiscountCouponRepository discountCouponRepository;

    private final DiscountCouponMapper discountCouponMapper;

    public Page<DiscountCoupon> getCoupons(
        DiscountCouponSearchRequest req
    ) {
        Specification<DiscountCoupon> spec =
            (root, query, cb) -> cb.conjunction();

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

        if (req.getActive() != null) {
            spec = spec.and(
                DiscountCouponSpecification.active(req.getActive())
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
        return discountCouponRepository.findById(id)
            .orElseThrow(() ->
                new DiscountCouponNotFoundException(
                    "Discount coupon not found"
                )
            );
    }

    @Transactional
    public DiscountCoupon createCoupon(
        CreateDiscountCouponRequest req
    ) {
        String code = req.getCode().trim();

        if (discountCouponRepository.existsByCode(code)) {
            throw new CouponCodeAlreadyExistsException(
                "Coupon code already exists"
            );
        }

        validateCouponRules(
            req.getType(),
            req.getValue(),
            req.getMinOrderAmount(),
            req.getMaxDiscount(),
            req.getUsageLimit(),
            0,
            req.getStartDate(),
            req.getEndDate()
        );

        DiscountCoupon coupon = discountCouponMapper.toEntity(req);

        return discountCouponRepository.save(coupon);
    }

    @Transactional
    public DiscountCoupon updateCoupon(
        UUID id,
        UpdateDiscountCouponRequest req
    ) {
        DiscountCoupon coupon = discountCouponRepository
            .findByIdForUpdate(id)
            .orElseThrow(() ->
                new DiscountCouponNotFoundException(
                    "Discount coupon not found"
                )
            );

        String code = req.getCode().trim();

        if (!coupon.getCode().equals(code) &&
            discountCouponRepository.existsByCode(code)
        ) {
            throw new CouponCodeAlreadyExistsException(
                "Coupon code already exists"
            );
        }

        validateCouponRules(
            req.getType(),
            req.getValue(),
            req.getMinOrderAmount(),
            req.getMaxDiscount(),
            req.getUsageLimit(),
            coupon.getUsageCount(),
            req.getStartDate(),
            req.getEndDate()
        );

        discountCouponMapper.updateEntity(req, coupon);

        return coupon;
    }

    @Transactional
    public void deleteCoupon(UUID id) {
        DiscountCoupon coupon = discountCouponRepository
            .findByIdForUpdate(id)
            .orElseThrow(() ->
                new DiscountCouponNotFoundException(
                    "Discount coupon not found"
                )
            );

        discountCouponRepository.delete(coupon);
    }

    // Helper

    private void validateCouponRules(
        DiscountType type,
        BigDecimal value,
        BigDecimal minOrderAmount,
        BigDecimal maxDiscount,
        Integer usageLimit,
        int usageCount,
        LocalDate startDate,
        LocalDate endDate
    ) {
        if (type == null) {
            throw new InvalidCouponTypeException(
                "Invalid coupon type"
            );
        }

        if (value == null ||
            value.compareTo(BigDecimal.ZERO) <= 0
        ) {
            throw new InvalidCouponValueException(
                "Coupon value must be greater than zero"
            );
        }

        if (type == DiscountType.PERCENTAGE &&
            value.compareTo(BigDecimal.valueOf(100)) > 0
        ) {
            throw new InvalidCouponValueException(
                "Percentage discount must not exceed 100"
            );
        }

        if (minOrderAmount == null ||
            minOrderAmount.compareTo(BigDecimal.ZERO) < 0
        ) {
            throw new InvalidCouponValueException(
                "Minimum order amount must not be negative"
            );
        }

        if (maxDiscount != null &&
            maxDiscount.compareTo(BigDecimal.ZERO) <= 0
        ) {
            throw new InvalidCouponValueException(
                "Maximum discount must be greater than zero"
            );
        }

        if (usageLimit == null || usageLimit <= 0) {
            throw new InvalidCouponUsageLimitException(
                "Coupon usage limit must be greater than zero"
            );
        }

        if (usageLimit < usageCount) {
            throw new InvalidCouponUsageLimitException(
                "Coupon usage limit must not be less than usage count"
            );
        }

        if (startDate == null ||
            endDate == null ||
            !startDate.isBefore(endDate)
        ) {
            throw new InvalidCouponDateRangeException(
                "Coupon start date must be before end date"
            );
        }
    }
}
