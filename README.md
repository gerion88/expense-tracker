# 💰 Expense Tracker

A professional, feature-rich console application for personal expense tracking and financial management, built with Java 21.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![Maven](https://img.shields.io/badge/Maven-3.8+-blue.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

## ✨ Features

### Core Functionality
- **Transaction Management**: Add, edit, and delete income and expense transactions
- **Smart Categorization**: Organize transactions with predefined categories (Food, Rent, Transport, Health, etc.)
- **Date Tracking**: Record transactions with flexible date support
- **Multi-Currency**: Support for different currencies with customizable defaults

### Advanced Features
- **Powerful Filtering**: Search transactions by date range, category, type, amount, and text
- **Financial Reports**:
  - Balance summaries with income/expense breakdown
  - Category-based expense analysis
  - Monthly summaries for entire years
- **Data Export**: Export transactions to CSV format for external analysis
- **Persistent Storage**: JSON-based local storage (no database required)
- **Data Integrity**: Robust validation and error handling

## 🎬 Demo

```
╔════════════════════════════════════════════════════════════╗
║                                                            ║
║              Welcome to EXPENSE TRACKER                    ║
║         Your Personal Finance Management Tool              ║
║                                                            ║
╚════════════════════════════════════════════════════════════╝

╔════════════════════════════════════════╗
║       EXPENSE TRACKER - Main Menu      ║
╚════════════════════════════════════════╝
  1. Add Transaction
  2. List Transactions
  3. Search / Filter
  4. Summary / Reports
  5. Edit Transaction
  6. Delete Transaction
  7. Export to CSV
  8. Settings
  9. Exit

Enter your choice (1-9): 1

=== Add New Transaction ===

Select transaction type:
  1. Income
  2. Expense
Enter choice (1-2): 2

Enter amount: 45.50

Select category:
  1. Food
  2. Rent
  3. Transport
  4. Gym
  5. Health
  6. Subscriptions
  7. Entertainment
  8. Shopping
  9. Other
Enter choice (1-9): 1

Enter currency [USD]: 
Enter note (optional): Lunch at restaurant
Enter date (yyyy-MM-dd) [today]: 

✓ Transaction added successfully!
  ID: a3f4b8c2
  Expense of USD 45.50
```

## 🚀 Getting Started

### Prerequisites

- **Java 21** or higher
- **Maven 3.8+**
- Terminal/Console

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/expense-tracker.git
   cd expense-tracker
   ```

2. **Build the project**
   ```bash
   mvn clean package
   ```

3. **Run the application**
   ```bash
   java -jar target/expense-tracker.jar
   ```

   Or run directly with Maven:
   ```bash
   mvn exec:java -Dexec.mainClass="com.expensetracker.cli.ConsoleApp"
   ```

### Quick Start

1. Launch the application
2. Choose **"1. Add Transaction"** from the main menu
3. Follow the prompts to add your first transaction
4. View your transactions with **"2. List Transactions"**
5. Explore reports with **"4. Summary / Reports"**

## 📁 Project Structure

```
expense-tracker/
├── src/
│   ├── main/
│   │   ├── java/com/expensetracker/
│   │   │   ├── cli/              # Console interface
│   │   │   │   ├── ConsoleApp.java      # Main application
│   │   │   │   ├── Menu.java            # UI display
│   │   │   │   └── InputReader.java     # Input validation
│   │   │   ├── model/            # Domain models
│   │   │   │   ├── Transaction.java
│   │   │   │   ├── Category.java
│   │   │   │   ├── TransactionType.java
│   │   │   │   └── AppSettings.java
│   │   │   ├── repository/       # Data persistence
│   │   │   │   ├── TransactionRepository.java
│   │   │   │   └── JsonFileTransactionRepository.java
│   │   │   ├── service/          # Business logic
│   │   │   │   └── ExpenseService.java
│   │   │   ├── util/             # Utilities
│   │   │   │   └── TransactionFilter.java
│   │   │   └── exception/        # Custom exceptions
│   │   │       ├── ValidationException.java
│   │   │       └── StorageException.java
│   │   └── resources/
│   └── test/
│       └── java/com/expensetracker/
│           ├── model/            # Model tests
│           ├── service/          # Service tests
│           ├── repository/       # Repository tests
│           └── util/             # Utility tests
├── data/                         # Persistent data storage
│   ├── transactions.json         # Transaction data
│   └── settings.json             # User settings
├── pom.xml                       # Maven configuration
└── README.md                     # This file
```

## 🏗️ Architecture

The application follows a **layered architecture** pattern:

### Layers

1. **CLI Layer** (`cli/`)
   - User interface and input handling
   - Menu display and navigation
   - Input validation and formatting

2. **Service Layer** (`service/`)
   - Business logic and validation
   - Transaction operations (CRUD)
   - Report generation and calculations

3. **Repository Layer** (`repository/`)
   - Data persistence abstraction
   - JSON file storage implementation
   - Settings management

4. **Model Layer** (`model/`)
   - Domain entities (Transaction, Category, etc.)
   - Data transfer objects

### Design Patterns

- **Repository Pattern**: Abstracts data persistence
- **Service Layer Pattern**: Encapsulates business logic
- **Builder Pattern**: Used in TransactionFilter for flexible filtering
- **Strategy Pattern**: Transaction filtering with predicate composition

## 🧪 Testing

The project includes comprehensive unit and integration tests.

### Run all tests
```bash
mvn test
```

### Run specific test class
```bash
mvn test -Dtest=ExpenseServiceTest
```

### Test Coverage
- Model tests: Transaction entity validation
- Service tests: Business logic and calculations
- Repository tests: Data persistence and retrieval
- Utility tests: Filtering and search functionality

## 📊 Usage Examples

### Adding Transactions
```
Income:  Salary, Freelance, Investment
Expense: Food, Rent, Transport, Gym, Health, Subscriptions, Entertainment, Shopping
```

### Filtering Transactions
Combine multiple filters:
- Date range: `2024-01-01` to `2024-12-31`
- Type: Income or Expense
- Category: Food, Rent, etc.
- Amount range: Min and Max
- Text search in notes

### Reports
1. **Balance Summary**: View total income, expenses, and net balance
2. **Category Breakdown**: See spending distribution by category
3. **Monthly Summary**: Year-long overview by month

### Export
Export filtered transactions to CSV for use in Excel or Google Sheets.

## ⚙️ Configuration

### Default Settings
- **Currency**: USD (customizable via Settings menu)
- **Data Location**: `./data/` directory

### Data Files
- `data/transactions.json`: All transaction records
- `data/settings.json`: User preferences

## 🔒 Data Persistence

- **Format**: JSON (human-readable and easily portable)
- **Auto-save**: Changes saved immediately after each operation
- **Data Location**: Local `data/` directory
- **Backup**: Simply copy the `data/` folder to backup your data

## 🛡️ Error Handling

The application includes robust error handling:
- **Input Validation**: Prevents invalid data entry
- **File Corruption**: Gracefully handles corrupted data files
- **Missing Files**: Automatically creates data directory and files
- **Transaction Not Found**: Clear error messages for missing records

## 🚧 Future Improvements

### Planned Features
- [ ] Budget tracking and alerts
- [ ] Recurring transactions
- [ ] Data visualization (charts/graphs)
- [ ] Multi-user support with authentication
- [ ] Cloud sync capabilities
- [ ] Mobile app companion
- [ ] Import from bank statements (CSV/OFX)
- [ ] Custom category creation
- [ ] Tags for additional organization
- [ ] Advanced analytics and trends

### Technical Enhancements
- [ ] Database support (H2, SQLite, PostgreSQL)
- [ ] REST API for external integrations
- [ ] Web interface using Spring Boot
- [ ] Docker containerization
- [ ] Performance optimizations for large datasets
- [ ] Scheduled reports via email

## 🤝 Contributing

Contributions are welcome! Here's how you can help:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Coding Standards
- Follow Java naming conventions
- Write unit tests for new features
- Keep methods small and focused
- Document public APIs with Javadoc
- Use meaningful variable and method names

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👤 Author

**Your Name**
- GitHub: [@yourusername](https://github.com/yourusername)
- LinkedIn: [Your Name](https://linkedin.com/in/yourprofile)

## 🙏 Acknowledgments

- Built with Java 21 features
- Uses Jackson for JSON processing
- Tested with JUnit 5
- Inspired by personal finance management needs

## 📧 Support

If you encounter any issues or have questions:
- Open an issue on GitHub
- Check existing issues for solutions
- Review the documentation

---

**⭐ If you find this project useful, please consider giving it a star!**

Made with ❤️ for personal finance management
