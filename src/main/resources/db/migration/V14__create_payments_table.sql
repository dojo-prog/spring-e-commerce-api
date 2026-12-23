CREATE TABLE payments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id UUID NOT NULL REFERENCES orders(id)
        ON DELETE RESTRICT,

    amount NUMERIC(12, 2) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    payment_method VARCHAR(30) NOT NULL,

    transaction_reference VARCHAR(255),

    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),


    CONSTRAINT uk_payment_order
        UNIQUE (order_id),

    CONSTRAINT chk_payment_amount
        CHECK (amount > 0),

    CONSTRAINT chk_payment_status
        CHECK (status IN (
            'PENDING',
            'SUCCESS',
            'FAILED',
            'REFUNDED'
        )),

    CONSTRAINT chk_payment_method
        CHECK (payment_method IN (
            'CREDIT_CARD',
            'E_WALLET',
            'BANK_TRANSFER',
            'CASH_ON_DELIVERY'
        ))
);