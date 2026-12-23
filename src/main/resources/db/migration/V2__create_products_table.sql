CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(), 

    sku VARCHAR(255) NOT NULL, 
    name VARCHAR(150) NOT NULL, 
    description TEXT, 
    price NUMERIC(12, 2) NOT NULL, 
    
    category_id UUID REFERENCES categories(id)
        ON DELETE SET NULL,

    active BOOLEAN NOT NULL DEFAULT true, 

    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),


    CONSTRAINT uk_product_sku 
        UNIQUE (sku),

    CONSTRAINT uk_product_name_category
        UNIQUE (name, category_id),

    CONSTRAINT chk_product_price
        CHECK (price >= 0) 

);