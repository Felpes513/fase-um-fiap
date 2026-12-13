CREATE EXTENSION IF NOT EXISTS "pgcrypto"; 

CREATE TABLE tb_address (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    street VARCHAR(150) NOT NULL,
    number VARCHAR(10) NOT NULL,
    complement VARCHAR(100),

    neighborhood VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(2) NOT NULL,
    zip_code VARCHAR(10) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tb_users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    full_name VARCHAR(50) NOT NULL,
    email VARCHAR(45) NOT NULL UNIQUE,
    login VARCHAR(12) NOT NULL UNIQUE,
    hash_password TEXT NOT NULL,
    restaurant_owner BOOLEAN NOT NULL,

    address_id UUID NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_users_address
        FOREIGN KEY (address_id)
        REFERENCES tb_address(id)
);

CREATE INDEX idx_address_zip_code
    ON tb_address(zip_code);