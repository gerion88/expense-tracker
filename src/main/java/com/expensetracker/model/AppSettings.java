package com.expensetracker.model;

/**
 * Represents application settings and user preferences.
 */
public class AppSettings {
    private String defaultCurrency;

    public AppSettings() {
        this.defaultCurrency = "USD";
    }

    public String getDefaultCurrency() {
        return defaultCurrency;
    }

    public void setDefaultCurrency(String defaultCurrency) {
        this.defaultCurrency = defaultCurrency;
    }

    @Override
    public String toString() {
        return "AppSettings{" +
                "defaultCurrency='" + defaultCurrency + '\'' +
                '}';
    }
}
