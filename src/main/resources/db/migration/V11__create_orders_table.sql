CREATE TABLE orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_number VARCHAR(50) NOT NULL,

    user_id UUID REFERENCES users(id)
        ON DELETE SET NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_PAYMENT',

    subtotal NUMERIC(12, 2) NOT NULL,
    discount_amount NUMERIC(12, 2) NOT NULL,
    shipping_fee NUMERIC(12, 2) NOT NULL,
    total_amount NUMERIC(12, 2) NOT NULL,

    shipping_address_snapshot JSONB NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),


    CONSTRAINT uk_order_number
        UNIQUE (order_number),

    CONSTRAINT chk_order_status
        CHECK (status IN (
            'PENDING_PAYMENT',
            'PAID',
            'PROCESSING',
            'SHIPPED',
            'DELIVERED',
            'CANCELLED',
            'PAYMENT_FAILED'
        )),

    CONSTRAINT chk_order_subtotal
        CHECK (subtotal >= 0),

    CONSTRAINT chk_order_discount_amount
        CHECK (discount_amount >= 0),

    CONSTRAINT chk_order_shipping_fee
        CHECK (shipping_fee >= 0),

    CONSTRAINT chk_order_total_amount
        CHECK (total_amount > 0),

    CONSTRAINT chk_order_total_calculation
        CHECK (total_amount = subtotal - discount_amount + shipping_fee),

    CONSTRAINT chk_order_discount_limit
        CHECK (discount_amount <= subtotal)
);