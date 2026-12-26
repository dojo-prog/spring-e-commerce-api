ALTER TABLE orders
    DROP CONSTRAINT chk_order_status;

ALTER TABLE orders
    ADD CONSTRAINT chk_order_status
    CHECK (status IN (
        'PENDING_PAYMENT',
        'PAID',
        'PROCESSING',
        'SHIPPED',
        'DELIVERED',
        'CANCELLED',
        'PAYMENT_FAILED',
        'CANCELLATION_PENDING'
    ));
