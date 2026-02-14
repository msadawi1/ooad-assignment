package com.parkinglot.model;

import java.util.List;

public class SUVTruck extends Vehicle {

    public SUVTruck(String licensePlate) {
        super(licensePlate, VehicleType.SUV_TRUCK, false);
    }

    @Override
    public List<SpotType> getAllowedSpotTypes() {
        return List.of(SpotType.REGULAR, SpotType.RESERVED);
    }
}
