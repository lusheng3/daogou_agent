-- Product catalog core tables: categories, products, and sellable SKUs
CREATE TABLE categories (
    category_code VARCHAR(64) NOT NULL PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE products (
    product_id BIGINT NOT NULL PRIMARY KEY,
    category_code VARCHAR(64) NOT NULL,
    title VARCHAR(200) NOT NULL,
    brand VARCHAR(64) NOT NULL,
    model_name VARCHAR(128) NOT NULL,
    shop_name VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ON_SALE',
    min_price DECIMAL(10, 2) NOT NULL,
    cover_image VARCHAR(512) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    attributes_json TEXT NOT NULL,
    tags_json TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_category FOREIGN KEY (category_code) REFERENCES categories (category_code)
);

CREATE INDEX idx_products_category_status ON products (category_code, status);
CREATE INDEX idx_products_brand ON products (brand);

CREATE TABLE product_skus (
    sku_id VARCHAR(64) NOT NULL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    sku_name VARCHAR(128) NOT NULL,
    color VARCHAR(64) NOT NULL,
    size_spec VARCHAR(64) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_skus_product FOREIGN KEY (product_id) REFERENCES products (product_id)
);

CREATE INDEX idx_skus_product_status ON product_skus (product_id, status);
