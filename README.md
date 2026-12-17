# QPAY

One solution to all banking problems.

## Project Overview

QPAY is a desktop Banking Management System developed
using Java, JavaFX, FXML and MySQL.

It provides separate administrator and customer access,
allowing users to manage bank accounts and perform
simulated banking transactions.

## Technologies

- Java 21
- JavaFX and FXML
- CSS
- MySQL
- JDBC
- Maven
- IntelliJ IDEA

## Features

### Administrator

- Create and update customer profiles
- Open savings and current accounts
- View customer accounts
- Freeze, activate and close accounts
- View transaction statements

### Customer

- View account information and balance
- Deposit and withdraw funds
- Transfer funds between accounts
- View mini and full statements
- Change password

## Setup Instructions

1. Install JDK 21, MySQL and IntelliJ IDEA.
2. Open the project in IntelliJ as a Maven project.
3. Execute qpay.sql in MySQL Workbench.
4. Create a file named db.properties in the project root.
5. Add password=YOUR_MYSQL_PASSWORD to that file.
6. Ensure MySQL is running on localhost, port 3306,
   using the root database user.
7. Run AuthenticationServer.java once to create
   the administrator account and set its password.
8. Run Launcher.java to start the application.

## Account Rules

Savings accounts require a minimum balance of PKR 500.

Current accounts support an overdraft limit of PKR 10,000
with a PKR 100 overdraft fee when applicable.

Frozen and closed accounts cannot perform transactions.

## Database

The system uses four relational database tables:

- customers
- users
- accounts
- transactions

Prepared statements are used for database operations.
Fund transfers use JDBC commit and rollback to maintain
transaction consistency.

## Object-Oriented Programming

The project demonstrates encapsulation, abstraction,
inheritance and polymorphism through BankAccount,
SavingsAccount and CurrentAccount.

Model classes, database access classes and JavaFX
controllers are separated by responsibility.

## Purpose

This project was developed for the Intro to Java
Programming course at Forman Christian College.

QPAY is an educational banking simulation and does
not process real financial transactions.