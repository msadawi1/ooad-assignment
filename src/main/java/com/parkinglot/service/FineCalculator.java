package com.parkinglot.service;

import com.parkinglot.model.Fine;

public class FineCalculator {

    /**
     * Check if a fine should be applied for overstaying (>24 hours)
     * and calculate the fine amount based on the active scheme.
     */
    public static Fine checkOverstayFine(String licensePlate, String ticketId,
                                          int durationHours, FineScheme scheme) {
        if (durationHours <= 24) {
            return null;
        }

        double fineAmount = calculateOverstayFine(durationHours, scheme);
        return new Fine(licensePlate, ticketId, "OVERSTAY", fineAmount, scheme.name());
    }

    /**
     * Calculate overstay fine based on scheme.
     * Option A: Fixed RM 50
     * Option B: Progressive (first 24h overstay: RM 50, 24-48h: +RM 100, 48-72h: +RM 150, >72h: +RM 200)
     * Option C: Hourly RM 20 per hour overstaying
     */
    private static double calculateOverstayFine(int durationHours, FineScheme scheme) {
        int overstayHours = durationHours - 24;

        switch (scheme) {
            case A:
                return 50.0;

            case B:
                double total = 50.0;
                if (durationHours > 48) {
                    total += 100.0;
                }
                if (durationHours > 72) {
                    total += 150.0;
                }
                if (durationHours > 96) {
                    total += 200.0;
                }
                return total;

            case C:
                return overstayHours * 20.0;

            default:
                return 50.0;
        }
    }

    /**
     * Create a fine for parking in a reserved spot without reservation.
     */
    public static Fine checkReservedViolationFine(String licensePlate, String ticketId,
                                                   FineScheme scheme) {
        // Fixed RM 50 fine for reserved spot violation regardless of scheme
        return new Fine(licensePlate, ticketId, "RESERVED_VIOLATION", 50.0, scheme.name());
    }
}
