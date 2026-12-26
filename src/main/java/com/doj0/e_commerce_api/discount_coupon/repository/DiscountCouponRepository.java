package com.doj0.e_commerce_api.discount_coupon.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doj0.e_commerce_api.discount_coupon.entity.DiscountCoupon;

import jakarta.persistence.LockModeType;

public interface DiscountCouponRepository 
    extends JpaRepository<DiscountCoupon, UUID>,
    JpaSpecificationExecutor<DiscountCoupon> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT dc 
        FROM DiscountCoupon dc
        WHERE dc.id = :id
    """)
    Optional<DiscountCoupon> findByIdForUpdate(
        @Param("id") UUID id
    );

    @Query("""
        SELECT dc
        FROM DiscountCoupon dc
        WHERE dc.id = :id
            AND dc.active = true
    """)
    Optional<DiscountCoupon> findByIdAndIsActive(
        @Param("id") UUID id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT dc
        FROM DiscountCoupon dc
        WHERE dc.code = :code
    """)
    Optional<DiscountCoupon> findByCodeForUpdate(
        @Param("code") String code
    );
    
    boolean existsByCode(String code);
}
