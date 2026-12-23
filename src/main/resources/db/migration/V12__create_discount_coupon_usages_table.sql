CREATE TABLE discount_coupon_usages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    coupon_id UUID NOT NULL
        REFERENCES discount_coupons(id)
        ON DELETE RESTRICT,

    user_id UUID NOT NULL
        REFERENCES users(id)
        ON DELETE RESTRICT,

    order_id UUID NOT NULL
        REFERENCES orders(id)
        ON DELETE CASCADE,

    used_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT uk_discount_coupon_usage_coupon_order
        UNIQUE (coupon_id, order_id),

    CONSTRAINT uk_discount_coupon_usage_order
        UNIQUE (order_id)
);