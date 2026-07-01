INSERT IGNORE INTO warehouses (warehouse_id, name, location, active) VALUES
('WH-BLR-001', 'Bengaluru Produce Hub', 'Bengaluru, Karnataka', TRUE),
('WH-DEL-001', 'Delhi NCR Produce Hub', 'Gurugram, Haryana', TRUE),
('WH-MUM-001', 'Mumbai Produce Hub', 'Mumbai, Maharashtra', TRUE);

-- Password for all seeded users is: password
INSERT IGNORE INTO app_users (id, username, email, password_hash, role, active) VALUES
(1, 'central.admin', 'admin@freshtrack.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CENTRAL_ADMIN', TRUE),
(2, 'hub.bangalore', 'hub.bangalore@freshtrack.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'HUB_USER', TRUE),
(3, 'hub.delhi', 'hub.delhi@freshtrack.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'HUB_USER', TRUE);

INSERT IGNORE INTO user_warehouse_mappings (user_id, warehouse_id) VALUES
(2, 'WH-BLR-001'),
(3, 'WH-DEL-001');

INSERT IGNORE INTO invoice_lines (invoice_id, vendor_name, target_warehouse_id, item_sku, item_name, expected_quantity, received_quantity) VALUES
('INV-BLR-1001', 'Green Valley Farms', 'WH-BLR-001', 'BANANA-ROBUSTA-1KG', 'Banana Robusta 1kg', 40, 0),
('INV-BLR-1001', 'Green Valley Farms', 'WH-BLR-001', 'TOMATO-HYBRID-1KG', 'Tomato Hybrid 1kg', 30, 0),
('INV-DEL-2001', 'North Fresh Produce', 'WH-DEL-001', 'APPLE-SHIMLA-1KG', 'Apple Shimla 1kg', 25, 0);
