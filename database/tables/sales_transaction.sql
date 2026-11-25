USE console_sales_db;

CREATE TABLE sales_transaction (
    `transaction_id` INT NOT NULL AUTO_INCREMENT,
    `transaction_date` DATE NOT NULL,
    `customer_number` VARCHAR(10) NOT NULL,
    `sales_rep_id` VARCHAR(10) NOT NULL,
    `console_code` VARCHAR(10) NULL,
    `game_code` VARCHAR(10) NULL,
    `quantity_sold` INT NOT NULL,
    `actual_sale_price` DECIMAL(10,2) NOT NULL,
    `transaction_status` ENUM('Completed','Cancelled','Refunded') NOT NULL DEFAULT 'Completed',

    PRIMARY KEY (`transaction_id`),
    FOREIGN KEY (`customer_number`) REFERENCES customer(`customer_number`),
    FOREIGN KEY (`sales_rep_id`) REFERENCES sales_rep(`sales_rep_id`),
    FOREIGN KEY (`console_code`) REFERENCES console(`console_code`),
    FOREIGN KEY (`game_code`) REFERENCES game(`game_code`),

    CHECK (
        (console_code IS NOT NULL AND game_code IS NULL)
        OR
        (game_code IS NOT NULL AND console_code IS NULL)
    )
);