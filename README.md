# Console Sales Management System

## Setup
- Clone this repo in VS Code `gh repo clone keishako/console-sales-db-app`

## Folder structure (WIP)
- `database/` - SQL scripts (schema and sample data)

## Team habits
- Always pull before you start working (Sync changes in VS Code).
- Commit often.
- Push when your part works.

## Database tables
Each member writes the `CREATE TABLE` for their own table, tests it in Workbench, then send here.

**Naming rules**
- Lowercase with underscores, e.g., `console_code`, `quantity_in_stock`
- Use the field names from the approved proposal
- Shared columns must have the same name and type in every table:

Column | Used in | Type
| :--- | :---: | ---: |
`console_code` | console, game, sales_transaction | VARCHAR(10)
`game_code` | games, sales_transaction | VARCHAR(10)
`customer_number` | customer, sales_transaction | INT
`sales_rep_id` | sales_rep, sales_transaction | INT

Keywords:
- `PRIMARY KEY` - column that identifies each row. Each table needs one
- `AUTO_INCREMENT` - for INT keys, MySQL numbers the rows automatically
- `NOT NULL` - field can't be left empty
- `FOREIGN KEY ... REFERENCES ...` - links to another table, value must already exist there

## Sample data (Workbench)
Each member writes the `INSERT` statements for their own tables.
- At least 10 records per table
- **console**: real consoles and release years
- **game**: real game titles
- **customer / sales_rep**: fictional names and addresses only. NO REAL PEOPLE.
- **sales_transaction**: 30 rows
  - spread across several years, all 3 brands
  - transaction date must be after the console's release year
  - fill in either `console_cod` or `game_code` but NEVER BOTH
  - include some Cancelled and Refunded rows
  - some rows with qty 2 or more
  - sale price close to the unit price
 

