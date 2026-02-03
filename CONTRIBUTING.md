# Contributing to Expense Tracker

Thank you for considering contributing to Expense Tracker! This document provides guidelines for contributing to the project.

## Code of Conduct

- Be respectful and inclusive
- Welcome newcomers and help them learn
- Focus on constructive feedback
- Respect differing viewpoints and experiences

## How to Contribute

### Reporting Bugs

If you find a bug, please create an issue with:
- A clear, descriptive title
- Steps to reproduce the issue
- Expected behavior
- Actual behavior
- Your environment (OS, Java version)
- Screenshots if applicable

### Suggesting Enhancements

Enhancement suggestions are tracked as GitHub issues. When creating an enhancement suggestion:
- Use a clear, descriptive title
- Provide a detailed description of the proposed feature
- Explain why this enhancement would be useful
- Provide examples if possible

### Pull Requests

1. **Fork the repository** and create your branch from `main`
   ```bash
   git checkout -b feature/my-new-feature
   ```

2. **Make your changes**
   - Follow the coding standards (see below)
   - Write or update tests as needed
   - Update documentation if required

3. **Test your changes**
   ```bash
   mvn test
   ```

4. **Commit your changes**
   - Use clear, descriptive commit messages
   - Reference issues in your commits (`Fixes #123`)

5. **Push to your fork**
   ```bash
   git push origin feature/my-new-feature
   ```

6. **Open a Pull Request**
   - Provide a clear description of the changes
   - Link to related issues
   - Include screenshots for UI changes

## Coding Standards

### Java Style Guide

- **Naming Conventions**:
  - Classes: `PascalCase`
  - Methods/Variables: `camelCase`
  - Constants: `UPPER_SNAKE_CASE`
  - Packages: `lowercase`

- **Formatting**:
  - Indentation: 4 spaces (no tabs)
  - Line length: 120 characters maximum
  - Braces: K&R style

- **Best Practices**:
  - Keep methods small and focused (< 30 lines)
  - Use meaningful variable names
  - Write self-documenting code
  - Comment complex logic
  - Use Javadoc for public APIs

### Testing

- Write unit tests for new features
- Maintain or improve code coverage
- Tests should be independent and repeatable
- Use descriptive test method names
- Follow AAA pattern (Arrange, Act, Assert)

### Documentation

- Update README.md for new features
- Add Javadoc comments for public methods
- Include code examples where helpful
- Keep documentation in sync with code

## Project Structure Guidelines

When adding new features:

- **Models**: Domain entities go in `model/`
- **Services**: Business logic goes in `service/`
- **Repositories**: Data access goes in `repository/`
- **CLI**: UI code goes in `cli/`
- **Utilities**: Helper classes go in `util/`
- **Exceptions**: Custom exceptions go in `exception/`

## Development Setup

1. **Prerequisites**:
   - Java 21+
   - Maven 3.8+
   - Git

2. **Clone and build**:
   ```bash
   git clone https://github.com/yourusername/expense-tracker.git
   cd expense-tracker
   mvn clean install
   ```

3. **Run tests**:
   ```bash
   mvn test
   ```

4. **Run the application**:
   ```bash
   mvn exec:java
   ```

## Areas for Contribution

We welcome contributions in these areas:

### Good First Issues
- Bug fixes
- Documentation improvements
- Test coverage improvements
- Code refactoring

### Feature Development
- Budget tracking
- Data visualization
- Recurring transactions
- Import/export features
- Advanced filtering

### Technical Improvements
- Performance optimizations
- Database support
- REST API development
- Web UI development

## Questions?

Feel free to:
- Open an issue for discussion
- Ask in pull request comments
- Contact the maintainers

Thank you for contributing to Expense Tracker! 🙏
