package com.expensetracker.repository;

import com.expensetracker.exception.StorageException;
import com.expensetracker.model.AppSettings;
import com.expensetracker.model.Transaction;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JSON file-based implementation of TransactionRepository.
 * Stores transactions and settings in JSON format.
 */
public class JsonFileTransactionRepository implements TransactionRepository {
    private static final String DATA_DIR = "data";
    private static final String TRANSACTIONS_FILE = "transactions.json";
    private static final String SETTINGS_FILE = "settings.json";
    
    private final Map<String, Transaction> transactions;
    private final ObjectMapper objectMapper;
    private final Path dataDir;
    private final Path transactionsFilePath;
    private final Path settingsFilePath;
    private AppSettings settings;

    public JsonFileTransactionRepository() {
        this.transactions = new ConcurrentHashMap<>();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        this.dataDir = Paths.get(DATA_DIR);
        this.transactionsFilePath = dataDir.resolve(TRANSACTIONS_FILE);
        this.settingsFilePath = dataDir.resolve(SETTINGS_FILE);
        this.settings = new AppSettings();
        
        initializeDataDirectory();
    }

    private void initializeDataDirectory() {
        try {
            if (!Files.exists(dataDir)) {
                Files.createDirectories(dataDir);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not create data directory: " + e.getMessage());
        }
    }

    @Override
    public void save(Transaction transaction) throws StorageException {
        transactions.put(transaction.getId(), transaction);
        persist();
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
            throw new StorageException("Transaction not found: " + transaction.getId());
        }
        transactions.put(transaction.getId(), transaction);
        persist();
    }

    @Override
    public void deleteById(String id) throws StorageException {
        if (transactions.remove(id) == null) {
            throw new StorageException("Transaction not found: " + id);
        }
        persist();
    }

    @Override
    public void load() throws StorageException {
        loadTransactions();
        loadSettings();
    }

    private void loadTransactions() throws StorageException {
        File file = transactionsFilePath.toFile();
        
        if (!file.exists()) {
            // No file yet, start with empty transactions
            return;
        }
        
        try {
            Transaction[] loadedTransactions = objectMapper.readValue(file, Transaction[].class);
            transactions.clear();
            for (Transaction transaction : loadedTransactions) {
                transactions.put(transaction.getId(), transaction);
            }
        } catch (IOException e) {
            throw new StorageException("Failed to load transactions from file", e);
        }
    }

    private void loadSettings() throws StorageException {
        File file = settingsFilePath.toFile();
        
        if (!file.exists()) {
            settings = new AppSettings();
            return;
        }
        
        try {
            settings = objectMapper.readValue(file, AppSettings.class);
        } catch (IOException e) {
            // If settings file is corrupted, use defaults
            System.err.println("Warning: Could not load settings, using defaults: " + e.getMessage());
            settings = new AppSettings();
        }
    }

    @Override
    public void persist() throws StorageException {
        try {
            // Save transactions
            List<Transaction> transactionList = new ArrayList<>(transactions.values());
            transactionList.sort(Comparator.comparing(Transaction::getDate).reversed()
                    .thenComparing(Transaction::getCreatedAt).reversed());
            objectMapper.writeValue(transactionsFilePath.toFile(), transactionList);
        } catch (IOException e) {
            throw new StorageException("Failed to save transactions to file", e);
        }
    }

    @Override
    public AppSettings getSettings() {
        return settings;
    }

    @Override
    public void saveSettings(AppSettings settings) throws StorageException {
        this.settings = settings;
        try {
            objectMapper.writeValue(settingsFilePath.toFile(), settings);
        } catch (IOException e) {
            throw new StorageException("Failed to save settings to file", e);
        }
    }
}
