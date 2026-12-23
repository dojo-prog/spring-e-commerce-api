CREATE TABLE inventories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    product_id UUID NOT NULL REFERENCES products(id)
        ON DELETE CASCADE, 
    
    quantity_on_hand INTEGER NOT NULL DEFAULT 0, 
    reserved_quantity INTEGER NOT NULL DEFAULT 0,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),


    CONSTRAINT uk_inventory_product 
        UNIQUE (product_id), 

    CONSTRAINT chk_inventory_quantity_on_hand 
        CHECK (quantity_on_hand >= 0),

    CONSTRAINT chk_inventory_reserved_quantity 
        CHECK (reserved_quantity >= 0), 

    CONSTRAINT chk_inventory_quantity_on_hand_reserved_quantity 
        CHECK (quantity_on_hand >= reserved_quantity)
);