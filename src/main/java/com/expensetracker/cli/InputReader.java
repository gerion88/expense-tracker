package com.expensetracker.cli;

import com.expensetracker.model.Category;
import com.expensetracker.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Utility class for reading and validating user input from console.
 */
public class InputReader {
    
    private final Scanner scanner;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                String input = readLine(prompt);
                if (input.isEmpty()) {
                    return -1; // Allow empty for cancellation
                }
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    public BigDecimal readAmount(String prompt) {
        while (true) {
            try {
                String input = readLine(prompt);
                if (input.isEmpty()) {
                    return null;
                }
                BigDecimal amount = new BigDecimal(input);
                if (amount.compareTo(BigDecimal.ZERO) > 0) {
                    return amount;
                }
                System.out.println("Amount must be greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a valid number.");
            }
        }
    }

    public LocalDate readDate(String prompt, boolean allowEmpty) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                if (allowEmpty) {
                    return null;
                } else {
                    return LocalDate.now();
                }
            }
            try {
                LocalDate date = LocalDate.parse(input, DATE_FORMATTER);
                if (date.isAfter(LocalDate.now())) {
                    System.out.println("Date cannot be in the future.");
                    continue;
                }
                return date;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g., 2024-01-15)");
            }
        }
    }

    public TransactionType readTransactionType(String prompt) {
        System.out.println(prompt);
        System.out.println("  1. Income");
        System.out.println("  2. Expense");
        
        int choice = readInt("Enter choice (1-2): ", 1, 2);
        return choice == 1 ? TransactionType.INCOME : TransactionType.EXPENSE;
    }

    public Category readCategory(String prompt, TransactionType type) {
        System.out.println(prompt);
        Category[] categories = Category.values();
        
        // Filter categories based on type
        Category[] relevantCategories;
        if (type == TransactionType.INCOME) {
            relevantCategories = new Category[]{Category.SALARY, Category.FREELANCE, 
                                               Category.INVESTMENT, Category.OTHER};
        } else {
            relevantCategories = new Category[]{Category.FOOD, Category.RENT, Category.TRANSPORT,
                                               Category.GYM, Category.HEALTH, Category.SUBSCRIPTIONS,
                                               Category.ENTERTAINMENT, Category.SHOPPING, Category.OTHER};
        }
        
        for (int i = 0; i < relevantCategories.length; i++) {
            System.out.printf("  %d. %s\n", i + 1, relevantCategories[i].getDisplayName());
        }
        
        int choice = readInt("Enter choice (1-" + relevantCategories.length + "): ", 
                           1, relevantCategories.length);
        return relevantCategories[choice - 1];
    }

    public boolean readConfirmation(String prompt) {
        String input = readLine(prompt + " (y/n): ").toLowerCase();
        return input.equals("y") || input.equals("yes");
    }

    public String readOptionalString(String prompt) {
        String input = readLine(prompt);
        return input.isEmpty() ? null : input;
    }

    public void waitForEnter() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
