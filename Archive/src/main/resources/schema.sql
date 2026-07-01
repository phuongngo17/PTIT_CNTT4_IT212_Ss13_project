-- ============================================================
-- SMART E-SHOP DATABASE SCHEMA
-- Version: 1.0 | MySQL 8.0
-- Normalization: 3NF
-- ============================================================

CREATE DATABASE IF NOT EXISTS smart_eshop
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_eshop;

-- ============================================================
-- TABLE: categories
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100)    NOT NULL UNIQUE,
    description VARCHAR(255),
    PRIMARY KEY (id),
    INDEX idx_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    full_name       VARCHAR(100)    NOT NULL,
    email           VARCHAR(150)    NOT NULL UNIQUE,
    password        VARCHAR(255)    NOT NULL,
    phone           VARCHAR(15),
    address         VARCHAR(255),
    role            ENUM('CUSTOMER','STAFF','MANAGER') NOT NULL DEFAULT 'CUSTOMER',
    enabled         BOOLEAN         NOT NULL DEFAULT TRUE,
    failed_attempts INT             NOT NULL DEFAULT 0,
    lock_time       DATETIME,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE INDEX idx_user_email (email),
    INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: products
-- ============================================================
CREATE TABLE IF NOT EXISTS products (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    name            VARCHAR(200)    NOT NULL,
    description     TEXT,
    price           DECIMAL(15,2)   NOT NULL,
    stock_quantity  INT             NOT NULL DEFAULT 0,
    image_url       VARCHAR(500),
    brand           VARCHAR(100),
    is_deleted      BOOLEAN         NOT NULL DEFAULT FALSE,
    category_id     BIGINT          NOT NULL,
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_product_name (name),
    INDEX idx_product_category (category_id),
    INDEX idx_product_deleted (is_deleted),
    INDEX idx_product_price (price),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id)
        REFERENCES categories(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: orders
-- ============================================================
CREATE TABLE IF NOT EXISTS orders (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    user_id         BIGINT          NOT NULL,
    status          ENUM('PENDING_PAYMENT','PAID','PROCESSING','SHIPPED','DELIVERED','CANCELLED','PAYMENT_FAILED')
                                    NOT NULL DEFAULT 'PENDING_PAYMENT',
    total_amount    DECIMAL(15,2)   NOT NULL,
    shipping_address VARCHAR(500)   NOT NULL,
    payment_method  VARCHAR(50)     NOT NULL,
    note            VARCHAR(500),
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_order_user_id (user_id),
    INDEX idx_order_status (status),
    INDEX idx_order_created_at (created_at),
    CONSTRAINT fk_order_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: order_items
-- ============================================================
CREATE TABLE IF NOT EXISTS order_items (
    id                      BIGINT          NOT NULL AUTO_INCREMENT,
    order_id                BIGINT          NOT NULL,
    product_id              BIGINT          NOT NULL,
    quantity                INT             NOT NULL,
    unit_price              DECIMAL(15,2)   NOT NULL,
    product_name_snapshot   VARCHAR(200)    NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_order_item_order_id (order_id),
    INDEX idx_order_item_product_id (product_id),
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id)
        REFERENCES orders(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_order_item_product FOREIGN KEY (product_id)
        REFERENCES products(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: carts
-- ============================================================
CREATE TABLE IF NOT EXISTS carts (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL UNIQUE,
    updated_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE INDEX idx_cart_user_id (user_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- TABLE: cart_items
-- ============================================================
CREATE TABLE IF NOT EXISTS cart_items (
    id          BIGINT  NOT NULL AUTO_INCREMENT,
    cart_id     BIGINT  NOT NULL,
    product_id  BIGINT  NOT NULL,
    quantity    INT     NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_cart_item_cart_id (cart_id),
    INDEX idx_cart_item_product_id (product_id),
    CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id)
        REFERENCES carts(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_cart_item_product FOREIGN KEY (product_id)
        REFERENCES products(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- SAMPLE DATA
-- ============================================================

INSERT IGNORE INTO categories (name, description) VALUES
    ('Smartphone', 'Mobile phones and smartphones'),
    ('Laptop',     'Laptops and notebooks'),
    ('Tablet',     'Tablets and iPads'),
    ('Accessory',  'Phone and laptop accessories');

-- Default admin password: Admin@123 (BCrypt-12 hash)
INSERT IGNORE INTO users (full_name, email, password, role, enabled) VALUES
    ('System Manager', 'manager@technova.com',
     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewYppT92Ktu5RFq2',
     'MANAGER', TRUE),
    ('Warehouse Staff', 'staff@technova.com',
     '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewYppT92Ktu5RFq2',
     'STAFF', TRUE);

INSERT IGNORE INTO products (name, description, price, stock_quantity, brand, category_id) VALUES
    ('iPhone 15 Pro',       'Apple A17 Pro chip, 48MP camera', 29990000, 100, 'Apple', 1),
    ('Samsung Galaxy S24',  'Snapdragon 8 Gen 3, 200MP',       25990000, 80,  'Samsung', 1),
    ('MacBook Pro M3',      '16-inch, M3 chip, 18GB RAM',      59990000, 30,  'Apple', 2),
    ('Dell XPS 15',         'Intel i9, RTX 4070, 32GB RAM',    45990000, 25,  'Dell', 2),
    ('iPad Pro 12.9',       'M2 chip, Liquid Retina XDR',      27990000, 50,  'Apple', 3);
