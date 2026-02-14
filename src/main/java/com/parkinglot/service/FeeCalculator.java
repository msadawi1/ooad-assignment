package com.parkinglot.service;

import com.parkinglot.model.SpotType;

public class FeeCalculator {

    /**
     * Calculate parking fee based on spot type, duration, and handicapped status.
     * - Handicapped card holder in HANDICAPPED spot: FREE (RM 0)
     * - Handicapped card holder in other spots: RM 2/hr discount on the rate
     */
    public static double calculateFee(int durationHours, SpotType spotType, boolean hasHandicappedCard) {
        double rate = spotType.getHourlyRate();

        if (hasHandicappedCard && spotType == SpotType.HANDICAPPED) {
            return 0.0;
        }

        if (hasHandicappedCard) {
            rate = 2.0;
        }

        return rate * durationHours;
    }
}
