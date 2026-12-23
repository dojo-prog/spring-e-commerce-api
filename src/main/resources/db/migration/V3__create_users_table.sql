CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    email VARCHAR(255) NOT NULL, 
    password VARCHAR(255) NOT NULL, 

    first_name VARCHAR(150) NOT NULL, 
    last_name VARCHAR(150) NOT NULL, 
    role VARCHAR(30) NOT NULL DEFAULT 'CUSTOMER', 

    enabled BOOLEAN NOT NULL DEFAULT true,

    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),


    CONSTRAINT uk_user_email
        UNIQUE (email),

    CONSTRAINT chk_user_role 
        CHECK (role IN ('CUSTOMER', 'ADMIN', 'INVENTORY_MANAGER'))
);