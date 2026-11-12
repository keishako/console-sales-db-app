CREATE DATABASE IF NOT EXISTS console_sales_db;
USE console_sales_db;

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