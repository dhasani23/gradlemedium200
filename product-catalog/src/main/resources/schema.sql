-- Product Catalog Module Database Schema
-- This schema defines the tables for the product-catalog module

-- Drop tables if they exist to ensure clean schema creation
DROP TABLE IF EXISTS product_review;
DROP TABLE IF EXISTS price_rule;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS category;

-- Category table
CREATE TABLE category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description CLOB,
    image_url VARCHAR(255),
    parent_category_id BIGINT,
    active BOOLEAN DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version INT DEFAULT 0,
    FOREIGN KEY (parent_category_id) REFERENCES category(id)
);

-- Create index for category name
CREATE INDEX idx_category_name ON category(name);
CREATE INDEX idx_category_parent ON category(parent_category_id);

-- Product table
CREATE TABLE product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description CLOB,
    sku VARCHAR(50) NOT NULL UNIQUE,
    base_price DECIMAL(10,2) NOT NULL,
    image_url VARCHAR(255),
    weight DOUBLE,
    dimensions VARCHAR(100),
    category_id BIGINT NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version INT DEFAULT 0,
    FOREIGN KEY (category_id) REFERENCES category(id)
);

-- Create indexes for product fields
CREATE INDEX idx_product_name ON product(name);
CREATE INDEX idx_product_sku ON product(sku);
CREATE INDEX idx_product_category ON product(category_id);
CREATE INDEX idx_product_active ON product(active);

-- Inventory table
CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    quantity_available INT NOT NULL DEFAULT 0,
    reserved_quantity INT NOT NULL DEFAULT 0,
    reorder_point INT NOT NULL DEFAULT 0,
    reorder_quantity INT NOT NULL DEFAULT 0,
    last_restock_date TIMESTAMP,
    location_code VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version INT DEFAULT 0,
    FOREIGN KEY (product_id) REFERENCES product(id),
    UNIQUE (product_id)
);

-- Create indexes for inventory
CREATE INDEX idx_inventory_product ON inventory(product_id);
CREATE INDEX idx_inventory_location ON inventory(location_code);

-- Price Rule table
CREATE TABLE price_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    product_id BIGINT,
    category_id BIGINT,
    discount_type VARCHAR(20) NOT NULL,
    discount_value DECIMAL(10,2) NOT NULL,
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    active BOOLEAN DEFAULT TRUE,
    priority INT DEFAULT 0,
    minimum_quantity INT DEFAULT 1,
    maximum_quantity INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version INT DEFAULT 0,
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (category_id) REFERENCES category(id),
    CHECK (product_id IS NOT NULL OR category_id IS NOT NULL)
);

-- Create indexes for price rules
CREATE INDEX idx_price_rule_product ON price_rule(product_id);
CREATE INDEX idx_price_rule_category ON price_rule(category_id);
CREATE INDEX idx_price_rule_dates ON price_rule(start_date, end_date);
CREATE INDEX idx_price_rule_active ON price_rule(active);

-- Product Review table
CREATE TABLE product_review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    user_name VARCHAR(100) NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    title VARCHAR(100),
    content CLOB,
    review_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    verified BOOLEAN DEFAULT FALSE,
    helpful_votes INT DEFAULT 0,
    approved BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_by VARCHAR(50),
    version INT DEFAULT 0,
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- Create indexes for product reviews
CREATE INDEX idx_review_product ON product_review(product_id);
CREATE INDEX idx_review_user ON product_review(user_id);
CREATE INDEX idx_review_approved ON product_review(approved);
CREATE INDEX idx_review_rating ON product_review(rating);

-- Initial data for testing
-- Top-level categories
INSERT INTO category (name, description, active, display_order) VALUES 
('Electronics', 'Electronic devices and accessories', TRUE, 1),
('Clothing', 'Apparel and fashion items', TRUE, 2),
('Home & Kitchen', 'Home goods and kitchen equipment', TRUE, 3),
('Books', 'Books, e-books, and publications', TRUE, 4);

-- Sub-categories
INSERT INTO category (name, description, parent_category_id, active, display_order) 
VALUES ('Smartphones', 'Mobile phones and accessories', 1, TRUE, 1);

INSERT INTO category (name, description, parent_category_id, active, display_order) 
VALUES ('Laptops', 'Portable computers', 1, TRUE, 2);

INSERT INTO category (name, description, parent_category_id, active, display_order) 
VALUES ('Men''s Clothing', 'Clothing items for men', 2, TRUE, 1);

INSERT INTO category (name, description, parent_category_id, active, display_order) 
VALUES ('Women''s Clothing', 'Clothing items for women', 2, TRUE, 2);

-- Sample products
INSERT INTO product (name, description, sku, base_price, category_id, active) 
VALUES ('Premium Smartphone', 'High-end smartphone with advanced features', 'PHONE-001', 999.99, 5, TRUE);

INSERT INTO product (name, description, sku, base_price, category_id, active) 
VALUES ('Business Laptop', 'Powerful laptop for professional use', 'LAPTOP-001', 1299.99, 6, TRUE);

INSERT INTO product (name, description, sku, base_price, category_id, active) 
VALUES ('Classic T-Shirt', 'Comfortable cotton t-shirt', 'TSHIRT-001', 19.99, 7, TRUE);

INSERT INTO product (name, description, sku, base_price, category_id, active) 
VALUES ('Summer Dress', 'Light summer dress', 'DRESS-001', 49.99, 8, TRUE);

-- Sample inventory
INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity) 
VALUES (1, 50, 5, 10, 30);

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity) 
VALUES (2, 30, 2, 5, 10);

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity) 
VALUES (3, 100, 0, 20, 50);

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity) 
VALUES (4, 75, 3, 15, 30);

-- Sample price rules
INSERT INTO price_rule (name, description, product_id, discount_type, discount_value, start_date, end_date, active, priority)
VALUES ('Summer Sale', '20% off smartphones', 1, 'PERCENTAGE', 20.00, CURRENT_DATE(), DATEADD('MONTH', 1, CURRENT_DATE()), TRUE, 1);

INSERT INTO price_rule (name, description, category_id, discount_type, discount_value, start_date, end_date, active, priority)
VALUES ('Clothing Discount', '10% off all clothing items', 2, 'PERCENTAGE', 10.00, CURRENT_DATE(), DATEADD('MONTH', 3, CURRENT_DATE()), TRUE, 2);

-- Sample product reviews
INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, verified, approved)
VALUES (1, 101, 'JohnDoe', 5, 'Amazing phone!', 'This is the best smartphone I have ever used. The camera is amazing.', TRUE, TRUE);

INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, verified, approved)
VALUES (1, 102, 'JaneSmith', 4, 'Great device', 'Very good smartphone, but battery life could be better.', TRUE, TRUE);

INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, verified, approved)
VALUES (2, 101, 'JohnDoe', 5, 'Perfect for work', 'This laptop is very fast and reliable for business use.', TRUE, TRUE);

-- Create enum type for discount types (note: in H2 we use CHECK constraint instead)
-- Alternatively, create a lookup table if needed
-- CREATE TABLE discount_type (
--     id VARCHAR(20) PRIMARY KEY,
--     description VARCHAR(100)
-- );
-- 
-- INSERT INTO discount_type (id, description) VALUES
-- ('PERCENTAGE', 'Percentage discount'),
-- ('FIXED', 'Fixed amount discount'),
-- ('BUY_X_GET_Y', 'Buy X get Y free');