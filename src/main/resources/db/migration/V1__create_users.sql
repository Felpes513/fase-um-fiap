
CREATE TABLE tb_address (
    id UUID PRIMARY KEY,
    zip_code VARCHAR(8) NOT NULL,
    street VARCHAR(50) NOT NULL,
    number INTEGER NOT NULL,
    city TEXT NOT NULL,
    state TEXT NOT NULL,
    country TEXT NOT NULL
);

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(180) NOT NULL,
    login VARCHAR(60) NOT NULL,
    password VARCHAR(100) NOT NULL,
    address_id UUID NOT NULL,
    user_type VARCHAR(30) NOT NULL,
    last_updated_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT uk_users_login UNIQUE (login),
    CONSTRAINT uk_users_address UNIQUE (address_id),
    CONSTRAINT fk_users_address
        FOREIGN KEY (address_id) REFERENCES tb_address(id)
);
