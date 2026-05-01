-- V2: Add user onboarding fields for admin-managed registration and forced password change

ALTER TABLE users
    ADD COLUMN status                        ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE' AFTER is_active,
    ADD COLUMN must_change_password          TINYINT(1)                NOT NULL DEFAULT 0         AFTER status,
    ADD COLUMN temporary_password_expires_at DATETIME                                             AFTER must_change_password;
