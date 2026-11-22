CREATE DATABASE IF NOT EXISTS console_sales_db;
USE console_sales_db;

CREATE TABLE sales_rep (
    `sales_rep_id` INT NOT NULL AUTO_INCREMENT,
    `last_name` VARCHAR(50) NOT NULL,
    `first_name` VARCHAR(50) NOT NULL,
    `assigned_brand` ENUM('PlayStation', 'Xbox', 'Nintendo') NOT NULL,
    `date_hired` DATE NOT NULL,
    `activity_status` ENUM('Active', 'Inactive') NOT NULL DEFAULT 'Active',

    PRIMARY KEY (`sales_rep_id`)
);

INSERT INTO sales_rep
(last_name, first_name, assigned_brand, date_hired, activity_status)
VALUES
('Dela Paz', 'Marco', 'PlayStation', '2003-06-16', 'Inactive'),
('Villareal', 'Andrea', 'PlayStation', '2010-02-01', 'Active'),
('Sandoval', 'Paolo', 'PlayStation', '2016-09-12', 'Active'),
('Ocampo', 'Rafael', 'PlayStation', '2022-01-17', 'Active'),
('Buenaventura', 'Liza', 'Xbox', '2005-03-07', 'Inactive'),
('Manalastas', 'Jerome', 'Xbox', '2012-08-20', 'Active'),
('Quiambao', 'Trisha', 'Xbox', '2019-11-04', 'Active'),
('Arellano', 'Clarisse', 'Xbox', '2021-07-05', 'Active'),
('Galvez', 'Ramon', 'Nintendo', '2004-01-19', 'Inactive'),
('Tolentino', 'Bea', 'Nintendo', '2011-05-23', 'Active'),
('Lacson', 'Nico', 'Nintendo', '2017-04-10', 'Active'),
('Pascual', 'Mika', 'Nintendo', '2020-03-02', 'Active');