package com.expensetracker.util;

import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
import com.expensetracker.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Utility class for filtering transactions based on various criteria.
 */
public class TransactionFilter {
    
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private TransactionType type;
    private Category category;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private String noteSearch;

    public TransactionFilter() {
    }

    public TransactionFilter dateFrom(LocalDate dateFrom) {
        this.dateFrom = dateFrom;
        return this;
    }

    public TransactionFilter dateTo(LocalDate dateTo) {
        this.dateTo = dateTo;
        return this;
    }

    public TransactionFilter type(TransactionType type) {
        this.type = type;
        return this;
    }

    public TransactionFilter category(Category category) {
        this.category = category;
        return this;
    }

    public TransactionFilter minAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
        return this;
    }

    public TransactionFilter maxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
        return this;
    }

    public TransactionFilter noteSearch(String noteSearch) {
        this.noteSearch = noteSearch;
        return this;
    }

    /**
     * Applies all configured filters to a list of transactions.
     */
    public List<Transaction> apply(List<Transaction> transactions) {
        return transactions.stream()
                .filter(buildPredicate())
                .collect(Collectors.toList());
    }

    private Predicate<Transaction> buildPredicate() {
        Predicate<Transaction> predicate = t -> true;

        if (dateFrom != null) {
            predicate = predicate.and(t -> !t.getDate().isBefore(dateFrom));
        }

        if (dateTo != null) {
            predicate = predicate.and(t -> !t.getDate().isAfter(dateTo));
        }

        if (type != null) {
            predicate = predicate.and(t -> t.getType() == type);
        }

        if (category != null) {
            predicate = predicate.and(t -> t.getCategory() == category);
        }

        if (minAmount != null) {
            predicate = predicate.and(t -> t.getAmount().compareTo(minAmount) >= 0);
        }

        if (maxAmount != null) {
            predicate = predicate.and(t -> t.getAmount().compareTo(maxAmount) <= 0);
        }

        if (noteSearch != null && !noteSearch.isBlank()) {
            String searchLower = noteSearch.toLowerCase();
            predicate = predicate.and(t -> 
                t.getNote() != null && t.getNote().toLowerCase().contains(searchLower)
            );
        }

        return predicate;
    }

    public boolean hasFilters() {
        return dateFrom != null || dateTo != null || type != null || 
               category != null || minAmount != null || maxAmount != null || 
               (noteSearch != null && !noteSearch.isBlank());
    }
}
