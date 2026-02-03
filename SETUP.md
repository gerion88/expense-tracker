# Expense Tracker - Setup and Build Guide

## Project Overview

This is a complete, production-ready Java 21 console application for personal expense tracking with JSON-based persistence.

## File Structure

```
expense-tracker/
│
├── pom.xml                          # Maven configuration
├── README.md                        # Main documentation
├── CONTRIBUTING.md                  # Contribution guidelines
├── LICENSE                          # MIT License
├── .gitignore                       # Git ignore rules
│
├── data/                            # Data storage directory
│   └── sample-transactions.json    # Sample data for reference
│
├── src/
│   ├── main/
│   │   ├── java/com/expensetracker/
│   │   │   │
│   │   │   ├── cli/                # Console Interface Layer
│   │   │   │   ├── ConsoleApp.java       # Main application entry point
│   │   │   │   ├── Menu.java             # UI menus and display
│   │   │   │   └── InputReader.java      # User input handling
│   │   │   │
│   │   │   ├── model/              # Domain Model Layer
│   │   │   │   ├── Transaction.java      # Transaction entity
│   │   │   │   ├── Category.java         # Category enum
│   │   │   │   ├── TransactionType.java  # Type enum (Income/Expense)
│   │   │   │   └── AppSettings.java      # Application settings
│   │   │   │
│   │   │   ├── service/            # Business Logic Layer
│   │   │   │   └── ExpenseService.java   # Core business logic
│   │   │   │
│   │   │   ├── repository/         # Data Access Layer
│   │   │   │   ├── TransactionRepository.java        # Repository interface
│   │   │   │   └── JsonFileTransactionRepository.java # JSON implementation
│   │   │   │
│   │   │   ├── util/               # Utility Classes
│   │   │   │   └── TransactionFilter.java # Filtering utilities
│   │   │   │
│   │   │   └── exception/          # Custom Exceptions
│   │   │       ├── ValidationException.java  # Input validation errors
│   │   │       └── StorageException.java     # Storage errors
│   │   │
│   │   └── resources/              # Resources directory
│   │
│   └── test/
│       └── java/com/expensetracker/
│           ├── model/              # Model tests
│           │   └── TransactionTest.java
│           ├── service/            # Service tests
│           │   ├── ExpenseServiceTest.java
│           │   └── MockTransactionRepository.java
│           ├── repository/         # Repository tests
│           │   └── JsonFileTransactionRepositoryTest.java
│           └── util/               # Utility tests
│               └── TransactionFilterTest.java
```

## Prerequisites

Before you begin, ensure you have the following installed:

1. **Java Development Kit (JDK) 21 or higher**
   - Download from: https://openjdk.org/
   - Verify installation: `java --version`

2. **Apache Maven 3.8+**
   - Download from: https://maven.apache.org/
   - Verify installation: `mvn --version`

3. **Git** (optional, for cloning)
   - Download from: https://git-scm.com/

## Installation Steps

### Option 1: Clone from GitHub

```bash
# Clone the repository
git clone https://github.com/yourusername/expense-tracker.git

# Navigate to project directory
cd expense-tracker

# Build the project
mvn clean install
```

### Option 2: Manual Setup

1. Create project directory and extract files
2. Navigate to project root
3. Run Maven build:
   ```bash
   mvn clean install
   ```

## Building the Project

### Full Build (with tests)
```bash
mvn clean install
```

### Quick Build (skip tests)
```bash
mvn clean install -DskipTests
```

### Compile Only
```bash
mvn clean compile
```

### Run Tests Only
```bash
mvn test
```

### Create Executable JAR
```bash
mvn clean package
```
This creates `target/expense-tracker.jar` with all dependencies included.

## Running the Application

### Method 1: Using Maven
```bash
mvn exec:java -Dexec.mainClass="com.expensetracker.cli.ConsoleApp"
```

### Method 2: Using the JAR file
```bash
# After building with 'mvn clean package'
java -jar target/expense-tracker.jar
```

### Method 3: From IDE
- Import as Maven project
- Run `ConsoleApp.java` main method

## Configuration

### Data Storage
- Location: `./data/` directory (created automatically)
- Files:
  - `transactions.json` - Transaction data
  - `settings.json` - User preferences

### Default Settings
- Currency: USD (customizable in app)
- Date format: yyyy-MM-dd

## Using Sample Data

To use the provided sample data:

1. Run the application once to create the `data/` directory
2. Copy `data/sample-transactions.json` to `data/transactions.json`:
   ```bash
   cp data/sample-transactions.json data/transactions.json
   ```
3. Restart the application

## IDE Setup

### IntelliJ IDEA
1. File → Open → Select `pom.xml`
2. Import as Maven project
3. Wait for dependencies to download
4. Run `ConsoleApp.java`

### Eclipse
1. File → Import → Existing Maven Projects
2. Select project directory
3. Wait for Maven sync
4. Run as Java Application

### VS Code
1. Install Java Extension Pack
2. Open project folder
3. Maven will auto-detect pom.xml
4. Use Run/Debug menu

## Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=ExpenseServiceTest
```

### Run with Coverage (requires plugin)
```bash
mvn clean test jacoco:report
```

### Test Organization
- **Unit Tests**: Test individual components in isolation
- **Integration Tests**: Test component interactions
- **Mock Objects**: Simulate dependencies

## Troubleshooting

### Common Issues

**Issue**: `JAVA_HOME not set`
```bash
# Solution (Linux/Mac)
export JAVA_HOME=/path/to/jdk-21
export PATH=$JAVA_HOME/bin:$PATH

# Solution (Windows)
set JAVA_HOME=C:\Path\To\JDK-21
set PATH=%JAVA_HOME%\bin;%PATH%
```

**Issue**: Maven not found
```bash
# Download and extract Maven
# Add to PATH similar to JAVA_HOME
```

**Issue**: Build fails with "package does not exist"
```bash
# Clean and rebuild
mvn clean install -U
```

**Issue**: Data directory permission denied
```bash
# Ensure write permissions
chmod 755 data/
```

## Project Dependencies

The project uses minimal external dependencies:

- **Jackson** (2.16.1): JSON processing
  - `jackson-databind`: Core Jackson functionality
  - `jackson-datatype-jsr310`: Java 8 date/time support

- **JUnit 5** (5.10.1): Testing framework
  - `junit-jupiter`: Complete JUnit 5 support

## Performance Notes

- **Memory**: Runs with default JVM settings (~256MB)
- **Startup**: < 1 second
- **Data Load**: Fast for thousands of transactions
- **File I/O**: Async-friendly (can be optimized)

## Deployment

### Standalone JAR
```bash
# Build
mvn clean package

# Distribute
# - Copy target/expense-tracker.jar
# - Requires Java 21+ on target machine
# - Data directory created automatically
```

### System Service (Linux)
Create systemd service for scheduled reports or API mode (future feature).

## Next Steps

1. Run the application: `mvn exec:java`
2. Add your first transaction
3. Explore the features
4. Read the full README.md
5. Consider contributing!

## Getting Help

- Check README.md for usage examples
- Review test files for code examples
- Open an issue on GitHub
- Read CONTRIBUTING.md for development guidelines

## License

This project is licensed under the MIT License - see LICENSE file.

---

**Happy Tracking! 💰**
