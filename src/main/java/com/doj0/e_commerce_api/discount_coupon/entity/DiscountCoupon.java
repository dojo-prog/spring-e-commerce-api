package com.doj0.e_commerce_api.discount_coupon.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.doj0.e_commerce_api.discount_coupon.enums.DiscountType;
import com.doj0.e_commerce_api.discount_coupon_usage.entity.DiscountCouponUsage;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "discount_coupons")
@Getter
@Setter
@NoArgsConstructor
public class DiscountCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "code", nullable = false, length = 150)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private DiscountType type;

    @Column(name = "value", nullable = false, precision = 12, scale = 2)
    private BigDecimal value;

    @Column(name = "min_order_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal minOrderAmount;

    @Column(name = "max_discount", nullable = false, precision = 12, scale = 2)
    private BigDecimal maxDiscount;

    @Column(name = "usage_limit", nullable = false)
    private int usageLimit;

    @Column(name = "usage_count", nullable = false)
    private int usageCount;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;


    // Relations

    @OneToMany(mappedBy = "coupon", fetch = FetchType.LAZY)
    private final List<DiscountCouponUsage> usages = new ArrayList<>();

    public void addUsage(DiscountCouponUsage usage) {
        if (usages.contains(usage)) return; 

        usages.add(usage);
        usage.setCoupon(this);
    }

    public void removeUsage(DiscountCouponUsage usage) {
        usages.remove(usage);
    }
    
}
