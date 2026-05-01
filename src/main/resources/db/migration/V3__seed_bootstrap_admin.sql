-- V3: Seed one bootstrap admin account for initial access
-- Initial login:
--   username: admin
--   password: Admin123!
-- Change this password immediately after first login.

INSERT INTO users (
    username,
    password_hash,
    display_name,
    role,
    is_active,
    status,
    must_change_password,
    temporary_password_expires_at,
    created_at,
    updated_at
)
SELECT
    'admin',
    '$2y$10$iojrSzh8XxyE/ubUle.ZXeOBD7/WxpCUnXvqP3mAtIZfLEXl15otu',
    'Bootstrap Admin',
    'admin',
    1,
    'ACTIVE',
    0,
    NULL,
    NOW(),
    NOW()
WHERE NOT EXISTS (
    SELECT 1
    FROM users
    WHERE username = 'admin'
);
