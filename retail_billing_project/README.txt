RETAIL BILLING SYSTEM - JAVA + MYSQL

PROJECT STRUCTURE
-----------------
retail_billing_project/
  src/             Java source files
  lib/             Put MySQL Connector/J JAR here
  out/             Compiled .class files (created during compilation)
  database.sql     MySQL database and table setup

IMPORTANT: MYSQL CONNECTOR/J
----------------------------
The JDBC driver JAR is not bundled in this ZIP.

Download MySQL Connector/J from the official MySQL website:
https://dev.mysql.com/downloads/connector/j/

Extract the downloaded ZIP and copy the mysql-connector-j-<version>.jar
file into this project's lib folder.

DATABASE SETUP
--------------
1. Open MySQL Workbench or your MySQL command line.
2. Run the complete database.sql script.
3. This creates the retail_billing database and five tables.

SET MYSQL PASSWORD
------------------
Open src/DBConnection.java and replace:

    private static final String PASSWORD = "CHANGE_ME";

with your local MySQL root password.
Do not share your password or upload it to GitHub.

COMPILE
-------
Open PowerShell in the retail_billing_project folder (the folder containing
src and lib), then run:

    javac -cp "lib/*" -d out src/*.java

RUN
---
    java -cp "out;lib/*" Main

If PowerShell says "Invalid filename: src/*.java", you are not in the
project root. Run:

    pwd
    dir

You should see the src and lib folders in the current directory.

IMPORTANT CHECKOUT BEHAVIOUR
----------------------------
The project saves customer, stock changes, bill, bill items and payment
inside one database transaction. If any database operation fails, the
transaction is rolled back. In-memory stock is changed only after commit.

BILL ID
-------
Main.java starts bill IDs at 1001. If you already have bills with these IDs,
change nextBillId in Main.java to an unused ID before running.
