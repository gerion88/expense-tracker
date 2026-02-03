package com.expensetracker.cli;

import com.expensetracker.exception.StorageException;
import com.expensetracker.exception.ValidationException;
import com.expensetracker.model.AppSettings;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionType;
import com.expensetracker.repository.JsonFileTransactionRepository;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.service.ExpenseService;
import com.expensetracker.util.TransactionFilter;

import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/**
 * Main console application for the Expense Tracker.
 * Provides interactive CLI for managing personal finances.
 */
public class ConsoleApp {
    
    private final ExpenseService service;
    private final InputReader inputReader;
    private final Menu menu;
    private final Scanner scanner;
    private boolean running;

    public ConsoleApp() {
        TransactionRepository repository = new JsonFileTransactionRepository();
        this.service = new ExpenseService(repository);
        this.scanner = new Scanner(System.in);
        this.inputReader = new InputReader(scanner);
        this.menu = new Menu();
        this.running = true;
    }

    public static void main(String[] args) {
        ConsoleApp app = new ConsoleApp();
        app.run();
    }

    public void run() {
        menu.displayWelcome();
        loadData();

        while (running) {
            try {
                menu.displayMainMenu();
                int choice = inputReader.readInt("Enter your choice (1-9): ", 1, 9);
                
                if (choice == -1) continue;

                handleMenuChoice(choice);
            } catch (Exception e) {
                menu.displayError("Unexpected error: " + e.getMessage());
                e.printStackTrace();
            }
        }

        menu.displayGoodbye();
        scanner.close();
    }

    private void loadData() {
        try {
            service.loadData();
            menu.displayInfo("Data loaded successfully.");
        } catch (StorageException e) {
            menu.displayError("Could not load data: " + e.getMessage());
            menu.displayInfo("Starting with empty transaction list.");
        }
    }

    private void handleMenuChoice(int choice) {
        switch (choice) {
            case 1 -> addTransaction();
            case 2 -> listTransactions();
            case 3 -> searchAndFilter();
            case 4 -> showReports();
            case 5 -> editTransaction();
            case 6 -> deleteTransaction();
            case 7 -> exportToCSV();
            case 8 -> settings();
            case 9 -> exit();
        }
    }

    private void addTransaction() {
        System.out.println("\n=== Add New Transaction ===\n");
        
        try {
            TransactionType type = inputReader.readTransactionType("Select transaction type:");
            BigDecimal amount = inputReader.readAmount("Enter amount: ");
            if (amount == null) {
                menu.displayInfo("Transaction cancelled.");
                return;
            }

            Category category = inputReader.readCategory("Select category:", type);
            
            AppSettings settings = service.getSettings();
            String currency = inputReader.readOptionalString("Enter currency [" + settings.getDefaultCurrency() + "]: ");
            if (currency == null || currency.isEmpty()) {
                currency = settings.getDefaultCurrency();
            }

            String note = inputReader.readOptionalString("Enter note (optional): ");
            
            LocalDate date = inputReader.readDate("Enter date (yyyy-MM-dd) [today]: ", false);

            Transaction transaction = service.addTransaction(type, amount, currency, category, note, date);
            
            menu.displaySuccess("Transaction added successfully!");
            System.out.println("  ID: " + transaction.getShortId());
            System.out.println("  " + type.getDisplayName() + " of " + currency + " " + amount);
            
        } catch (ValidationException e) {
            menu.displayError("Validation failed: " + e.getMessage());
        } catch (StorageException e) {
            menu.displayError("Could not save transaction: " + e.getMessage());
        }
    }

    private void listTransactions() {
        System.out.println("\n=== All Transactions ===");
        List<Transaction> transactions = service.getAllTransactions();
        menu.displayTransactions(transactions, false);
        inputReader.waitForEnter();
    }

