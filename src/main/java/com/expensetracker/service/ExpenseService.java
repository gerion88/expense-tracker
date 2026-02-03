package com.expensetracker.service;

import com.expensetracker.exception.StorageException;
import com.expensetracker.exception.ValidationException;
import com.expensetracker.model.AppSettings;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionType;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.util.TransactionFilter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for managing expense tracking business logic.
 */
public class ExpenseService {
    
    private final TransactionRepository repository;

    public ExpenseService(TransactionRepository repository) {
        this.repository = repository;
    }

    /**
     * Adds a new transaction after validation.
     */
    public Transaction addTransaction(TransactionType type, BigDecimal amount, String currency,
                                     Category category, String note, LocalDate date) 
            throws ValidationException, StorageException {
        validateTransaction(type, amount, date);
        
        Transaction transaction = new Transaction(type, amount, currency, category, note, date);
        repository.save(transaction);
        return transaction;
    }

    /**
     * Updates an existing transaction.
     */
    public void updateTransaction(String id, TransactionType type, BigDecimal amount,
                                 Category category, String note, LocalDate date) 
            throws ValidationException, StorageException {
        validateTransaction(type, amount, date);
        
        Transaction transaction = repository.findById(id)
                .orElseThrow(() -> new ValidationException("Transaction not found: " + id));
        
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setCategory(category);
        transaction.setNote(note);
        transaction.setDate(date);
        
        repository.update(transaction);
    }

    /**
     * Deletes a transaction by ID.
     */
    public void deleteTransaction(String id) throws ValidationException, StorageException {
        if (!repository.findById(id).isPresent()) {
            throw new ValidationException("Transaction not found: " + id);
        }
        repository.deleteById(id);
    }

    /**
     * Retrieves all transactions.
     */
    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = repository.findAll();
        transactions.sort(Comparator.comparing(Transaction::getDate).reversed()
                .thenComparing(Transaction::getCreatedAt).reversed());
        return transactions;
    }

    /**
     * Finds a transaction by ID or partial ID.
     */
    public Optional<Transaction> findTransaction(String idOrPartial) {
        // Try exact match first
        Optional<Transaction> exact = repository.findById(idOrPartial);
        if (exact.isPresent()) {
            return exact;
        }
        
        // Try partial match
        return repository.findAll().stream()
                .filter(t -> t.getId().startsWith(idOrPartial))
                .findFirst();
    }

    /**
     * Filters transactions based on criteria.
     */
    public List<Transaction> filterTransactions(TransactionFilter filter) {
        List<Transaction> filtered = filter.apply(repository.findAll());
        filtered.sort(Comparator.comparing(Transaction::getDate).reversed()
                .thenComparing(Transaction::getCreatedAt).reversed());
        return filtered;
    }

    /**
     * Calculates balance summary for a date range.
     */
    public BalanceSummary calculateBalance(LocalDate from, LocalDate to) {
        TransactionFilter filter = new TransactionFilter()
                .dateFrom(from)
                .dateTo(to);
        
        List<Transaction> transactions = filter.apply(repository.findAll());
        
        BigDecimal totalIncome = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalExpense = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return new BalanceSummary(totalIncome, totalExpense);
    }

    /**
     * Breaks down expenses by category for a date range.
     */
    public Map<Category, BigDecimal> categoryBreakdown(LocalDate from, LocalDate to) {
        TransactionFilter filter = new TransactionFilter()
                .dateFrom(from)
                .dateTo(to)
                .type(TransactionType.EXPENSE);
        
        List<Transaction> expenses = filter.apply(repository.findAll());
        
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));
    }

    /**
     * Generates monthly summary for a given year.
     */
    public Map<YearMonth, BalanceSummary> monthlySummary(int year) {
        Map<YearMonth, BalanceSummary> summary = new TreeMap<>();
        
        List<Transaction> yearTransactions = repository.findAll().stream()
                .filter(t -> t.getDate().getYear() == year)
                .collect(Collectors.toList());
        
        for (int month = 1; month <= 12; month++) {
            YearMonth yearMonth = YearMonth.of(year, month);
            LocalDate from = yearMonth.atDay(1);
            LocalDate to = yearMonth.atEndOfMonth();
            
            BalanceSummary monthBalance = calculateBalance(from, to);
            summary.put(yearMonth, monthBalance);
        }
        
        return summary;
    }

    /**
     * Exports transactions to CSV format.
     */
    public String exportToCSV(List<Transaction> transactions) {
        StringBuilder csv = new StringBuilder();
        csv.append("Date,Type,Category,Amount,Currency,Note,ID\n");
        
        for (Transaction t : transactions) {
            csv.append(String.format("%s,%s,%s,%.2f,%s,\"%s\",%s\n",
                    t.getDate(),
                    t.getType(),
                    t.getCategory(),
                    t.getAmount(),
                    t.getCurrency(),
                    t.getNote() != null ? t.getNote().replace("\"", "\"\"") : "",
                    t.getId()
            ));
        }
        
        return csv.toString();
    }

    /**
     * Gets application settings.
     */
    public AppSettings getSettings() {
        return repository.getSettings();
    }

    /**
     * Updates application settings.
     */
    public void updateSettings(AppSettings settings) throws StorageException {
        repository.saveSettings(settings);
    }

    /**
     * Loads data from storage.
     */
    public void loadData() throws StorageException {
        repository.load();
    }

    private void validateTransaction(TransactionType type, BigDecimal amount, LocalDate date) 
            throws ValidationException {
        if (type == null) {
            throw new ValidationException("Transaction type is required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Amount must be greater than zero");
        }
        if (date == null) {
            throw new ValidationException("Date is required");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException("Date cannot be in the future");
        }
    }

    /**
     * Inner class representing a balance summary.
     */
    public static class BalanceSummary {
        private final BigDecimal totalIncome;
        private final BigDecimal totalExpense;
        private final BigDecimal net;

        public BalanceSummary(BigDecimal totalIncome, BigDecimal totalExpense) {
            this.totalIncome = totalIncome;
            this.totalExpense = totalExpense;
            this.net = totalIncome.subtract(totalExpense);
        }

        public BigDecimal getTotalIncome() {
            return totalIncome;
        }

        public BigDecimal getTotalExpense() {
            return totalExpense;
        }

        public BigDecimal getNet() {
            return net;
        }
    }
}
