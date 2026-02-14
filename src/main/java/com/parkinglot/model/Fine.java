package com.parkinglot.model;

import java.time.LocalDateTime;

public class Fine {
    private int fineId;
    private String licensePlate;
    private String ticketId;
    private String fineType;
    private double fineAmount;
    private String fineScheme;
    private boolean paid;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    public Fine() {}

    public Fine(String licensePlate, String ticketId, String fineType,
                double fineAmount, String fineScheme) {
        this.licensePlate = licensePlate;
        this.ticketId = ticketId;
        this.fineType = fineType;
        this.fineAmount = fineAmount;
        this.fineScheme = fineScheme;
        this.paid = false;
        this.createdAt = LocalDateTime.now();
    }

    public int getFineId() {
        return fineId;
    }

    public void setFineId(int fineId) {
        this.fineId = fineId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getFineType() {
        return fineType;
    }

    public void setFineType(String fineType) {
        this.fineType = fineType;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public void setFineAmount(double fineAmount) {
        this.fineAmount = fineAmount;
    }

    public String getFineScheme() {
        return fineScheme;
    }

    public void setFineScheme(String fineScheme) {
        this.fineScheme = fineScheme;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }
}
