package com.parkinglot.model;

import java.util.List;

public class Motorcycle extends Vehicle {

    public Motorcycle(String licensePlate) {
        super(licensePlate, VehicleType.MOTORCYCLE, false);
    }

    @Override
    public List<SpotType> getAllowedSpotTypes() {
        return List.of(SpotType.COMPACT, SpotType.RESERVED);
    }
}
