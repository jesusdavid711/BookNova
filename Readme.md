📚 LibroNova - Library Management System
Project Overview
LibroNova is a robust desktop application designed to manage core library operations, including book cataloging, user authentication, partner registration, and loan transactions. The system is built using Java SE and strictly adheres to the Layered Architecture (Controller, Service, DAO, Model), implementing persistence via JDBC and ensuring data integrity through database transactions.
Key Implemented Features:
    • User Authentication & Roles: Implements login validation against the database, handling ADMIN and ASISTENTE roles.
    • Decorator Pattern: The user registration (userService.create()) automatically assigns the default role ASISTENTE and the status ACTIVO.
    • Loan Management: Includes stock control (decrement/increment), validation of maximum active loans, and penalty calculation for overdue books.
    • Architecture: Strict separation of business logic (service/) and data access (dao/).

Prerequisites
To build and run the LibroNova application, you must have the following software installed:
    • Java SE Development Kit (JDK) 17 or higher.
    • Maven (Dependency Management).
    • Database Server: MySQL or PostgreSQL.
    • JDBC Driver: The corresponding connector for your chosen database (managed via Maven).
    • IDE: NetBeans or IntelliJ IDEA.
    • Git for version control.

Installation and Execution Steps
1. Database Setup
    1. Create Database: Execute the following SQL command:
       SQL
       CREATE DATABASE booknova_db;
       USE booknova_db;
    2. Verify/Add User Table Columns: Ensure your User table contains the status column, which is essential for the login validation logic. If it is missing, run this command:
       SQL
       -- Crucial fix for 'Unknown column' error
       ALTER TABLE User ADD COLUMN status VARCHAR(10) NOT NULL DEFAULT 'ACTIVO';
    3. Insert Test Users: Insert the necessary users to test both role-based access controls:
       SQL
       -- ADMIN User (Must be inserted explicitly)
       INSERT INTO User (username, password, role, status, created_at)
       VALUES ('adminuser', 'securepass', 'ADMIN', 'ACTIVO', NOW());
       
       -- ASISTENTE User (Can also be created via the 'create' service method)
       INSERT INTO User (username, password, role, status, created_at)
       VALUES ('asistente1', '123456', 'ASISTENTE', 'ACTIVO', NOW());
2. Configure Connection
    1. Locate the config.properties file in the src/main/resources folder.
    2. Update the connection parameters to match your local database credentials:
       Properties
       # Example Configuration
       db.url=jdbc:mysql://localhost:3306/booknova_db
       db.user=[YOUR_DB_USERNAME]
       db.password=[YOUR_DB_PASSWORD]
       
       # Business Rules (used in Service Layer)
       loan.max_active=3
       loan.penalty_per_day=1.00
3. Build and Run the Project
    1. Clone the Repository:
       Bash
       git clone [Your_GitHub_Repository_Link_Here]
       cd LibroNova
    2. Build with Maven: Use your IDE or the command line to build the project and download all dependencies:
       Bash
       mvn clean install
    3. Run Application: Execute the main class (BookNova.java or equivalent) to start the desktop application interface.
Testing Roles
Use the following credentials to test authentication and authorization logic:
    • ADMIN Role: username: adminuser, password: securepass
    • ASISTENTE Role: username: asistente1, password: 123456
Estructure
com.codeup.booknova
├── dao/                  # Data Access Objects (CRUD operations and JDBC)
│   ├── BookDAOImpl.java
│   ├── IBookDAO.java
│   ├── LoanDAOImpl.java
│   ├── ILoanDAO.java
│   ├── UserDAOImpl.java
│   ├── IUserDAO.java
│   ├── IPartnerDAO.java
│   ├── PartnerDAOLmpl.java
│   ├── DatabaseConfig.java
│   └── ... (Other DAO files)
├── domain/               # Data Models (POJOs)
│   ├── Book.java
│   ├── Loan.java         # Includes added fields for joins (e.g., Partner ID Number)
│   ├── Partner.java
│   └── User.java
├── exception/            # Custom Exceptions for Business Logic
│   ├── AuthenticationException.java
│   ├── InactiveUserException.java
│   └── ...
├── service/              # Business Logic Layer (Validations, Stock Management, Decorators)
│   ├── BookServiceImpl.java
│   ├── LoanServiceImpl.java
│   ├── UserServiceImpl.java
│   └── ... (Other Service files)
├── ui/                   # User Interface / Controllers (Entry point and UI handling)
│   ├── BookController.java
│   ├── LoanController.java
│   ├── LoginController.java
│   ├── MainMenuController.java
│   ├── PartnerController.java
│   └── ...
└── util/                 # Utility Classes
    └── LoggerManager.java
