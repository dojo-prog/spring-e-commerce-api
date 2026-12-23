CREATE TABLE discount_coupons (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    code VARCHAR(150) NOT NULL,
    type VARCHAR(30) NOT NULL,
    value NUMERIC(12, 2) NOT NULL,

    min_order_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,
    max_discount NUMERIC(12, 2),

    usage_limit INTEGER NOT NULL,
    usage_count INTEGER NOT NULL DEFAULT 0,

    active BOOLEAN NOT NULL DEFAULT true,

    start_date DATE NOT NULL,
    end_date DATE NOT NULL,

    CONSTRAINT uk_discount_coupon_code
        UNIQUE (code),

    CONSTRAINT chk_discount_coupon_value
        CHECK (value > 0),

    CONSTRAINT chk_discount_coupon_percentage
        CHECK (
            type <> 'PERCENTAGE'
            OR value <= 100
        ),

    CONSTRAINT chk_discount_coupon_min_order_amount
        CHECK (min_order_amount >= 0),

    CONSTRAINT chk_discount_coupon_max_discount
        CHECK (max_discount IS NULL OR max_discount > 0),

    CONSTRAINT chk_discount_coupon_usage_limit
        CHECK (usage_limit > 0),

    CONSTRAINT chk_discount_coupon_usage_count
        CHECK (
            usage_count >= 0
            AND usage_count <= usage_limit
        ),

    CONSTRAINT chk_discount_coupon_start_end_date
        CHECK (start_date < end_date),

    CONSTRAINT chk_discount_coupon_type
        CHECK (type IN ('FIXED_AMOUNT', 'PERCENTAGE'))
);