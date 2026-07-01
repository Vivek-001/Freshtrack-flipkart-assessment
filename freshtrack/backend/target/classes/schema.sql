CREATE TABLE IF NOT EXISTS app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(80) NOT NULL,
    email VARCHAR(160) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_app_users_username UNIQUE (username),
    CONSTRAINT uk_app_users_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS warehouses (
    warehouse_id VARCHAR(60) NOT NULL,
    name VARCHAR(120) NOT NULL,
    location VARCHAR(180),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (warehouse_id)
);

CREATE TABLE IF NOT EXISTS user_warehouse_mappings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    warehouse_id VARCHAR(60) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_user_warehouse UNIQUE (user_id, warehouse_id),
    CONSTRAINT fk_user_warehouse_user FOREIGN KEY (user_id) REFERENCES app_users(id),
    CONSTRAINT fk_user_warehouse_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id)
);

CREATE TABLE IF NOT EXISTS invoice_lines (
    id BIGINT NOT NULL AUTO_INCREMENT,
    invoice_id VARCHAR(80) NOT NULL,
    vendor_name VARCHAR(160) NOT NULL,
    target_warehouse_id VARCHAR(60) NOT NULL,
    item_sku VARCHAR(100) NOT NULL,
    item_name VARCHAR(180) NOT NULL,
    expected_quantity INT NOT NULL,
    received_quantity INT NOT NULL DEFAULT 0,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_invoice_line_sku_warehouse UNIQUE (invoice_id, item_sku, target_warehouse_id),
    CONSTRAINT fk_invoice_line_warehouse FOREIGN KEY (target_warehouse_id) REFERENCES warehouses(warehouse_id),
    CONSTRAINT chk_expected_quantity_positive CHECK (expected_quantity > 0),
    CONSTRAINT chk_received_quantity_non_negative CHECK (received_quantity >= 0),
    INDEX idx_invoice_lines_invoice (invoice_id),
    INDEX idx_invoice_lines_vendor (vendor_name),
    INDEX idx_invoice_lines_created (created_at)
);

CREATE TABLE IF NOT EXISTS scan_audit (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_timestamp DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    invoice_id VARCHAR(80) NOT NULL,
    item_sku VARCHAR(100) NOT NULL,
    user_id BIGINT NOT NULL,
    warehouse_id VARCHAR(60) NOT NULL,
    action VARCHAR(30) NOT NULL,
    delta INT NOT NULL,
    before_quantity INT NOT NULL,
    after_quantity INT NOT NULL,
    notes VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT fk_scan_audit_user FOREIGN KEY (user_id) REFERENCES app_users(id),
    CONSTRAINT fk_scan_audit_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses(warehouse_id),
    INDEX idx_scan_audit_invoice (invoice_id),
    INDEX idx_scan_audit_timestamp (event_timestamp),
    INDEX idx_scan_audit_user (user_id)
);
