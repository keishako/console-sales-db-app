DROP DATABASE IF EXISTS console_sales_db;
CREATE DATABASE console_sales_db;
USE console_sales_db;

CREATE TABLE customer (
`customer_number`INT NOT NULL AUTO_INCREMENT,
`last_name` VARCHAR(50) NOT NULL,
`first_name` VARCHAR(50) NOT NULL,
`address` VARCHAR(150) NOT NULL,
`city` VARCHAR(50) NOT NULL,

PRIMARY KEY (`customer_number`)
);