    private void searchAndFilter() {
        System.out.println("\n=== Search / Filter Transactions ===\n");
        System.out.println("Leave filters empty to skip them.");
        
        TransactionFilter filter = new TransactionFilter();

        LocalDate dateFrom = inputReader.readDate("From date (yyyy-MM-dd) [skip]: ", true);
        if (dateFrom != null) {
            filter.dateFrom(dateFrom);
        }

        LocalDate dateTo = inputReader.readDate("To date (yyyy-MM-dd) [skip]: ", true);
        if (dateTo != null) {
            filter.dateTo(dateTo);
        }

        System.out.println("\nFilter by type?");
        System.out.println("  1. Income");
        System.out.println("  2. Expense");
        System.out.println("  3. Skip");
        int typeChoice = inputReader.readInt("Enter choice (1-3): ", 1, 3);
        if (typeChoice == 1) {
            filter.type(TransactionType.INCOME);
        } else if (typeChoice == 2) {
            filter.type(TransactionType.EXPENSE);
        }

        System.out.println("\nFilter by category?");
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            System.out.printf("  %d. %s\n", i + 1, categories[i].getDisplayName());
        }
        System.out.printf("  %d. Skip\n", categories.length + 1);
        
        int catChoice = inputReader.readInt("Enter choice (1-" + (categories.length + 1) + "): ", 
                                           1, categories.length + 1);
        if (catChoice != categories.length + 1) {
            filter.category(categories[catChoice - 1]);
        }

        BigDecimal minAmount = inputReader.readAmount("Minimum amount [skip]: ");
        if (minAmount != null) {
            filter.minAmount(minAmount);
        }

        BigDecimal maxAmount = inputReader.readAmount("Maximum amount [skip]: ");
        if (maxAmount != null) {
            filter.maxAmount(maxAmount);
        }

        String noteSearch = inputReader.readOptionalString("Search in notes [skip]: ");
        if (noteSearch != null && !noteSearch.isEmpty()) {
            filter.noteSearch(noteSearch);
        }

        List<Transaction> results = service.filterTransactions(filter);
        
