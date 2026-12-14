# 💰 Java Expense Tracker

A desktop-based Expense Tracker application developed using **Java Swing and MySQL**. This application helps users manage their daily expenses through a simple graphical user interface.

## 🚀 Features

- **Add Expenses:** Record new expenses with relevant details.
- **View Expenses:** Display previously recorded expenses.
- **Update Expenses:** Modify existing expense records.
- **Delete Expenses:** Remove unwanted expense records.
- **MySQL Database:** Store expense records permanently.
- **User-Friendly Interface:** Simple desktop interface built using Java Swing.

## 🛠️ Technologies Used

- **Programming Language:** Java
- **GUI:** Java Swing
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **IDE:** Visual Studio Code

## 📁 Project Structure

```text
Expense_Tracker_Java/
│
├── lib/
│   └── mysql-connector-j-8.0.32.jar
│
├── src/
│   ├── database/
│   │   └── DBConnection.java
│   │
│   ├── model/
│   │   ├── Expense.java
│   │   └── Transaction.java
│   │
│   ├── ui/
│   │   └── ExpenseTrackerUI.java
│   │
│   └── Main.java
│
└── README.md
```

## ⚙️ Installation and Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/AyushDevadiga/Expense_Tracker_Java.git
   ```

2. Open the project in Visual Studio Code.

3. Install and start MySQL Server.

4. Create the database and required table using the SQL structure used by the application.

5. Update the database username, password, and database name in `DBConnection.java`.

6. Ensure the MySQL JDBC Connector JAR is included in the project classpath.

7. Run `Main.java` to start the application.

## 🗄️ Database

MySQL is used to store expense records. JDBC establishes the connection between the Java application and the MySQL database.

## 👨‍💻 Developer

**Ayush Devadiga**

GitHub: [AyushDevadiga](https://github.com/AyushDevadiga)

---

⭐ If you find this project useful, consider giving it a star!
