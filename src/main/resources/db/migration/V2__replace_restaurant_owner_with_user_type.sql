ALTER TABLE tb_users
    ADD COLUMN user_type VARCHAR(30);

UPDATE tb_users
SET user_type = CASE
    WHEN restaurant_owner THEN 'DONO_RESTAURANTE'
    ELSE 'CLIENTE'
END;

ALTER TABLE tb_users
    ALTER COLUMN user_type SET NOT NULL;

ALTER TABLE tb_users
    DROP COLUMN restaurant_owner;
