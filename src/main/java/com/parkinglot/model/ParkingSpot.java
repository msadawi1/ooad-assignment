package com.parkinglot.model;

public class ParkingSpot {
    private String spotId;
    private int floorNumber;
    private int rowNumber;
    private int spotNumber;
    private SpotType spotType;
    private boolean occupied;
    private String currentPlate;

    public ParkingSpot() {}

    public ParkingSpot(String spotId, int floorNumber, int rowNumber, int spotNumber,
                       SpotType spotType, boolean occupied, String currentPlate) {
        this.spotId = spotId;
        this.floorNumber = floorNumber;
        this.rowNumber = rowNumber;
        this.spotNumber = spotNumber;
        this.spotType = spotType;
        this.occupied = occupied;
        this.currentPlate = currentPlate;
    }

    public String getSpotId() {
        return spotId;
    }

    public void setSpotId(String spotId) {
        this.spotId = spotId;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public int getRowNumber() {
        return rowNumber;
    }

    public void setRowNumber(int rowNumber) {
        this.rowNumber = rowNumber;
    }

    public int getSpotNumber() {
        return spotNumber;
    }

    public void setSpotNumber(int spotNumber) {
        this.spotNumber = spotNumber;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public void setSpotType(SpotType spotType) {
        this.spotType = spotType;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }

    public String getCurrentPlate() {
        return currentPlate;
    }

    public void setCurrentPlate(String currentPlate) {
        this.currentPlate = currentPlate;
    }
}
