START TRANSACTION;

SET @created_by = 1;
SET @updated_by = 1;
SET @upload_by = 1;
SET @status = 1;
SET @now = NOW(6);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'DASHBOARD', 'Dashboard Overview', 'fas fa-chart-pie', 'Dashboard', 10, @status, '/', @created_by, @updated_by, @upload_by, NULL);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'SHOP', 'Shop Management', 'fas fa-store', 'Shop', 20, @status, '#', @created_by, @updated_by, @upload_by, NULL);
SET @shop_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'SHOP_MANAGE', 'Shops Manage', NULL, 'Shops Manage', 10, @status, '/shop', @created_by, @updated_by, @upload_by, @shop_id),
(@now, @now, 'SHOP_ITEMS', 'Shop Items', NULL, 'Items', 20, @status, '/shop/items', @created_by, @updated_by, @upload_by, @shop_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'ORDERS', 'Orders Management', 'fas fa-shopping-bag', 'Orders', 30, @status, '#', @created_by, @updated_by, @upload_by, NULL);
SET @orders_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'ORDERS_SEARCH', 'Orders Search', NULL, 'Orders Search', 10, @status, '/orders', @created_by, @updated_by, @upload_by, @orders_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'PRODUCTS', 'Products Management', 'fas fa-box', 'Products', 40, @status, '#', @created_by, @updated_by, @upload_by, NULL);
SET @products_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'PRODUCT_SETUP', 'Product Setup', NULL, 'Setup', 10, @status, '/product', @created_by, @updated_by, @upload_by, @products_id),
(@now, @now, 'PRODUCT_SEARCH', 'Product Search', NULL, 'Product Search', 20, @status, '/products', @created_by, @updated_by, @upload_by, @products_id),
(@now, @now, 'PRODUCT_ITEM_SEARCH', 'Item Search', NULL, 'Item Search', 30, @status, '/products/items', @created_by, @updated_by, @upload_by, @products_id),
(@now, @now, 'PRODUCT_ITEM_IMPORT', 'Item Import', NULL, 'Import', 40, @status, '/products/item-import', @created_by, @updated_by, @upload_by, @products_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'PROMOTIONS', 'Promotions Management', 'fas fa-bullhorn', 'Promotions', 50, @status, '#', @created_by, @updated_by, @upload_by, NULL);
SET @promotions_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'PROMO_COUPONS', 'Coupons', NULL, 'Coupons', 10, @status, '/coupons', @created_by, @updated_by, @upload_by, @promotions_id),
(@now, @now, 'PROMO_LIST', 'Promotion List', NULL, 'Promotion List', 20, @status, '/promotions', @created_by, @updated_by, @upload_by, @promotions_id),
(@now, @now, 'PROMO_CREATE', 'Create Promotion', NULL, 'Create Promotion', 30, @status, '/promotion', @created_by, @updated_by, @upload_by, @promotions_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'CUSTOMER', 'Customer Management', 'fas fa-users', 'Customer', 60, @status, '#', @created_by, @updated_by, @upload_by, NULL);
SET @customer_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'CUSTOMER_SEARCH', 'Customer Search', NULL, 'Customer Search', 10, @status, '/customers', @created_by, @updated_by, @upload_by, @customer_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'USER_CONTROL', 'User Control', 'fas fa-user-shield', 'User Control', 70, @status, '#', @created_by, @updated_by, @upload_by, NULL);
SET @user_control_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'USER_LIST', 'Users', NULL, 'Users', 10, @status, '/users', @created_by, @updated_by, @upload_by, @user_control_id),
(@now, @now, 'ROLE_LIST', 'Roles', NULL, 'Roles', 20, @status, '/roles', @created_by, @updated_by, @upload_by, @user_control_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'LOCATION', 'Location Management', 'fas fa-map-marked-alt', 'Location', 80, @status, '#', @created_by, @updated_by, @upload_by, NULL);
SET @location_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'LOCATION_STATE', 'State', NULL, 'State', 10, @status, '/states', @created_by, @updated_by, @upload_by, @location_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'LOCATION_CITY_GRP', 'City Group', NULL, 'City', 20, @status, '#', @created_by, @updated_by, @upload_by, @location_id);
SET @city_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'CITY_SETUP', 'City Setup', NULL, 'Setup', 10, @status, '/city', @created_by, @updated_by, @upload_by, @city_id),
(@now, @now, 'CITY_SEARCH', 'City Search', NULL, 'City Search', 20, @status, '/cities', @created_by, @updated_by, @upload_by, @city_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'LOCATION_ZONE_GRP', 'Zone Group', NULL, 'Zone', 30, @status, '#', @created_by, @updated_by, @upload_by, @location_id);
SET @zone_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'ZONE_SETUP', 'Zone Setup', NULL, 'Setup', 10, @status, '/zone', @created_by, @updated_by, @upload_by, @zone_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'MASTER_DATA', 'Master Data', 'fas fa-database', 'Master Data', 90, @status, '#', @created_by, @updated_by, @upload_by, NULL);
SET @master_data_id = LAST_INSERT_ID();

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id) VALUES
(@now, @now, 'MASTER_CURRENCY', 'Currency Setup', NULL, 'Currency', 10, @status, '/currency-setup', @created_by, @updated_by, @upload_by, @master_data_id),
(@now, @now, 'MASTER_BRANDS', 'Brands', NULL, 'Brands', 20, @status, '/brands', @created_by, @updated_by, @upload_by, @master_data_id),
(@now, @now, 'MASTER_BANNERS', 'Banners', NULL, 'Banners', 30, @status, '/banners', @created_by, @updated_by, @upload_by, @master_data_id),
(@now, @now, 'MASTER_PRODUCT_TYPES', 'Product Type', NULL, 'Product Type', 40, @status, '/product-types', @created_by, @updated_by, @upload_by, @master_data_id),
(@now, @now, 'MASTER_PRODUCT_CAT', 'Product Category', NULL, 'Product Category', 50, @status, '/manage-product-category', @created_by, @updated_by, @upload_by, @master_data_id),
(@now, @now, 'MASTER_COLOR_TEMP', 'Color Template', NULL, 'Color Template', 60, @status, '/color-templates', @created_by, @updated_by, @upload_by, @master_data_id),
(@now, @now, 'MASTER_SIZE_TEMP', 'Size Template', NULL, 'Size Template', 70, @status, '/size-template', @created_by, @updated_by, @upload_by, @master_data_id),
(@now, @now, 'MASTER_DELIVERY', 'Delivery Method', NULL, 'Delivery Method', 80, @status, '/delivery-methods', @created_by, @updated_by, @upload_by, @master_data_id),
(@now, @now, 'MASTER_PAYMENT', 'Payment Types', NULL, 'Payment Types', 90, @status, '/payment-types', @created_by, @updated_by, @upload_by, @master_data_id);

INSERT INTO menus (created_time, updated_time, code, description, icon, name, sequence, status, url, created_by, updated_by, upload_by, parent_id)
VALUES (@now, @now, 'SETTINGS', 'System Settings', 'fas fa-sliders-h', 'Settings', 100, @status, '/settings', @created_by, @updated_by, @upload_by, NULL);

COMMIT;