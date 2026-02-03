package com.expensetracker.util;

import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionFilterTest {

    private List<Transaction> transactions;

    @BeforeEach
    void setUp() {
        transactions = new ArrayList<>();
        
        transactions.add(new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "Groceries",
                LocalDate.of(2024, 1, 15)
        ));
        
        transactions.add(new Transaction(
                TransactionType.INCOME,
                new BigDecimal("1000.00"),
                "USD",
                Category.SALARY,
                "January Salary",
                LocalDate.of(2024, 1, 1)
        ));
        
        transactions.add(new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("200.00"),
                "USD",
                Category.RENT,
                "Monthly Rent",
                LocalDate.of(2024, 2, 1)
        ));
        
        transactions.add(new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("30.00"),
                "USD",
                Category.TRANSPORT,
                "Gas for car",
                LocalDate.of(2024, 1, 20)
        ));
    }

    @Test
    void testFilterByType() {
        TransactionFilter filter = new TransactionFilter()
                .type(TransactionType.EXPENSE);
        
        List<Transaction> results = filter.apply(transactions);
        
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(t -> t.getType() == TransactionType.EXPENSE));
    }

    @Test
    void testFilterByCategory() {
        TransactionFilter filter = new TransactionFilter()
                .category(Category.FOOD);
        
        List<Transaction> results = filter.apply(transactions);
        
        assertEquals(1, results.size());
        assertEquals(Category.FOOD, results.get(0).getCategory());
    }

    @Test
    void testFilterByDateRange() {
        TransactionFilter filter = new TransactionFilter()
                .dateFrom(LocalDate.of(2024, 1, 10))
                .dateTo(LocalDate.of(2024, 1, 31));
        
        List<Transaction> results = filter.apply(transactions);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(t -> 
                !t.getDate().isBefore(LocalDate.of(2024, 1, 10)) &&
                !t.getDate().isAfter(LocalDate.of(2024, 1, 31))
        ));
    }

    @Test
    void testFilterByMinAmount() {
        TransactionFilter filter = new TransactionFilter()
                .minAmount(new BigDecimal("100.00"));
        
        List<Transaction> results = filter.apply(transactions);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(t -> 
                t.getAmount().compareTo(new BigDecimal("100.00")) >= 0
        ));
    }

    @Test
    void testFilterByMaxAmount() {
        TransactionFilter filter = new TransactionFilter()
                .maxAmount(new BigDecimal("100.00"));
        
        List<Transaction> results = filter.apply(transactions);
        
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(t -> 
                t.getAmount().compareTo(new BigDecimal("100.00")) <= 0
        ));
    }

    @Test
    void testFilterByNoteSearch() {
        TransactionFilter filter = new TransactionFilter()
                .noteSearch("salary");
        
        List<Transaction> results = filter.apply(transactions);
        
        assertEquals(1, results.size());
        assertTrue(results.get(0).getNote().toLowerCase().contains("salary"));
    }

    @Test
    void testCombinedFilters() {
        TransactionFilter filter = new TransactionFilter()
                .type(TransactionType.EXPENSE)
                .dateFrom(LocalDate.of(2024, 1, 1))
                .dateTo(LocalDate.of(2024, 1, 31))
                .minAmount(new BigDecimal("40.00"));
        
        List<Transaction> results = filter.apply(transactions);
        
        assertEquals(1, results.size());
        Transaction result = results.get(0);
        assertEquals(TransactionType.EXPENSE, result.getType());
        assertEquals(Category.FOOD, result.getCategory());
        assertEquals(new BigDecimal("50.00"), result.getAmount());
    }

    @Test
    void testNoFilters() {
        TransactionFilter filter = new TransactionFilter();
        
        List<Transaction> results = filter.apply(transactions);
        
        assertEquals(4, results.size());
        assertFalse(filter.hasFilters());
    }

    @Test
    void testHasFilters() {
        TransactionFilter filter1 = new TransactionFilter();
        assertFalse(filter1.hasFilters());
        
        TransactionFilter filter2 = new TransactionFilter()
                .type(TransactionType.EXPENSE);
        assertTrue(filter2.hasFilters());
        
        TransactionFilter filter3 = new TransactionFilter()
                .dateFrom(LocalDate.now());
        assertTrue(filter3.hasFilters());
    }
}
