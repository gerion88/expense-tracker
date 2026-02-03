package com.expensetracker.service;

import com.expensetracker.exception.StorageException;
import com.expensetracker.exception.ValidationException;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionType;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.util.TransactionFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ExpenseServiceTest {

    private ExpenseService service;
    private MockTransactionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new MockTransactionRepository();
        service = new ExpenseService(repository);
    }

    @Test
    void testAddTransaction() throws ValidationException, StorageException {
        Transaction transaction = service.addTransaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "Lunch",
                LocalDate.of(2024, 1, 15)
        );

        assertNotNull(transaction);
        assertEquals(1, repository.transactions.size());
        assertEquals(transaction, repository.transactions.get(transaction.getId()));
    }

    @Test
    void testAddTransactionWithInvalidAmount() {
        assertThrows(ValidationException.class, () -> {
            service.addTransaction(
                    TransactionType.EXPENSE,
                    new BigDecimal("-10.00"),
                    "USD",
                    Category.FOOD,
                    "Invalid",
                    LocalDate.now()
            );
        });
    }

    @Test
    void testAddTransactionWithFutureDate() {
        assertThrows(ValidationException.class, () -> {
            service.addTransaction(
                    TransactionType.EXPENSE,
                    new BigDecimal("50.00"),
                    "USD",
                    Category.FOOD,
                    "Future",
                    LocalDate.now().plusDays(1)
            );
        });
    }

    @Test
    void testUpdateTransaction() throws ValidationException, StorageException {
        Transaction transaction = service.addTransaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "Original",
                LocalDate.now()
        );

        service.updateTransaction(
                transaction.getId(),
                TransactionType.INCOME,
                new BigDecimal("100.00"),
                Category.SALARY,
                "Updated",
                LocalDate.now()
        );

        Transaction updated = repository.findById(transaction.getId()).get();
        assertEquals(TransactionType.INCOME, updated.getType());
        assertEquals(new BigDecimal("100.00"), updated.getAmount());
        assertEquals("Updated", updated.getNote());
    }

    @Test
    void testDeleteTransaction() throws ValidationException, StorageException {
        Transaction transaction = service.addTransaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "To delete",
                LocalDate.now()
        );

        service.deleteTransaction(transaction.getId());
        
        assertFalse(repository.findById(transaction.getId()).isPresent());
    }

    @Test
    void testCalculateBalance() throws ValidationException, StorageException {
        LocalDate date = LocalDate.of(2024, 1, 15);
        
        service.addTransaction(TransactionType.INCOME, new BigDecimal("1000.00"), 
                "USD", Category.SALARY, "Salary", date);
        service.addTransaction(TransactionType.EXPENSE, new BigDecimal("200.00"), 
                "USD", Category.FOOD, "Groceries", date);
        service.addTransaction(TransactionType.EXPENSE, new BigDecimal("50.00"), 
                "USD", Category.TRANSPORT, "Gas", date);

        ExpenseService.BalanceSummary summary = service.calculateBalance(
                date, date
        );

        assertEquals(new BigDecimal("1000.00"), summary.getTotalIncome());
        assertEquals(new BigDecimal("250.00"), summary.getTotalExpense());
        assertEquals(new BigDecimal("750.00"), summary.getNet());
    }

    @Test
    void testCategoryBreakdown() throws ValidationException, StorageException {
        LocalDate date = LocalDate.of(2024, 1, 15);
        
        service.addTransaction(TransactionType.EXPENSE, new BigDecimal("200.00"), 
                "USD", Category.FOOD, "Groceries", date);
        service.addTransaction(TransactionType.EXPENSE, new BigDecimal("100.00"), 
                "USD", Category.FOOD, "Restaurant", date);
        service.addTransaction(TransactionType.EXPENSE, new BigDecimal("50.00"), 
                "USD", Category.TRANSPORT, "Gas", date);

        Map<Category, BigDecimal> breakdown = service.categoryBreakdown(date, date);

        assertEquals(new BigDecimal("300.00"), breakdown.get(Category.FOOD));
        assertEquals(new BigDecimal("50.00"), breakdown.get(Category.TRANSPORT));
    }

    @Test
    void testMonthlySummary() throws ValidationException, StorageException {
        service.addTransaction(TransactionType.INCOME, new BigDecimal("1000.00"), 
                "USD", Category.SALARY, "Jan Salary", LocalDate.of(2024, 1, 15));
        service.addTransaction(TransactionType.EXPENSE, new BigDecimal("200.00"), 
                "USD", Category.FOOD, "Jan Food", LocalDate.of(2024, 1, 20));
        service.addTransaction(TransactionType.INCOME, new BigDecimal("1200.00"), 
                "USD", Category.SALARY, "Feb Salary", LocalDate.of(2024, 2, 15));

        Map<YearMonth, ExpenseService.BalanceSummary> summary = service.monthlySummary(2024);

        assertEquals(12, summary.size());
        
        ExpenseService.BalanceSummary janSummary = summary.get(YearMonth.of(2024, 1));
        assertEquals(new BigDecimal("1000.00"), janSummary.getTotalIncome());
        assertEquals(new BigDecimal("200.00"), janSummary.getTotalExpense());
        
        ExpenseService.BalanceSummary febSummary = summary.get(YearMonth.of(2024, 2));
        assertEquals(new BigDecimal("1200.00"), febSummary.getTotalIncome());
    }

    @Test
    void testExportToCSV() throws ValidationException, StorageException {
        service.addTransaction(TransactionType.EXPENSE, new BigDecimal("50.00"), 
                "USD", Category.FOOD, "Test", LocalDate.of(2024, 1, 15));

        List<Transaction> transactions = service.getAllTransactions();
        String csv = service.exportToCSV(transactions);

        assertTrue(csv.contains("Date,Type,Category,Amount,Currency,Note,ID"));
        assertTrue(csv.contains("2024-01-15"));
        assertTrue(csv.contains("EXPENSE"));
        assertTrue(csv.contains("Food"));
        assertTrue(csv.contains("50.00"));
    }

    @Test
    void testFilterTransactions() throws ValidationException, StorageException {
        LocalDate date1 = LocalDate.of(2024, 1, 15);
        LocalDate date2 = LocalDate.of(2024, 2, 15);
        
        service.addTransaction(TransactionType.EXPENSE, new BigDecimal("100.00"), 
                "USD", Category.FOOD, "Jan Food", date1);
        service.addTransaction(TransactionType.INCOME, new BigDecimal("1000.00"), 
                "USD", Category.SALARY, "Jan Salary", date1);
        service.addTransaction(TransactionType.EXPENSE, new BigDecimal("50.00"), 
                "USD", Category.TRANSPORT, "Feb Transport", date2);

        TransactionFilter filter = new TransactionFilter()
                .type(TransactionType.EXPENSE)
                .category(Category.FOOD);

        List<Transaction> results = service.filterTransactions(filter);

        assertEquals(1, results.size());
        assertEquals(Category.FOOD, results.get(0).getCategory());
    }
}
