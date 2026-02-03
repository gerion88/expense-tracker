package com.expensetracker.service;

import com.expensetracker.exception.StorageException;
import com.expensetracker.model.AppSettings;
import com.expensetracker.model.Transaction;
import com.expensetracker.repository.TransactionRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mock implementation of TransactionRepository for testing.
 */
class MockTransactionRepository implements TransactionRepository {
    
    Map<String, Transaction> transactions = new ConcurrentHashMap<>();
    private AppSettings settings = new AppSettings();

    @Override
    public void save(Transaction transaction) throws StorageException {
        transactions.put(transaction.getId(), transaction);
    }

    @Override
    public Optional<Transaction> findById(String id) {
        return Optional.ofNullable(transactions.get(id));
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions.values());
    }

    @Override
    public void update(Transaction transaction) throws StorageException {
        if (!transactions.containsKey(transaction.getId())) {
            throw new StorageException("Transaction not found");
        }
        transactions.put(transaction.getId(), transaction);
    }

    @Override
    public void deleteById(String id) throws StorageException {
        if (transactions.remove(id) == null) {
            throw new StorageException("Transaction not found");
        }
    }

    @Override
    public void load() throws StorageException {
        // No-op for mock
    }

    @Override
    public void persist() throws StorageException {
        // No-op for mock
    }

    @Override
    public AppSettings getSettings() {
        return settings;
    }

    @Override
    public void saveSettings(AppSettings settings) throws StorageException {
        this.settings = settings;
    }
}
