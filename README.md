# Console Sales Management System

## Setup
- Clone this repo in VS Code `gh repo clone keishako/console-sales-db-app`
- In SQL Workbench, run `database/schema.sql`, then `database/sample_data.sql`
- Copy `db.properties.example`, rename the copy to `db.properties`, and put your own MySQL password
- (WIP)
> `db.properties` is in `.gitignore`. Never push it.

## Folder structure (WIP)
```
.vscode/settings.json - tells VS Code: code is in src/, libraries in lib/
database/
  tables/             - each members CREATE TABLE
  schema.sql          - all 5 tables combined
  sample_data.sql     - all sample data combined
lib/
  mysql-connector-j-26.10.0.jar   - MySQL driver (this lets Java talk to MySQL)
src/
  db/DBConnection/java    - opens the database application
  model/                  - one class per table
  dao/                    - all SQL lives here
  ui/                     - Swing windows only
  Main.java               - starts the app (where u run)
db.properties.example     - copy then rename db.properties (put your password, DONT PUSH)
```

## Team habits
- Always pull before you start working (Sync changes in VS Code).
- Commit often.
- Push when your part works.
- After pulling, rerun `schema.sql` + `sample_data.sql` if the database files changed.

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
`customer_number` | customer, sales_transaction | VARCHAR(10)
`sales_rep_id` | sales_rep, sales_transaction | VARCHAR(10)

**Codes used in the sample data**
Table | Codes
| :--- | :---: |
`console` | Xbox `XB01`-`XB06`, PlayStation `PS01`-`PS07`, Nintendo `NT01`-`NT09` (22 total)
`customer` | `CN01`-`CN15`
`sales_rep` | `SR01`-`SR12`
`game` | `G01`-`G18`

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
 
## Java

**Three tiers**
Tier | Folder | What it does
| :--- | :---: | ---: |
Presentation | `ui/` | Swing windows (what users see and clicks)
Application logic | `dao/` | Runs SQL, check input
Data | MySQL | Stores the table

Screen never contain SQL. They call the DAO and that talks to the database.

