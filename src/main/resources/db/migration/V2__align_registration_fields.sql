-- Preserva os limites do cadastro público e os endereços já existentes.
ALTER TABLE tb_users
    ALTER COLUMN full_name TYPE VARCHAR(150),
    ALTER COLUMN email TYPE VARCHAR(180),
    ALTER COLUMN login TYPE VARCHAR(60);

ALTER TABLE tb_address
    ALTER COLUMN neighborhood DROP NOT NULL,
    ALTER COLUMN state TYPE TEXT,
    ADD COLUMN country TEXT;
