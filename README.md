# Personal Expense Tracker

A Java console application for managing personal income, expenses, categories, and monthly budgets. It also provides financial summaries and spending insights, with data persisted locally in CSV files.

## Features

### Transaction Management
- Create, view, update, and delete income and expense transactions.
- Track transaction amount, description, date, category, and status.
- Filter transactions by type, category, and date range.
- Sort transactions by amount, date, and description in ascending or descending order.

### Category Management
- Create, view, update, and delete income and expense categories.
- Associate transactions with categories.
- Validate category references and transaction/category type consistency.

### Budget Management
- Create and manage monthly budgets for expense categories.
- Track budget limits, spending, and remaining amounts.
- Identify budgets that have been exceeded.
- Calculate spending from completed expense transactions for the selected category and month.

### Financial Reports
- View total income, total expenses, and current balance.
- Review monthly income, expenses, and balance.
- Explore income and expenses by category.
- Review average transaction amounts and transaction counts by category.
- Identify highest and lowest transactions and top or lowest categories.
- Generate financial summaries for supported periods.

## Tech Stack

- **Language:** Java 27
- **Build tool:** Apache Maven
- **Testing:** JUnit 5
- **Persistence:** CSV files using Java file I/O
- **Core Java concepts:** Object-Oriented Programming, Collections, Generics, Exceptions, Lambda expressions, Stream API, and file handling

## Project Structure

```text
PersonalExpenseTracker/
├── data/
│   ├── categories.csv
│   ├── transactions.csv
│   └── budgets.csv              # Created when budget data is saved
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/expensetracker/
│   │           ├── app/
│   │           │   └── Main.java
│   │           ├── menu/
│   │           │   ├── MainMenu.java
│   │           │   ├── TransactionMenu.java
│   │           │   ├── CategoryMenu.java
│   │           │   ├── BudgetMenu.java
│   │           │   └── ReportMenu.java
│   │           ├── model/
│   │           ├── repository/
│   │           ├── service/
│   │           └── util/
│   │               └── CsvUtils.java
│   └── test/
│       └── java/
│           └── com/expensetracker/
│               ├── repository/
│               ├── service/
│               └── util/
├── pom.xml
└── README.md
```

## Architecture

The application uses a layered structure to separate responsibilities:

| Layer | Responsibility |
|---|---|
| **App** | Creates and wires repositories, services, and menus; starts the application. |
| **Menu** | Handles console interaction and user input. |
| **Model** | Represents domain objects such as transactions, categories, budgets, and financial summaries. |
| **Service** | Contains business rules, validation, calculations, filtering, and reporting logic. |
| **Repository** | Defines data access contracts and CRUD operations. |
| **Util** | Provides shared utilities, including CSV parsing and writing. |

The CSV repositories implement the repository interfaces and keep persistence concerns separate from business logic.

## Requirements

- JDK 27
- Apache Maven 3.9 or later (or a compatible Maven installation)

Check your installed versions:

```bash
java -version
mvn -version
```

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/chetraemm-del/personal-expense-tracker.git
cd personal-expense-tracker
```

### 2. Run the tests

```bash
mvn clean test
```

### 3. Build the project

```bash
mvn clean package
```

### 4. Run the application

Open the project in IntelliJ IDEA (or another Java IDE), locate:

```text
src/main/java/com/expensetracker/app/Main.java
```

Run the `Main` class.

The main menu provides access to:

1. Transaction Management
2. Category Management
3. Budget Management
4. Financial Reports
0. Exit

## Data Storage

The application stores data in the project's `data/` directory:

- `categories.csv` — category records.
- `transactions.csv` — income and expense transactions.
- `budgets.csv` — budget records; the file is created when budget data is first saved.

No external database is required. The CSV utility supports quoted fields, commas, escaped double quotes, and line breaks inside fields. It also supports reading the project's legacy unquoted CSV records.

**Data note:** CSV files contain the application's stored records. Back up the `data/` directory before making changes, and avoid committing private financial information to a public repository. Use anonymized sample data when sharing the project.

## Testing

The project uses JUnit 5 and Maven Surefire.

Run all tests with:

```bash
mvn clean test
```

The test suite covers service logic, validation, repository operations, CSV persistence, CSV parsing and escaping, legacy CSV compatibility, and invalid data handling.

## Project Status

The core console application, CSV persistence, financial reporting, and automated tests are implemented. The application has also been manually tested through its console menus.

## Author

**Chetra**  
IT Student · Full-Stack Developer

- GitHub: [@chetraemm-del](https://github.com/chetraemm-del)

---

Built as a Core Java project to practice object-oriented design, layered architecture, file handling, collections, streams, and automated testing.
