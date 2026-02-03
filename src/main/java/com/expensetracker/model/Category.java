package com.expensetracker.model;

/**
 * Represents transaction categories for organizing expenses and income.
 */
public enum Category {
    FOOD("Food"),
    RENT("Rent"),
    TRANSPORT("Transport"),
    GYM("Gym"),
    HEALTH("Health"),
    SUBSCRIPTIONS("Subscriptions"),
    ENTERTAINMENT("Entertainment"),
    SHOPPING("Shopping"),
    SALARY("Salary"),
    FREELANCE("Freelance"),
    INVESTMENT("Investment"),
    OTHER("Other");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
