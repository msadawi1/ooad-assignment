package com.parkinglot.service;

public enum FineScheme {
    A("Fixed Fine (RM 50)"),
    B("Progressive Fine"),
    C("Hourly Fine (RM 20/hr)");

    private final String description;

    FineScheme(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return name() + " - " + description;
    }
}
