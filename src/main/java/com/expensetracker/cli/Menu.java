package com.expensetracker.cli;

import com.expensetracker.model.Transaction;
import com.expensetracker.service.ExpenseService;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Handles menu display and transaction formatting for the CLI.
 */
public class Menu {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int PAGE_SIZE = 10;

    public void displayMainMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║       EXPENSE TRACKER - Main Menu      ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("  1. Add Transaction");
        System.out.println("  2. List Transactions");
        System.out.println("  3. Search / Filter");
        System.out.println("  4. Summary / Reports");
        System.out.println("  5. Edit Transaction");
        System.out.println("  6. Delete Transaction");
        System.out.println("  7. Export to CSV");
        System.out.println("  8. Settings");
        System.out.println("  9. Exit");
        System.out.println();
    }

    public void displayTransactions(List<Transaction> transactions, boolean paginate) {
        if (transactions.isEmpty()) {
            System.out.println("\nNo transactions found.");
            return;
        }

        System.out.println("\n" + "═".repeat(120));
        System.out.printf("%-12s %-8s %-15s %12s %-5s %-40s %-10s\n",
                "Date", "Type", "Category", "Amount", "Curr", "Note", "ID");
        System.out.println("═".repeat(120));

        int count = 0;
        for (Transaction t : transactions) {
            displayTransaction(t);
            count++;
            
            if (paginate && count % PAGE_SIZE == 0 && count < transactions.size()) {
                System.out.println("\n--- Page " + (count / PAGE_SIZE) + " ---");
                System.out.print("Press Enter to see more, or type 'q' to stop: ");
                // This would need scanner input from caller
            }
        }
        
        System.out.println("═".repeat(120));
        System.out.println("Total: " + transactions.size() + " transaction(s)");
    }

    public void displayTransaction(Transaction t) {
        String note = t.getNote() != null ? t.getNote() : "";
        if (note.length() > 40) {
            note = note.substring(0, 37) + "...";
        }
        
        String typeSymbol = t.getType().name().equals("INCOME") ? "+" : "-";
        
        System.out.printf("%-12s %-8s %-15s %11s%s %-5s %-40s %-10s\n",
                t.getDate().format(DATE_FORMATTER),
                typeSymbol + t.getType().name().substring(0, Math.min(6, t.getType().name().length())),
                t.getCategory().getDisplayName(),
                String.format("%.2f", t.getAmount()),
                "",
                t.getCurrency(),
                note,
                t.getShortId());
    }

    public void displayBalanceSummary(ExpenseService.BalanceSummary summary, String period) {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║         Balance Summary - " + String.format("%-12s", period) + "║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.printf("  Total Income:   %12.2f\n", summary.getTotalIncome());
        System.out.printf("  Total Expense:  %12.2f\n", summary.getTotalExpense());
        System.out.println("  " + "─".repeat(30));
        System.out.printf("  Net Balance:    %12.2f\n", summary.getNet());
        
        if (summary.getNet().compareTo(BigDecimal.ZERO) > 0) {
            System.out.println("  Status: ✓ Positive (Surplus)");
        } else if (summary.getNet().compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("  Status: ✗ Negative (Deficit)");
        } else {
            System.out.println("  Status: = Balanced");
        }
    }

    public void displayCategoryBreakdown(Map<com.expensetracker.model.Category, BigDecimal> breakdown) {
        if (breakdown.isEmpty()) {
            System.out.println("\nNo expense data available.");
            return;
        }

        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║      Expense Breakdown by Category     ║");
        System.out.println("╚════════════════════════════════════════╝");

        BigDecimal total = breakdown.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        breakdown.entrySet().stream()
                .sorted(Map.Entry.<com.expensetracker.model.Category, BigDecimal>comparingByValue().reversed())
                .forEach(entry -> {
                    BigDecimal percentage = total.compareTo(BigDecimal.ZERO) > 0
                            ? entry.getValue().divide(total, 4, BigDecimal.ROUND_HALF_UP)
                                    .multiply(new BigDecimal("100"))
                            : BigDecimal.ZERO;
                    
                    System.out.printf("  %-20s %10.2f (%5.1f%%)\n",
                            entry.getKey().getDisplayName(),
                            entry.getValue(),
                            percentage);
                });

        System.out.println("  " + "─".repeat(38));
        System.out.printf("  %-20s %10.2f\n", "Total", total);
    }

    public void displayMonthlySummary(Map<YearMonth, ExpenseService.BalanceSummary> summary) {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                    Monthly Summary                         ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.printf("%-10s %12s %12s %12s\n", "Month", "Income", "Expense", "Net");
        System.out.println("─".repeat(60));

        summary.forEach((month, balance) -> {
            System.out.printf("%-10s %12.2f %12.2f %12.2f\n",
                    month.toString(),
                    balance.getTotalIncome(),
                    balance.getTotalExpense(),
                    balance.getNet());
        });
    }

    public void displayWelcome() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                            ║");
        System.out.println("║              Welcome to EXPENSE TRACKER                    ║");
        System.out.println("║         Your Personal Finance Management Tool              ║");
        System.out.println("║                                                            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
    }

    public void displayGoodbye() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                            ║");
        System.out.println("║        Thank you for using Expense Tracker!                ║");
        System.out.println("║              Keep tracking, keep thriving!                 ║");
        System.out.println("║                                                            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
    }

    public void displayError(String message) {
        System.out.println("\n❌ Error: " + message);
    }

    public void displaySuccess(String message) {
        System.out.println("\n✓ " + message);
    }

    public void displayInfo(String message) {
        System.out.println("\nℹ " + message);
    }
}
