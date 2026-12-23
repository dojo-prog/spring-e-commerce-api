CREATE TABLE stock_movements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    product_id UUID REFERENCES products(id)
        ON DELETE SET NULL,

    type VARCHAR(30) NOT NULL, 
    quantity INTEGER NOT NULL, 
    reference_id VARCHAR(255),
    reason TEXT NOT NULL, 

    created_at TIMESTAMPTZ NOT NULL DEFAULT now(), 


    CONSTRAINT chk_stock_movement_type
        CHECK (type IN (
            'STOCK_IN',
            'STOCK_OUT',
            'RESERVATION', 
            'RELEASE', 
            'ADJUSTMENT'
        )),

    CONSTRAINT chk_stock_movement_quantity 
        CHECK (quantity > 0)
);