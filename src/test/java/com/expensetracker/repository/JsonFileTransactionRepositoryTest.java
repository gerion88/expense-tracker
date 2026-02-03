package com.expensetracker.repository;

import com.expensetracker.exception.StorageException;
import com.expensetracker.model.AppSettings;
import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JsonFileTransactionRepositoryTest {

    private JsonFileTransactionRepository repository;
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path TRANSACTIONS_FILE = DATA_DIR.resolve("transactions.json");
    private static final Path SETTINGS_FILE = DATA_DIR.resolve("settings.json");

    @BeforeEach
    void setUp() {
        repository = new JsonFileTransactionRepository();
    }

    @AfterEach
    void tearDown() throws IOException {
        // Clean up test files
        if (Files.exists(TRANSACTIONS_FILE)) {
            Files.delete(TRANSACTIONS_FILE);
        }
        if (Files.exists(SETTINGS_FILE)) {
            Files.delete(SETTINGS_FILE);
        }
    }

    @Test
    void testSaveAndLoad() throws StorageException {
        Transaction transaction = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "Test transaction",
                LocalDate.now()
        );

        repository.save(transaction);
        
        // Create new repository instance to test loading
        JsonFileTransactionRepository newRepository = new JsonFileTransactionRepository();
        newRepository.load();
        
        Optional<Transaction> loaded = newRepository.findById(transaction.getId());
        assertTrue(loaded.isPresent());
        assertEquals(transaction.getId(), loaded.get().getId());
        assertEquals(transaction.getAmount(), loaded.get().getAmount());
        assertEquals(transaction.getCategory(), loaded.get().getCategory());
    }

    @Test
    void testFindById() throws StorageException {
        Transaction transaction = new Transaction(
                TransactionType.INCOME,
                new BigDecimal("1000.00"),
                "USD",
                Category.SALARY,
                "Monthly salary",
                LocalDate.now()
        );

        repository.save(transaction);
        
        Optional<Transaction> found = repository.findById(transaction.getId());
        assertTrue(found.isPresent());
        assertEquals(transaction.getId(), found.get().getId());
    }

    @Test
    void testFindAll() throws StorageException {
        Transaction t1 = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "Transaction 1",
                LocalDate.now()
        );
        
        Transaction t2 = new Transaction(
                TransactionType.INCOME,
                new BigDecimal("100.00"),
                "USD",
                Category.SALARY,
                "Transaction 2",
                LocalDate.now()
        );

        repository.save(t1);
        repository.save(t2);
        
        List<Transaction> all = repository.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void testUpdate() throws StorageException {
        Transaction transaction = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "Original",
                LocalDate.now()
        );

        repository.save(transaction);
        
        transaction.setNote("Updated");
        transaction.setAmount(new BigDecimal("75.00"));
        repository.update(transaction);
        
        Optional<Transaction> updated = repository.findById(transaction.getId());
        assertTrue(updated.isPresent());
        assertEquals("Updated", updated.get().getNote());
        assertEquals(new BigDecimal("75.00"), updated.get().getAmount());
    }

    @Test
    void testDelete() throws StorageException {
        Transaction transaction = new Transaction(
                TransactionType.EXPENSE,
                new BigDecimal("50.00"),
                "USD",
                Category.FOOD,
                "To delete",
                LocalDate.now()
        );

        repository.save(transaction);
        assertTrue(repository.findById(transaction.getId()).isPresent());
        
        repository.deleteById(transaction.getId());
        assertFalse(repository.findById(transaction.getId()).isPresent());
    }

    @Test
    void testDeleteNonExistent() {
        assertThrows(StorageException.class, () -> {
            repository.deleteById("non-existent-id");
        });
    }

    @Test
    void testSettings() throws StorageException {
        AppSettings settings = new AppSettings();
        settings.setDefaultCurrency("EUR");
        
        repository.saveSettings(settings);
        
        // Create new repository to test loading
        JsonFileTransactionRepository newRepository = new JsonFileTransactionRepository();
        newRepository.load();
        
        AppSettings loaded = newRepository.getSettings();
        assertEquals("EUR", loaded.getDefaultCurrency());
    }

    @Test
    void testLoadWithNoFiles() throws StorageException {
        // Should not throw exception when files don't exist
        JsonFileTransactionRepository newRepository = new JsonFileTransactionRepository();
        assertDoesNotThrow(() -> newRepository.load());
        
        List<Transaction> transactions = newRepository.findAll();
        assertEquals(0, transactions.size());
    }
}
