package com.parkinglot.model;

import java.time.LocalDateTime;

public class ParkingTicket {
    private String ticketId;
    private String licensePlate;
    private VehicleType vehicleType;
    private String spotId;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private int durationHours;
    private boolean active;
    private boolean hasHandicappedCard;

    public ParkingTicket() {}

    public ParkingTicket(String ticketId, String licensePlate, VehicleType vehicleType,
                         String spotId, LocalDateTime entryTime, boolean hasHandicappedCard) {
        this.ticketId = ticketId;
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
        this.spotId = spotId;
        this.entryTime = entryTime;
        this.active = true;
        this.hasHandicappedCard = hasHandicappedCard;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getSpotId() {
        return spotId;
    }

    public void setSpotId(String spotId) {
        this.spotId = spotId;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(int durationHours) {
        this.durationHours = durationHours;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isHasHandicappedCard() {
        return hasHandicappedCard;
    }

    public void setHasHandicappedCard(boolean hasHandicappedCard) {
        this.hasHandicappedCard = hasHandicappedCard;
    }
}