        System.out.println("\n=== Filter Results ===");
        menu.displayTransactions(results, false);
        inputReader.waitForEnter();
    }

    private void showReports() {
        System.out.println("\n=== Reports Menu ===\n");
        System.out.println("  1. Balance Summary (Date Range)");
        System.out.println("  2. Category Breakdown (Date Range)");
        System.out.println("  3. Monthly Summary (Year)");
        System.out.println("  4. Back");

        int choice = inputReader.readInt("Enter choice (1-4): ", 1, 4);
        
        switch (choice) {
            case 1 -> showBalanceSummary();
            case 2 -> showCategoryBreakdown();
            case 3 -> showMonthlySummary();
            case 4 -> { /* Back */ }
        }
    }

    private void showBalanceSummary() {
        System.out.println("\n=== Balance Summary ===\n");
        
        LocalDate from = inputReader.readDate("From date (yyyy-MM-dd): ", false);
        LocalDate to = inputReader.readDate("To date (yyyy-MM-dd): ", false);
        
        ExpenseService.BalanceSummary summary = service.calculateBalance(from, to);
        menu.displayBalanceSummary(summary, from + " to " + to);
        inputReader.waitForEnter();
    }

    private void showCategoryBreakdown() {
        System.out.println("\n=== Category Breakdown ===\n");
        
        LocalDate from = inputReader.readDate("From date (yyyy-MM-dd): ", false);
        LocalDate to = inputReader.readDate("To date (yyyy-MM-dd): ", false);
        
        Map<Category, BigDecimal> breakdown = service.categoryBreakdown(from, to);
        menu.displayCategoryBreakdown(breakdown);
        inputReader.waitForEnter();
    }

    private void showMonthlySummary() {
        System.out.println("\n=== Monthly Summary ===\n");
        
        int year = inputReader.readInt("Enter year (e.g., 2024): ", 2000, 2100);
        if (year == -1) return;
        
        Map<YearMonth, ExpenseService.BalanceSummary> summary = service.monthlySummary(year);
        menu.displayMonthlySummary(summary);
        inputReader.waitForEnter();
    }

    private void editTransaction() {
        System.out.println("\n=== Edit Transaction ===\n");
        
        String id = inputReader.readLine("Enter transaction ID (or partial ID): ");
        if (id.isEmpty()) {
            menu.displayInfo("Edit cancelled.");
            return;
        }

        Optional<Transaction> transactionOpt = service.findTransaction(id);
        if (transactionOpt.isEmpty()) {
            menu.displayError("Transaction not found.");
            return;
        }

        Transaction existing = transactionOpt.get();
        System.out.println("\nCurrent transaction:");
        menu.displayTransaction(existing);

        System.out.println("\nEnter new values (press Enter to keep current):\n");

        try {
            TransactionType type = inputReader.readTransactionType("Select transaction type [" + 
                    existing.getType() + "]:");
            
            BigDecimal amount = inputReader.readAmount("Enter amount [" + existing.getAmount() + "]: ");
            if (amount == null) {
                amount = existing.getAmount();
            }

            Category category = inputReader.readCategory("Select category [" + 
                    existing.getCategory() + "]:", type);

            String note = inputReader.readOptionalString("Enter note [" + existing.getNote() + "]: ");
            if (note == null) {
                note = existing.getNote();
            }

            LocalDate date = inputReader.readDate("Enter date (yyyy-MM-dd) [" + 
                    existing.getDate() + "]: ", true);
            if (date == null) {
                date = existing.getDate();
            }

            service.updateTransaction(existing.getId(), type, amount, category, note, date);
            menu.displaySuccess("Transaction updated successfully!");
            
        } catch (ValidationException e) {
            menu.displayError("Validation failed: " + e.getMessage());
        } catch (StorageException e) {
            menu.displayError("Could not update transaction: " + e.getMessage());
        }
    }

    private void deleteTransaction() {
        System.out.println("\n=== Delete Transaction ===\n");
        
        String id = inputReader.readLine("Enter transaction ID (or partial ID): ");
        if (id.isEmpty()) {
            menu.displayInfo("Delete cancelled.");
            return;
        }

        Optional<Transaction> transactionOpt = service.findTransaction(id);
        if (transactionOpt.isEmpty()) {
            menu.displayError("Transaction not found.");
            return;
        }

        Transaction transaction = transactionOpt.get();
        System.out.println("\nTransaction to delete:");
        menu.displayTransaction(transaction);

        boolean confirmed = inputReader.readConfirmation("\nAre you sure you want to delete this transaction?");
        if (!confirmed) {
            menu.displayInfo("Delete cancelled.");
            return;
        }

        try {
            service.deleteTransaction(transaction.getId());
            menu.displaySuccess("Transaction deleted successfully!");
        } catch (ValidationException | StorageException e) {
            menu.displayError("Could not delete transaction: " + e.getMessage());
        }
    }

    private void exportToCSV() {
        System.out.println("\n=== Export to CSV ===\n");
        
        List<Transaction> transactions = service.getAllTransactions();
        if (transactions.isEmpty()) {
            menu.displayInfo("No transactions to export.");
            return;
        }

        String filename = inputReader.readLine("Enter filename [transactions.csv]: ");
        if (filename.isEmpty()) {
            filename = "transactions.csv";
        }
        if (!filename.endsWith(".csv")) {
            filename += ".csv";
        }

        try {
            String csv = service.exportToCSV(transactions);
            FileWriter writer = new FileWriter(filename);
            writer.write(csv);
            writer.close();
            
            menu.displaySuccess("Exported " + transactions.size() + " transactions to " + filename);
        } catch (IOException e) {
            menu.displayError("Could not write to file: " + e.getMessage());
        }
    }

    private void settings() {
        System.out.println("\n=== Settings ===\n");
        
        AppSettings settings = service.getSettings();
        System.out.println("Current default currency: " + settings.getDefaultCurrency());
        
        String newCurrency = inputReader.readLine("Enter new default currency (e.g., USD, EUR) [keep current]: ");
        if (!newCurrency.isEmpty()) {
            settings.setDefaultCurrency(newCurrency.toUpperCase());
            try {
                service.updateSettings(settings);
                menu.displaySuccess("Settings updated successfully!");
            } catch (StorageException e) {
                menu.displayError("Could not save settings: " + e.getMessage());
            }
        }
    }

    private void exit() {
        running = false;
    }
}
