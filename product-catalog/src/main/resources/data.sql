-- Product Catalog Module - Initial Data
-- This SQL script populates the product catalog database with initial data
-- Used for development and testing purposes

-- =========================================
-- Categories
-- =========================================

-- Main Categories
INSERT INTO category (name, description, image_url, active, display_order, created_by, updated_by) 
VALUES ('Electronics', 'Electronic devices and gadgets for home and personal use', '/images/categories/electronics.jpg', TRUE, 10, 'system', 'system');

INSERT INTO category (name, description, image_url, active, display_order, created_by, updated_by) 
VALUES ('Clothing', 'Apparel and fashion items for all ages', '/images/categories/clothing.jpg', TRUE, 20, 'system', 'system');

INSERT INTO category (name, description, image_url, active, display_order, created_by, updated_by) 
VALUES ('Home & Kitchen', 'Products for your home and kitchen', '/images/categories/home-kitchen.jpg', TRUE, 30, 'system', 'system');

INSERT INTO category (name, description, image_url, active, display_order, created_by, updated_by) 
VALUES ('Books & Media', 'Books, movies, music and other media', '/images/categories/books-media.jpg', TRUE, 40, 'system', 'system');

INSERT INTO category (name, description, image_url, active, display_order, created_by, updated_by) 
VALUES ('Sports & Outdoors', 'Sporting goods, outdoor gear and equipment', '/images/categories/sports-outdoors.jpg', TRUE, 50, 'system', 'system');

-- Electronics Sub-categories
INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Smartphones', 'Mobile phones and accessories', 1, '/images/categories/smartphones.jpg', TRUE, 11, 'system', 'system');

INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Laptops', 'Portable computers for work and play', 1, '/images/categories/laptops.jpg', TRUE, 12, 'system', 'system');

INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Audio Equipment', 'Headphones, speakers and audio accessories', 1, '/images/categories/audio.jpg', TRUE, 13, 'system', 'system');

INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Cameras', 'Digital cameras and photography equipment', 1, '/images/categories/cameras.jpg', TRUE, 14, 'system', 'system');

-- Clothing Sub-categories
INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Men\'s Clothing', 'Apparel for men', 2, '/images/categories/mens-clothing.jpg', TRUE, 21, 'system', 'system');

INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Women\'s Clothing', 'Apparel for women', 2, '/images/categories/womens-clothing.jpg', TRUE, 22, 'system', 'system');

INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Children\'s Clothing', 'Apparel for kids and infants', 2, '/images/categories/kids-clothing.jpg', TRUE, 23, 'system', 'system');

INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Shoes & Footwear', 'Shoes for all occasions', 2, '/images/categories/footwear.jpg', TRUE, 24, 'system', 'system');

-- Home & Kitchen Sub-categories
INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Furniture', 'Home and office furniture', 3, '/images/categories/furniture.jpg', TRUE, 31, 'system', 'system');

INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Kitchen Appliances', 'Appliances for cooking and food preparation', 3, '/images/categories/kitchen-appliances.jpg', TRUE, 32, 'system', 'system');

INSERT INTO category (name, description, parent_category_id, image_url, active, display_order, created_by, updated_by) 
VALUES ('Home Decor', 'Decorative items for your home', 3, '/images/categories/home-decor.jpg', TRUE, 33, 'system', 'system');

-- =========================================
-- Products
-- =========================================

