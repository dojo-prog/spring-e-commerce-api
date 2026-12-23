CREATE TABLE addresses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL REFERENCES users(id)
        ON DELETE CASCADE, 

    recipient_name VARCHAR(300) NOT NULL, 
    phone_number VARCHAR(11), 
    
    address_line TEXT NOT NULL, 
    barangay VARCHAR(150) NOT NULL, 
    city VARCHAR(150) NOT NULL, 
    province VARCHAR(150) NOT NULL, 
    postal_code VARCHAR(4),

    default_address BOOLEAN NOT NULL DEFAULT false, 

    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);