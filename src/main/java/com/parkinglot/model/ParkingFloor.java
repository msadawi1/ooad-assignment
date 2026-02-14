package com.parkinglot.model;

import java.util.ArrayList;
import java.util.List;

public class ParkingFloor {
    private int floorNumber;
    private List<ParkingSpot> spots;

    public ParkingFloor(int floorNumber) {
        this.floorNumber = floorNumber;
        this.spots = new ArrayList<>();
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public void setFloorNumber(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public List<ParkingSpot> getSpots() {
        return spots;
    }

    public void setSpots(List<ParkingSpot> spots) {
        this.spots = spots;
    }

    public void addSpot(ParkingSpot spot) {
        this.spots.add(spot);
    }

    public int getOccupiedCount() {
        return (int) spots.stream().filter(ParkingSpot::isOccupied).count();
    }

    public int getTotalCount() {
        return spots.size();
    }
}
