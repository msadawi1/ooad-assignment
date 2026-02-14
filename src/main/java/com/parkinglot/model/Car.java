package com.parkinglot.model;

import java.util.List;

public class Car extends Vehicle {

    public Car(String licensePlate) {
        super(licensePlate, VehicleType.CAR, false);
    }

    @Override
    public List<SpotType> getAllowedSpotTypes() {
        return List.of(SpotType.COMPACT, SpotType.REGULAR, SpotType.RESERVED);
    }
}
