DROP DATABASE IF EXISTS console_sales_db;
CREATE DATABASE console_sales_db;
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

CREATE TABLE customer (
    `customer_number` VARCHAR(10) NOT NULL,
    `last_name` VARCHAR(50) NOT NULL,
    `first_name` VARCHAR(50) NOT NULL,
    `address` VARCHAR(150) NOT NULL,
    `city` VARCHAR(50) NOT NULL,

PRIMARY KEY (`customer_number`)
);

CREATE TABLE sales_rep (
    `sales_rep_id` VARCHAR(10) NOT NULL,
    `last_name` VARCHAR(50) NOT NULL,
    `first_name` VARCHAR(50) NOT NULL,
    `assigned_brand` ENUM('PlayStation', 'Xbox', 'Nintendo') NOT NULL,
    `date_hired` DATE NOT NULL,
    `activity_status` ENUM('Active', 'Inactive') NOT NULL DEFAULT 'Active',

    PRIMARY KEY (`sales_rep_id`)
);

CREATE TABLE game (
    `game_code` VARCHAR(10) NOT NULL,
    `game_title` VARCHAR(100) NOT NULL,
    `console_code` VARCHAR(10) NOT NULL,
    `price` DECIMAL(10,2) NOT NULL,
    `quantity_in_stock` INT NOT NULL DEFAULT 0,
    `discontinued` BOOLEAN NOT NULL DEFAULT FALSE,
    
    PRIMARY KEY (`game_code`),
    FOREIGN KEY (`console_code`) REFERENCES console(`console_code`)
);

-- sales transaction table here (WIP)