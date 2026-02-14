package com.parkinglot.model;

import java.util.List;

public class HandicappedVehicle extends Vehicle {

    public HandicappedVehicle(String licensePlate) {
        super(licensePlate, VehicleType.HANDICAPPED, true);
    }

    @Override
    public List<SpotType> getAllowedSpotTypes() {
        return List.of(SpotType.COMPACT, SpotType.REGULAR, SpotType.HANDICAPPED, SpotType.RESERVED);
    }
}
