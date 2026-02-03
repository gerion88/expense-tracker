package com.expensetracker.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void testTransactionCreation() {
        LocalDate date = LocalDate.of(2024, 1, 15);
        Transaction transaction = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "Grocery shopping",
                date
        );

        assertNotNull(transaction.getId());
        assertEquals(TransactionType.EXPENSE, transaction.getType());
        assertEquals(new BigDecimal("50.00"), transaction.getAmount());
        assertEquals("USD", transaction.getCurrency());
        assertEquals(Category.FOOD, transaction.getCategory());
        assertEquals("Grocery shopping", transaction.getNote());
        assertEquals(date, transaction.getDate());
        assertNotNull(transaction.getCreatedAt());
    }

    @Test
    void testAmountScale() {
        Transaction transaction = new Transaction(
                TransactionType.INCOME,
                new BigDecimal("100.999"),
                "USD",
                Category.SALARY,
                "Test",
                LocalDate.now()
        );

        assertEquals(2, transaction.getAmount().scale());
        assertEquals(new BigDecimal("101.00"), transaction.getAmount());
    }

    @Test
    void testShortId() {
        Transaction transaction = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("25.00"),
                "USD",
                Category.TRANSPORT,
                "Bus fare",
                LocalDate.now()
        );

        String shortId = transaction.getShortId();
        assertNotNull(shortId);
        assertEquals(8, shortId.length());
        assertTrue(transaction.getId().startsWith(shortId));
    }

    @Test
    void testEquals() {
        Transaction t1 = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "Test",
                LocalDate.now()
        );

        Transaction t2 = new Transaction(
                TransactionType.INCOME,
                new BigDecimal("100.00"),
                "EUR",
                Category.SALARY,
                "Different",
                LocalDate.now()
        );

        assertEquals(t1, t1);
        assertNotEquals(t1, t2);
    }
}