-- Smartphones
INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('GalacTech Pro X', 'Latest flagship smartphone with 6.7" AMOLED display, 128GB storage, and triple camera system', 
'PHONE-001', 999.99, '/images/products/galactech-pro-x.jpg', 0.19, '160mm x 75mm x 8mm', 6, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('PixelView 5G', 'Mid-range smartphone with excellent camera capabilities and 5G connectivity', 
'PHONE-002', 599.99, '/images/products/pixelview-5g.jpg', 0.18, '155mm x 73mm x 9mm', 6, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('BudgetPhone Lite', 'Affordable smartphone with all essential features and long battery life', 
'PHONE-003', 299.99, '/images/products/budgetphone-lite.jpg', 0.20, '158mm x 74mm x 9.5mm', 6, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('PROMO GalacTech Pro X Plus', 'Premium edition of our flagship model with 512GB storage and enhanced camera system', 
'PROMO-PHONE-004', 1299.99, '/images/products/galactech-pro-x-plus.jpg', 0.21, '165mm x 78mm x 8mm', 6, TRUE, 'system', 'system');

-- Laptops
INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('UltraBook Pro', 'Lightweight ultrabook with 15" display, 16GB RAM, and 512GB SSD', 
'LAPTOP-001', 1299.99, '/images/products/ultrabook-pro.jpg', 1.5, '356mm x 230mm x 16mm', 7, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('GameMaster X', 'High-performance gaming laptop with NVIDIA graphics and RGB keyboard', 
'LAPTOP-002', 1799.99, '/images/products/gamemaster-x.jpg', 2.4, '380mm x 255mm x 24mm', 7, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('BusinessBook', 'Professional laptop for business users with enhanced security features', 
'LAPTOP-003', 1099.99, '/images/products/businessbook.jpg', 1.8, '360mm x 240mm x 18mm', 7, TRUE, 'system', 'system');

-- Audio Equipment
INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('SoundWave Pro Headphones', 'Noise-cancelling over-ear headphones with 30-hour battery life', 
'AUDIO-001', 249.99, '/images/products/soundwave-pro.jpg', 0.3, '190mm x 180mm x 90mm', 8, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('BassPod Wireless Earbuds', 'True wireless earbuds with water resistance and touch controls', 
'AUDIO-002', 129.99, '/images/products/basspod.jpg', 0.05, '25mm x 18mm x 18mm', 8, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('SoundBox Mini', 'Portable Bluetooth speaker with 20W output and 12-hour battery', 
'AUDIO-003', 89.99, '/images/products/soundbox-mini.jpg', 0.45, '120mm x 80mm x 80mm', 8, TRUE, 'system', 'system');

-- Men's Clothing
INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('Classic Fit Oxford Shirt', 'Button-down oxford shirt in 100% cotton', 
'MENS-001', 49.99, '/images/products/oxford-shirt.jpg', 0.3, NULL, 10, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('Slim Fit Jeans', 'Comfortable slim fit jeans in dark wash denim', 
'MENS-002', 59.99, '/images/products/slim-jeans.jpg', 0.6, NULL, 10, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('Casual Polo Shirt', 'Soft cotton polo shirt with contrast collar', 
'MENS-003', 34.99, '/images/products/polo-shirt.jpg', 0.25, NULL, 10, TRUE, 'system', 'system');

-- Women's Clothing
INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('Summer Maxi Dress', 'Floral print maxi dress in lightweight fabric', 
'WOMENS-001', 69.99, '/images/products/maxi-dress.jpg', 0.4, NULL, 11, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('Classic Blazer', 'Professional tailored blazer for work or formal occasions', 
'WOMENS-002', 89.99, '/images/products/womens-blazer.jpg', 0.7, NULL, 11, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('High-Waisted Jeans', 'Stretchy high-waisted jeans with a slim fit', 
'WOMENS-003', 64.99, '/images/products/high-waist-jeans.jpg', 0.65, NULL, 11, TRUE, 'system', 'system');

-- Kitchen Appliances
INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('Professional Stand Mixer', 'Multi-speed stand mixer with 5-quart bowl and attachments', 
'KITCHEN-001', 349.99, '/images/products/stand-mixer.jpg', 10.5, '340mm x 220mm x 350mm', 15, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('Smart Coffee Maker', 'Programmable coffee maker with WiFi connectivity and app control', 
'KITCHEN-002', 129.99, '/images/products/smart-coffee.jpg', 3.2, '250mm x 320mm x 400mm', 15, TRUE, 'system', 'system');

INSERT INTO product (name, description, sku, base_price, image_url, weight, dimensions, category_id, active, created_by, updated_by) 
VALUES ('Air Fryer XL', '6-quart digital air fryer with multiple cooking presets', 
'KITCHEN-003', 119.99, '/images/products/air-fryer.jpg', 5.4, '380mm x 380mm x 380mm', 15, TRUE, 'system', 'system');

-- =========================================
-- Inventory
-- =========================================

-- Smartphones Inventory
INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (1, 75, 5, 25, 50, 'WH-EAST-A1', 'system', 'system');

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (2, 120, 8, 30, 60, 'WH-EAST-A2', 'system', 'system');

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (3, 200, 15, 50, 100, 'WH-EAST-A3', 'system', 'system');

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (4, 50, 10, 20, 40, 'WH-EAST-A1', 'system', 'system');

-- Laptops Inventory
INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (5, 30, 3, 10, 20, 'WH-CENTRAL-B1', 'system', 'system');

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (6, 25, 2, 10, 15, 'WH-CENTRAL-B1', 'system', 'system');

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (7, 40, 5, 15, 30, 'WH-CENTRAL-B2', 'system', 'system');

-- Audio Equipment Inventory
INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (8, 100, 12, 25, 50, 'WH-EAST-C1', 'system', 'system');

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (9, 150, 20, 35, 70, 'WH-EAST-C2', 'system', 'system');

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (10, 80, 8, 20, 40, 'WH-EAST-C3', 'system', 'system');

-- Clothing Inventory (Sample)
INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (11, 200, 15, 40, 100, 'WH-WEST-D1', 'system', 'system');

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (12, 180, 10, 35, 90, 'WH-WEST-D2', 'system', 'system');

-- Kitchen Inventory (Sample)
INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (19, 40, 5, 15, 25, 'WH-SOUTH-E1', 'system', 'system');

INSERT INTO inventory (product_id, quantity_available, reserved_quantity, reorder_point, reorder_quantity, location_code, created_by, updated_by) 
VALUES (20, 65, 8, 20, 40, 'WH-SOUTH-E2', 'system', 'system');

-- =========================================
-- Price Rules
-- =========================================

-- Product-specific discounts
INSERT INTO price_rule (name, description, product_id, discount_type, discount_value, start_date, end_date, active, priority, minimum_quantity, created_by, updated_by)
VALUES ('Flagship Phone Discount', 'Limited time offer on our premium smartphone', 
1, 'PERCENTAGE', 10.00, CURRENT_DATE(), DATEADD('MONTH', 1, CURRENT_DATE()), TRUE, 10, 1, 'system', 'system');

INSERT INTO price_rule (name, description, product_id, discount_type, discount_value, start_date, end_date, active, priority, minimum_quantity, created_by, updated_by)
VALUES ('Promotional Phone Special', 'Special discount for our promotional model', 
4, 'PERCENTAGE', 15.00, CURRENT_DATE(), DATEADD('MONTH', 2, CURRENT_DATE()), TRUE, 5, 1, 'system', 'system');

INSERT INTO price_rule (name, description, product_id, discount_type, discount_value, minimum_quantity, maximum_quantity, active, priority, created_by, updated_by)
VALUES ('Gaming Laptop Bundle Deal', 'Buy a gaming laptop with 3 or more accessories and save',
6, 'PERCENTAGE', 12.00, 4, 10, TRUE, 15, 'system', 'system');

-- Category-specific discounts
INSERT INTO price_rule (name, description, category_id, discount_type, discount_value, start_date, end_date, active, priority, minimum_quantity, created_by, updated_by)
VALUES ('Summer Electronics Sale', '5% off all electronics for summer', 
1, 'PERCENTAGE', 5.00, CURRENT_DATE(), DATEADD('MONTH', 3, CURRENT_DATE()), TRUE, 20, 1, 'system', 'system');

INSERT INTO price_rule (name, description, category_id, discount_type, discount_value, start_date, end_date, active, priority, minimum_quantity, created_by, updated_by)
VALUES ('Audio Equipment Promotion', '10% off all audio equipment', 
8, 'PERCENTAGE', 10.00, CURRENT_DATE(), DATEADD('WEEK', 2, CURRENT_DATE()), TRUE, 12, 1, 'system', 'system');

INSERT INTO price_rule (name, description, category_id, discount_type, discount_value, active, priority, minimum_quantity, maximum_quantity, created_by, updated_by)
VALUES ('Bulk Clothing Discount', 'Save when buying multiple clothing items', 
2, 'PERCENTAGE', 15.00, TRUE, 25, 3, NULL, 'system', 'system');

-- Volume-based discounts
INSERT INTO price_rule (name, description, product_id, discount_type, discount_value, minimum_quantity, maximum_quantity, active, priority, created_by, updated_by)
VALUES ('Bulk Phone Purchase', 'Discount on bulk purchase of budget phones', 
3, 'PERCENTAGE', 20.00, 5, 20, TRUE, 8, 'system', 'system');

INSERT INTO price_rule (name, description, category_id, discount_type, discount_value, minimum_quantity, maximum_quantity, active, priority, created_by, updated_by)
VALUES ('Kitchen Appliance Bundle', 'Save on multiple kitchen appliance purchases', 
15, 'FIXED_AMOUNT', 50.00, 2, 5, TRUE, 18, 'system', 'system');

-- Special promotions
INSERT INTO price_rule (name, description, product_id, discount_type, discount_value, start_date, end_date, active, priority, minimum_quantity, created_by, updated_by)
VALUES ('Flash Sale - Wireless Earbuds', '24-hour special price on wireless earbuds', 
9, 'FIXED_PRICE', 99.99, CURRENT_DATE(), DATEADD('DAY', 1, CURRENT_DATE()), TRUE, 1, 1, 'system', 'system');

-- =========================================
-- Product Reviews
-- =========================================

-- Reviews for GalacTech Pro X
INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (1, 1001, 'TechEnthusiast', 5, 'Best Phone Ever!', 
'I\'ve been using this phone for a month now and I\'m absolutely blown away by the camera quality and battery life. The screen is crystal clear and the processor handles everything I throw at it with ease. Highly recommend!', 
DATEADD('DAY', -15, CURRENT_DATE()), TRUE, 42, TRUE, 'system', 'system');

INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (1, 1002, 'MobileGuru', 4, 'Great phone with minor issues', 
'Overall excellent device. Great performance, amazing display, and the camera is top-notch. Only giving 4 stars because the battery life could be better and it heats up a bit during gaming sessions.', 
DATEADD('DAY', -22, CURRENT_DATE()), TRUE, 18, TRUE, 'system', 'system');

INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (1, 1003, 'CasualUser', 5, 'Perfect for everyday use', 
'Coming from an older model, this phone exceeds all my expectations. The interface is intuitive, photos look professional, and I love the design. Battery easily lasts all day for my usage.', 
DATEADD('DAY', -7, CURRENT_DATE()), TRUE, 9, TRUE, 'system', 'system');

-- Reviews for PixelView 5G
INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (2, 1004, 'PhotoBuff', 5, 'Camera quality is unbelievable', 
'Bought this phone specifically for the camera and wasn\'t disappointed. The night mode is incredible and portrait shots look like they were taken with a DSLR. The 5G connectivity is also super fast in my area.', 
DATEADD('DAY', -30, CURRENT_DATE()), TRUE, 27, TRUE, 'system', 'system');

INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (2, 1005, 'ValueHunter', 4, 'Great mid-range option', 
'Excellent value for the price point. Performance is smooth, camera is fantastic, and battery life is decent. The only drawback is the plastic back, but with a case it\'s not noticeable.', 
DATEADD('DAY', -18, CURRENT_DATE()), TRUE, 13, TRUE, 'system', 'system');

-- Reviews for UltraBook Pro
INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (5, 1006, 'RemoteWorker', 5, 'Perfect for productivity', 
'This laptop checks all the boxes for a professional on the go. It\'s lightweight, the battery lasts 8+ hours, and performance is snappy for all my work applications. The display is crisp and the keyboard is comfortable for long typing sessions.', 
DATEADD('DAY', -45, CURRENT_DATE()), TRUE, 31, TRUE, 'system', 'system');

INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (5, 1007, 'TechWriter', 4, 'Almost perfect ultrabook', 
'Very impressed with the build quality and performance. The SSD is lightning fast and having 16GB RAM means no slowdowns with multiple applications. Only complaint is the webcam quality could be better for video conferences.', 
DATEADD('DAY', -60, CURRENT_DATE()), TRUE, 22, TRUE, 'system', 'system');

-- Reviews for GameMaster X
INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (6, 1008, 'ProGamer', 5, 'Beast of a gaming laptop', 
'Runs every game I throw at it on max settings with amazing framerates. The cooling system is effective even during intense gaming sessions. The RGB keyboard and overall aesthetic is also a nice touch.', 
DATEADD('DAY', -14, CURRENT_DATE()), TRUE, 45, TRUE, 'system', 'system');

-- Reviews for SoundWave Pro Headphones
INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (8, 1009, 'AudiophileGuy', 5, 'Incredible sound quality', 
'These headphones deliver crystal clear sound with deep, punchy bass. The noise cancellation is among the best I\'ve experienced - perfect for flights or noisy offices. Comfortable to wear for hours and the battery life is impressive.', 
DATEADD('DAY', -20, CURRENT_DATE()), TRUE, 36, TRUE, 'system', 'system');

INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (8, 1010, 'CasualListener', 3, 'Good but overpriced', 
'Sound quality is excellent and the noise cancellation works well. However, I find them a bit heavy for extended wear and the app could use some improvements. For the price, I expected perfect comfort as well.', 
DATEADD('DAY', -25, CURRENT_DATE()), TRUE, 8, TRUE, 'system', 'system');

-- Unapproved review (for demonstration)
INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (8, 1011, 'AudioFan', 2, 'Disappointed with quality control', 
'My first pair had issues with the right speaker. Got a replacement but the noise cancellation doesn\'t work properly. When it works, sound is good, but inconsistent quality makes it frustrating.', 
DATEADD('DAY', -2, CURRENT_DATE()), TRUE, 0, FALSE, 'system', 'system');

-- Reviews for Air Fryer XL
INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (21, 1012, 'HomeChef', 5, 'Game-changer for healthy cooking', 
'This air fryer has completely changed how I cook. Food comes out crispy and delicious with minimal oil. The 6-quart capacity is perfect for my family of four, and the presets take the guesswork out of cooking times.', 
DATEADD('DAY', -10, CURRENT_DATE()), TRUE, 19, TRUE, 'system', 'system');

INSERT INTO product_review (product_id, user_id, user_name, rating, title, content, review_date, verified, helpful_votes, approved, created_by, updated_by)
VALUES (21, 1013, 'KitchenGadgetLover', 5, 'Worth every penny', 
'I use this air fryer daily now. It preheats quickly, cooks evenly, and cleanup is a breeze. I\'ve made everything from french fries to chicken wings to vegetables, and everything turns out great. No more using the big oven for small meals!', 
DATEADD('DAY', -5, CURRENT_DATE()), TRUE, 7, TRUE, 'system', 'system');