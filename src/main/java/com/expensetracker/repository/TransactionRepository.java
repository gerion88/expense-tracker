package com.expensetracker.repository;

import com.expensetracker.exception.StorageException;
import com.expensetracker.model.AppSettings;
import com.expensetracker.model.Transaction;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for transaction persistence operations.
 */
public interface TransactionRepository {
    
    /**
     * Saves a transaction.
     */
    void save(Transaction transaction) throws StorageException;
    
    /**
     * Finds a transaction by ID.
     */
    Optional<Transaction> findById(String id);
    
    /**
     * Retrieves all transactions.
     */
    List<Transaction> findAll();
    
    /**
     * Updates an existing transaction.
     */
    void update(Transaction transaction) throws StorageException;
    
    /**
     * Deletes a transaction by ID.
     */
    void deleteById(String id) throws StorageException;
    
    /**
     * Loads transactions from storage.
     */
    void load() throws StorageException;
    
    /**
     * Persists all transactions to storage.
     */
    void persist() throws StorageException;
    
    /**
     * Retrieves application settings.
     */
    AppSettings getSettings();
    
    /**
     * Saves application settings.
     */
    void saveSettings(AppSettings settings) throws StorageException;
}
