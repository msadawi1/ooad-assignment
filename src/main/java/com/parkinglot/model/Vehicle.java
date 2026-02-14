package com.parkinglot.model;

import java.util.List;

public abstract class Vehicle {
    private String licensePlate;
    private VehicleType type;
    private boolean hasHandicappedCard;

    public Vehicle(String licensePlate, VehicleType type, boolean hasHandicappedCard) {
        this.licensePlate = licensePlate;
        this.type = type;
        this.hasHandicappedCard = hasHandicappedCard;
    }

    public abstract List<SpotType> getAllowedSpotTypes();

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public VehicleType getType() {
        return type;
    }

    public void setType(VehicleType type) {
        this.type = type;
    }

    public boolean isHasHandicappedCard() {
        return hasHandicappedCard;
    }

    public void setHasHandicappedCard(boolean hasHandicappedCard) {
        this.hasHandicappedCard = hasHandicappedCard;
    }
}
