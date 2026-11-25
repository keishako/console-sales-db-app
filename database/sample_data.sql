USE console_sales_db;

INSERT INTO console (console_code, console_name, description, unit_price, 
                    quantity_in_stock, release_year, discontinued, brand) VALUES
-- Xbox
('XB01', 'Xbox 360', 'Second-generation Xbox with improved graphics and Xbox Live support', 5500.00, 0, 2005, TRUE, 'Xbox'),
('XB02', 'Xbox One', 'Home console featuring multimedia entertainment and online gaming', 8000.00, 0, 2013, TRUE, 'Xbox'),
('XB03', 'Xbox One S', 'Smaller Xbox One model with 4K video playback support', 10000.00, 0, 2016, TRUE, 'Xbox'),
('XB04', 'Xbox One X', 'Enhanced Xbox One model supporting native 4K gaming', 13000.00, 0, 2017, TRUE, 'Xbox'),
('XB05', 'Xbox Series X', 'High-performance console with 4K gaming and SSD storage', 32000.00, 12, 2020, FALSE, 'Xbox'),
('XB06', 'Xbox Series S', 'Compact all-digital console with SSD storage', 19000.00, 15, 2020, FALSE, 'Xbox'),

-- PlayStation
('PS01', 'PlayStation Portable', 'First handheld console using UMD game discs', 4000.00, 0, 2004, TRUE, 'PlayStation'),
('PS02', 'PlayStation 3', 'HD gaming console with Blu-ray playback and online services', 7000.00, 0, 2006, TRUE, 'PlayStation'),
('PS03', 'PlayStation 4', 'Eighth-generation console with HD gaming and online features', 12000.00, 0, 2013, TRUE, 'PlayStation'),
('PS04', 'PlayStation 4 Pro', 'Enhanced PS4 model supporting improved graphics and 4K output', 15000.00, 0, 2016, TRUE, 'PlayStation'),
('PS05', 'PlayStation 5', 'Ninth-generation console with high-speed SSD and ray tracing', 25000.00, 0, 2020, FALSE, 'PlayStation'),
('PS06', 'PlayStation 5 Slim', 'Smaller PS5 model with detachable disc drive option', 27000.00, 10, 2023, FALSE, 'PlayStation'),
('PS07', 'PlayStation 5 Pro', 'Enhanced PS5 model with improved graphics performance', 42000.00, 5, 2024, FALSE, 'PlayStation'),

-- Nintendo
('NT01', 'Nintendo DS', 'Dual-screen handheld console with touchscreen controls', 3500.00, 0, 2004, TRUE, 'Nintendo'),
('NT02', 'Nintendo Wii', 'Motion-controlled gaming console designed for interactive play', 4500.00, 0, 2006, TRUE, 'Nintendo'),
('NT03', 'Nintendo DSi', 'Upgraded DS with built-in cameras and digital shop', 4000.00, 0, 2008, TRUE, 'Nintendo'),
('NT04', 'Nintendo 3DS', 'Handheld console with glasses-free 3D display', 6000.00, 0, 2011, TRUE, 'Nintendo'),
('NT05', 'Nintendo Wii U', 'Home console featuring a touchscreen GamePad controller', 7000.00, 0, 2012, TRUE, 'Nintendo'),
('NT06', 'Nintendo Switch', 'Hybrid console playable on TV or as a handheld device', 16000.00, 10, 2017, FALSE, 'Nintendo'),
('NT07', 'Nintendo Switch Lite', 'Handheld-only version of the Nintendo Switch', 9000.00, 12, 2019, FALSE, 'Nintendo'),
('NT08', 'Nintendo Switch OLED', 'Switch model featuring a larger OLED display', 18000.00, 8, 2021, FALSE, 'Nintendo'),
('NT09', 'Nintendo Switch 2', 'Next-generation hybrid console with upgraded hardware', 27000.00, 10, 2025, FALSE, 'Nintendo')
;

INSERT INTO customer (customer_number, last_name, first_name, address, city) VALUES 
('CN01', 'Bennett', 'Stefan', '2595 Bristol Trail', 'Sacramento'),
('CN02', 'Hawkins', 'Jeff', '9413 Pearl Trail', 'Sacramento'),
('CN03', 'Hoffman', 'Leslie', '8938 Millbrook Way', 'Sacramento'),
('CN04', 'Bernard', 'Ida', '6313 Adams Square', 'Sacramento'),
('CN05', 'Pittman', 'Marsha', '7575 Freedom Parkway', 'Los Angeles'),
('CN06', 'Roth', 'Olin', '5772 South Square', 'San Francisco'),
('CN07', 'Mora', 'Nickolas', '5320 Hickory Way', 'San Diego'),
('CN08', 'Rose', 'Gregorio', '5687 Stone Street', 'San Jose'),
('CN09', 'Brown', 'Ola', '6594 Oakwood Loop', 'San Jose'),
('CN10', 'Holloway', 'Rex', '1390 West Parkway', 'Los Angeles'),
('CN11', 'Ali', 'Boyce', '659 South Street', 'Los Angeles'),
('CN12', 'Crawford', 'Susan', '8947 Spring Road', 'San Francisco'),
('CN13', 'Shea', 'Evelyn', '5851 Ruby Square', 'San Francisco'),
('CN14', 'Sherman', 'Tessa', '954 Meadow Crossing', 'San Diego'),
('CN15', 'Frost', 'Vera', '8443 Main Lane', 'San Diego')
;

-- INSERT INTO sales_rep (last_name, first_name, assigned_brand, date_hired, activity_status) VALUES
-- sales rep data here

INSERT INTO game (game_code, game_title, console_code, price, quantity_in_stock, discontinued) VALUES
-- Xbox
('G01', 'Starfield', 'XB05', 3000.00, 15, FALSE),
('G02', 'Halo Infinite', 'XB05', 3500.00, 12, FALSE),
('G03', 'Forza Horizon 5', 'XB06', 3490.00, 18, FALSE),
('G04', 'Gears 5', 'XB06', 1990.00, 10, FALSE),
('G05', 'Minecraft: Xbox 360 Edition', 'XB01', 1000.00, 0, TRUE),
('G06', 'Assassin''s Creed', 'XB01', 2000.00, 0, TRUE),

-- PlayStation
('G07', 'Marvel''s Spider-Man: Miles Morales', 'PS05', 2200.00, 14, FALSE),
('G08', 'Marvel''s Spider-Man 2', 'PS06', 4990.00, 20, FALSE),
('G09', 'The Last of Us Part I', 'PS05', 4000.00, 10, FALSE),
('G10', 'Uncharted 2: Among Thieves', 'PS02', 5000.00, 0, TRUE),
('G11', 'Sackboy: A Big Adventure', 'PS04', 1700.00, 8, FALSE),
('G12', 'God of War: Ghost of Sparta', 'PS01', 1800.00, 0, TRUE),

-- Nintendo
('G13', 'Mario Kart World', 'NT09', 4200.00, 20, FALSE),
('G14', 'Pokemon Legends Z-A', 'NT09', 2990.00, 15, FALSE),
('G15', 'Animal Crossing: New Horizons', 'NT06', 2600.00, 18, FALSE),
('G16', 'The Legend of Zelda: Tears of the Kingdom', 'NT06', 2795.00, 12, FALSE),
('G17', 'New Super Mario Bros', 'NT01', 2395.00, 0, TRUE),
('G18', 'New Super Mario Bros. Wii', 'NT02', 2792.00, 0, TRUE)
;

-- INSERT INTO sales_transaction
-- sales_transaction data here
