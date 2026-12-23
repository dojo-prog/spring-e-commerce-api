CREATE TABLE order_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id UUID NOT NULL REFERENCES orders(id)
        ON DELETE CASCADE,

    product_id UUID REFERENCES products(id)
        ON DELETE SET NULL,

    product_name VARCHAR(150) NOT NULL,
    sku VARCHAR(255) NOT NULL,

    unit_price NUMERIC(12, 2) NOT NULL,
    quantity INTEGER NOT NULL,
    line_total NUMERIC(12, 2) NOT NULL,

    CONSTRAINT chk_order_item_unit_price
        CHECK (unit_price >= 0),

    CONSTRAINT chk_order_item_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_order_item_line_total
        CHECK (line_total = unit_price * quantity)
);