-- V1: Initial schema for my-jualan sales application

CREATE TABLE users (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)     NOT NULL,
    password_hash VARCHAR(255)    NOT NULL,
    display_name  VARCHAR(100)    NOT NULL,
    role          ENUM('admin','staff') NOT NULL,
    is_active     TINYINT(1)      NOT NULL DEFAULT 1,
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_username (username)
);

CREATE TABLE products (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    sku           VARCHAR(100)    NOT NULL,
    name          VARCHAR(255)    NOT NULL,
    description   TEXT,
    selling_price DECIMAL(15,2)   NOT NULL,
    current_stock INT             NOT NULL DEFAULT 0,
    is_active     TINYINT(1)      NOT NULL DEFAULT 1,
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_products_sku (sku),
    INDEX         idx_products_name (name)
);

CREATE TABLE customers (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name       VARCHAR(255)    NOT NULL,
    phone      VARCHAR(30),
    email      VARCHAR(255),
    address    TEXT,
    notes      TEXT,
    created_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

CREATE TABLE sales (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    sale_number    VARCHAR(50)     NOT NULL,
    sale_datetime  DATETIME        NOT NULL,
    customer_id    BIGINT UNSIGNED,
    salesperson_id BIGINT UNSIGNED NOT NULL,
    total_amount   DECIMAL(15,2)   NOT NULL,
    created_by     BIGINT UNSIGNED NOT NULL,
    created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_sales_sale_number (sale_number),
    INDEX         idx_sales_sale_datetime  (sale_datetime),
    INDEX         idx_sales_salesperson_id (salesperson_id),
    INDEX         idx_sales_customer_id    (customer_id),
    CONSTRAINT fk_sales_customer    FOREIGN KEY (customer_id)    REFERENCES customers (id) ON DELETE RESTRICT,
    CONSTRAINT fk_sales_salesperson FOREIGN KEY (salesperson_id) REFERENCES users     (id) ON DELETE RESTRICT,
    CONSTRAINT fk_sales_created_by  FOREIGN KEY (created_by)     REFERENCES users     (id) ON DELETE RESTRICT
);

CREATE TABLE sale_items (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    sale_id    BIGINT UNSIGNED NOT NULL,
    product_id BIGINT UNSIGNED NOT NULL,
    quantity   INT             NOT NULL,
    unit_price DECIMAL(15,2)   NOT NULL,
    subtotal   DECIMAL(15,2)   NOT NULL,
    PRIMARY KEY (id),
    INDEX      idx_sale_items_sale_id    (sale_id),
    INDEX      idx_sale_items_product_id (product_id),
    CONSTRAINT fk_sale_items_sale    FOREIGN KEY (sale_id)    REFERENCES sales    (id) ON DELETE CASCADE,
    CONSTRAINT fk_sale_items_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE RESTRICT,
    CONSTRAINT chk_sale_items_qty CHECK (quantity > 0)
);

CREATE TABLE inventory_movements (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    product_id       BIGINT UNSIGNED NOT NULL,
    movement_type    ENUM('SALE_OUT','RESTOCK_IN','ADJUSTMENT_IN','ADJUSTMENT_OUT') NOT NULL,
    quantity         INT             NOT NULL,
    movement_datetime DATETIME       NOT NULL,
    reference_type   VARCHAR(50),
    reference_id     BIGINT UNSIGNED,
    actor_user_id    BIGINT UNSIGNED,
    unit_cost        DECIMAL(15,2),
    note             TEXT,
    created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_inv_product_id           (product_id),
    INDEX idx_inv_movement_datetime    (movement_datetime),
    INDEX idx_inv_product_datetime     (product_id, movement_datetime),
    CONSTRAINT fk_inv_product    FOREIGN KEY (product_id)    REFERENCES products (id) ON DELETE RESTRICT,
    CONSTRAINT fk_inv_actor_user FOREIGN KEY (actor_user_id) REFERENCES users    (id) ON DELETE SET NULL,
    CONSTRAINT chk_inv_qty CHECK (quantity > 0)
);
