# Inventory Control System

## Internship Details

- **Intern ID:** CIS715
- **Full Name:** K.Sandhya
- **Duration:** 4 Weeks
- **Project Name:** Inventory Control System

## Project Overview

The Inventory Control System is a Java-based desktop application developed to simplify and manage inventory operations. It provides a graphical user interface for managing products, categories, suppliers, stock movements and inventory reports.

The system uses Oracle Database to store and manage inventory records efficiently. It helps maintain accurate stock information, track transactions and identify products that require restocking.

## Technologies Used

- **Programming Language:** Java 26
- **GUI:** Java Swing
- **Database:** Oracle Database 21c XE
- **Database Connectivity:** JDBC
- **IDE:** Visual Studio Code
- **JDBC Driver:** Oracle JDBC (ojdbc17)

## Project Features

### 1. Dashboard
- Displays total number of products.
- Shows total available stock.
- Displays low-stock product count.
- Calculates total inventory value.
- Shows recent stock transactions.

### 2. Product Management
- Add new products.
- View product details.
- Update product information.
- Delete products.
- Search and manage product records.

### 3. Category Management
- Add and manage product categories.
- Update category details.
- Delete categories.
- View category records.

### 4. Supplier Management
- Add supplier information.
- Update supplier details.
- Delete supplier records.
- Search suppliers.

### 5. Stock In / Out Management
- Record incoming stock.
- Record outgoing stock.
- Automatically update product quantities.
- Prevent issuing more stock than available.
- Maintain stock transaction records.

### 6. Transaction History
- View stock transaction records.
- Search transactions by product or remarks.
- Filter transactions by stock-in and stock-out types.

### 7. Low Stock Reports
- Identify products below their reorder level.
- Display available stock and shortage quantities.
- Calculate estimated restocking costs.

## Database Tables

The project uses the following Oracle database tables:

| Table | Purpose |
|---|---|
| PRODUCTS | Stores product details and stock quantities |
| CATEGORIES | Stores product categories |
| SUPPLIERS | Stores supplier information |
| STOCK_TRANSACTIONS | Maintains stock movement history |

Database sequences are used to generate unique IDs for records.

## Project Structure

```text
InventoryControlSystem/
│
├── database/
│   └── InventoryControlSystem_Database.sql
│
├── src/
│   ├── DBConnection.java
│   ├── InventoryControlSystem.java
│   ├── ProductManagement.java
│   ├── CategoryManagement.java
│   ├── SupplierManagement.java
│   ├── StockManagement.java
│   ├── TransactionHistory.java
│   └── LowStockReports.java
│
├── lib/
│   └── ojdbc17.jar
│
├── screenshots/
│   ├── 01-Dashboard.png
│   ├── 02-Products.png
│   ├── 03-Categories.png
│   ├── 04-Suppliers.png
│   ├── 05-Stock-Management.png
│   ├── 06-Transactions.png
│   └── 07-Low-Stock-Reports.png
│
├── .vscode/
│   └── settings.json
│
├── .gitignore
└── README.md
```

## Database Configuration

1. Install Oracle Database 21c XE.
2. Create an Oracle database user for the project.
3. Create the required tables and sequences.
4. Add the Oracle JDBC driver to the project's `lib` folder.
5. Configure the database connection using environment variables.

**Database Connection Details:**
- Host: localhost
- Port: 1521
- Service Name: XEPDB1
- Username: INVENTORY_USER

**Database Password Configuration:**

For security reasons, database passwords are not included in this repository.

Set your own Oracle database password in the VS Code terminal:

```powershell
$env:INVENTORY_DB_PASSWORD="your_database_password"
```

Replace `your_database_password` with the password configured for your Oracle database user.

Make sure the environment variable is set before running the application.

## How to Run the Project

### Prerequisites
- Java JDK 26
- Oracle Database 21c XE
- Visual Studio Code
- Oracle JDBC Driver

### Compilation

Open the project folder in VS Code and run:

```powershell
javac -cp "lib/ojdbc17.jar;src" src/*.java
```

### Execution

Run the following command:

```powershell
java -cp "lib/ojdbc17.jar;src" InventoryControlSystem
```

## Screenshots

Screenshots of the application are available in the `screenshots/` folder.