CREATE TABLE cart_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    cart_id UUID NOT NULL REFERENCES carts(id)
        ON DELETE CASCADE, 
    product_id UUID NOT NULL REFERENCES products(id)
        ON DELETE CASCADE, 

    quantity INTEGER NOT NULL,

    added_at TIMESTAMPTZ NOT NULL DEFAULT now(), 


    CONSTRAINT uk_cart_item_cart_product 
        UNIQUE (cart_id, product_id), 

    CONSTRAINT chk_cart_item_quantity
        CHECK (quantity > 0)
);