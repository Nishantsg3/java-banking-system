# 📌 Java Banking System (Core Java + JDBC + MySQL)

A console-based Banking Management System built using Core Java, OOP, JDBC, and MySQL.  
This project simulates real banking operations such as account creation, deposits, withdrawals, money transfer, passbook logs, PIN security, and account updates.

---

## 🚀 Features

### 🔐 1. Secure PIN System

- 6-digit PIN for every account
- SHA-256 hashing using `MessageDigest`
- PIN change functionality
- PIN verification required for money transfer

### 📝 2. Account Management

- Create new account
- Select account type:
  - Zero Balance
  - Savings
  - Current
  - Premium Savings
- Auto-assign opening balance
- Update contact number
- Update address
- Close account

### 💰 3. Banking Operations

- Deposit money
- Withdraw money
- Check balance
- **Money Transfer (atomic transaction)**
  - Uses `setAutoCommit(false)`
  - Ensures sender balance reduces + receiver balance increases together

### 📄 4. Mini-Statement (Passbook)

- Shows last 10 transactions
- Clean formatted output:
```
TYPE            AMOUNT       DATE & TIME
---------------------------------------------------------
DEPOSIT         ₹5000        2025-12-10 11:45:23
WITHDRAW        ₹2000        2025-12-11 09:32:10
TRANSFER-IN     ₹3000        2025-12-12 14:05:56
```

- Stored in `transactions` table

### 🗄 5. MySQL Database Integration

**Tables included:**

#### `accounts`
| Column    | Type        |
|-----------|-------------|
| acc_no    | BIGINT (PK) |
| name      | VARCHAR     |
| contact   | BIGINT      |
| address   | VARCHAR     |
| balance   | DOUBLE      |

#### `transactions`
| Column    | Type           |
|-----------|----------------|
| id        | INT (PK)       |
| acc_no    | BIGINT (FK)    |
| type      | ENUM           |
| amount    | DOUBLE         |
| date_time | TIMESTAMP      |

SQL file included: `/sql/schema.sql`

---

## 📦 Tech Stack

- Java (Core Java + OOP)
- JDBC
- MySQL
- VS Code
- Ubuntu

---

## 📂 Project Structure
```
Bank-App/
│
├── src/
│   ├── Main.java
│   ├── Bank.java
│   ├── BankAccount.java
│   ├── DBConnection.java
│   └── PINUtil.java
│
├── lib/
│   └── mysql-connector-j-9.5.0.jar
│
├── sql/
│   └── schema.sql
│
├── images/
│   ├── Menu.png
│   ├── minist.png
│   └── fst.png
│
├── README.md
├── .gitignore
└── .project / .classpath
```

---

## 🗄 ER Diagram
```
           ┌───────────────────────┐
           │       accounts        │
           ├───────────────────────┤
           │ acc_no (PK)           │
           │ name                  │
           │ contact               │
           │ address               │
           │ balance               │
           └───────────┬───────────┘
                       │ 1 ────∞
                       │
           ┌───────────▼───────────┐
           │     transactions       │
           ├────────────────────────┤
           │ id (PK)                │
           │ acc_no (FK)            │
           │ type                   │
           │ amount                 │
           │ date_time              │
           └────────────────────────┘
```

---

## ⚙️ How to Run

### 1️⃣ Import MySQL Connector JAR into classpath

Place the jar inside `/lib` and add to VS Code Java project references.

### 2️⃣ Create database
```sql
CREATE DATABASE BankDB;
USE BankDB;
```

### 3️⃣ Run schema

Execute the contents of `/sql/schema.sql`.

### 4️⃣ Compile & Run
```bash
javac src/*.java
java -cp "src:lib/mysql-connector-j-9.5.0.jar" Main
```

**(On Windows replace `:` with `;`)**

---

## 🖼️ Screenshots

### 💰 Main Menu
![Main Menu](./images/Menu.png)

### 🧾 Mini Statement
![Mini Statement](./images/minist.png)

### 📘 Full Statement / Passbook
![Passbook](./images/fst.png)

---

## ⭐ What You Will Learn

- Core Java OOP
- JDBC (PreparedStatement, ResultSet)
- Transaction management
- Regex validation
- SQL foreign keys & schema design
- Hashing & security practices

---

## 🤝 Contributing

Feel free to fork, modify, or improve the project.

---

## 📜 License

This project is released under the MIT License.

---

## 👨‍💻 Author

**Nishant Gawande**