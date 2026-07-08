# Database-Driven Inventory & Accounts Portal (JDBC)

A robust, console-based Java application demonstrating Object-Oriented Design (OOD), relational database schemas, and manual transaction management (ACID compliance) using JDBC.

This project was built to showcase core software engineering foundations and JDBC database connectivity skills.

## Features
- **Role-Based Security:** Distinct panels and permissions for **ADMIN** and **CUSTOMER** accounts.
- **Transactional Safety (ACID):** Uses manual transaction commits and error rollbacks (`connection.rollback()`) to ensure purchases update inventory stock and write transaction logs consistently or not at all.
- **SQL Injection Prevention:** Utilizes `PreparedStatement` parameter binding for all dynamic SQL queries.
- **Auto-dependency Management:** Includes an automation script to pull the required MySQL database drivers directly from Maven Central.

---

## Project Structure
```
inventory_portal/
├── lib/                     # Contains downloaded JDBC driver jar
├── bin/                     # Compiled class files (auto-generated)
├── src/
│   └── com/
│       └── inventory/
│           ├── DatabaseConfig.java   # Database connection pool manager
│           ├── User.java             # User model
│           ├── Item.java             # Inventory Item model
│           ├── InventoryService.java # JDBC query business logic
│           └── MainApp.java          # Console UI runner
├── schema.sql                # MySQL tables creation script
├── run.ps1                   # One-click Windows PowerShell build script
└── README.md                 # Project documentation
```

---

## Getting Started

### 1. Database Setup
Ensure you have MySQL Server running locally (on port `3306`).
1. Connect to your local database instance (via Command Line, Workbench, phpMyAdmin, or any SQL Client).
2. Execute the commands in `schema.sql` to create and populate the database:
   ```sql
   SOURCE schema.sql;
   ```
   *This creates the database `inventory_db` and inserts default credentials:*
   - **Admin Login:** `admin` / `admin123`
   - **Customer Login:** `customer` / `customer123`

### 2. Configure Credentials (Optional)
If your local MySQL username or password is not `root` / `""` (blank), open `src/com/inventory/DatabaseConfig.java` and update:
```java
private static final String USER = "your_username";
private static final String PASSWORD = "your_password";
```

### 3. Run the Application
Open a PowerShell terminal in the project directory and execute:
```powershell
./run.ps1
```
The script will automatically:
1. Download `mysql-connector-j-8.3.0.jar` into the `lib/` directory if it is missing.
2. Compile all Java source files.
3. Launch the application console.

---

## Technical Concepts Demonstrated

### ACID Manual Transactions
In `InventoryService.java`, the purchase logic controls transaction boundaries manually:
```java
// Disable auto-commit to cluster operations
conn.setAutoCommit(false);

// Deduct Stock
updateInventoryStmt.executeUpdate();

// Log Transaction
insertTxStmt.executeUpdate();

// Commit if everything worked
conn.commit();
```
If either step fails (e.g. database disconnect, low stock validation, constraint violations), the operations trigger a catch block:
```java
catch (SQLException e) {
    // Revert database states completely
    conn.rollback();
}
```
