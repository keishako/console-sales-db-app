
CREATE DATABASE IF NOT EXISTS console_sales_db;
USE console_sales_db;

CREATE TABLE console (
    `console_code` VARCHAR(10) NOT NULL,
    `console_name` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `unit_price` DECIMAL(10,2) NOT NULL,
    `quantity_in_stock` INT NOT NULL DEFAULT 0,
    `release_year` YEAR NOT NULL,
    `discontinued` BOOLEAN NOT NULL DEFAULT FALSE,
    `brand` ENUM('PlayStation', 'Xbox', 'Nintendo') NOT NULL,

    PRIMARY KEY (`console_code`)
);

INSERT INTO console
(console_code, console_name, description, unit_price,
 quantity_in_stock, release_year, discontinued, brand)
VALUES
('PS2', 'PlayStation 2', 'Sony sixth generation home console', 5999.00, 10, 2000, TRUE, 'PlayStation'),
('PSP', 'PlayStation Portable', 'Sony handheld gaming console', 8999.00, 5, 2004, TRUE, 'PlayStation'),
('PS3', 'PlayStation 3', 'Sony seventh generation home console', 12999.00, 8, 2006, TRUE, 'PlayStation'),
('PS4', 'PlayStation 4', 'Sony eighth generation home console', 15999.00, 12, 2013, FALSE, 'PlayStation'),
('X360', 'Xbox 360', 'Microsoft seventh generation home console', 9999.00, 7, 2005, TRUE, 'Xbox'),
('XB1', 'Xbox One', 'Microsoft eighth generation home console', 14999.00, 6, 2013, TRUE, 'Xbox'),
('XSX', 'Xbox Series X', 'Microsoft ninth generation home console', 27999.00, 15, 2020, FALSE, 'Xbox'),
('NDS', 'Nintendo DS', 'Nintendo dual screen handheld console', 5999.00, 9, 2004, TRUE, 'Nintendo'),
('WII', 'Nintendo Wii', 'Nintendo motion controlled home console', 8999.00, 11, 2006, TRUE, 'Nintendo'),
('NSW', 'Nintendo Switch', 'Nintendo hybrid handheld and home console', 16999.00, 20, 2017, FALSE, 'Nintendo');
