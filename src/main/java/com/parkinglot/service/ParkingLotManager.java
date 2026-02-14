package com.parkinglot.service;

import com.parkinglot.dao.*;
import com.parkinglot.model.*;
import com.parkinglot.observer.*;

import javax.swing.SwingUtilities;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Central manager for the parking lot system (Singleton + Observable).
 * All operations route through here and all UI panels observe it.
 */
public class ParkingLotManager {
    private static ParkingLotManager instance;
    private final List<ParkingObserver> observers = new ArrayList<>();
    private FineScheme currentFineScheme;
    // When true, rates are calculated per second instead of per hour (for testing)
    private boolean testMode = false;

    private final ParkingSpotDAO spotDAO = new ParkingSpotDAO();
    private final TicketDAO ticketDAO = new TicketDAO();
    private final FineDAO fineDAO = new FineDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    private ParkingLotManager() {
        // Initialize database
        DatabaseManager.getInstance();

        // Load fine scheme from config
        String scheme = paymentDAO.getConfigValue("fine_scheme");
        currentFineScheme = (scheme != null) ? FineScheme.valueOf(scheme) : FineScheme.A;
    }

    public static synchronized ParkingLotManager getInstance() {
        if (instance == null) {
            instance = new ParkingLotManager();
        }
        return instance;
    }

    // ========== Observer Pattern Methods ==========

    public void addObserver(ParkingObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(ParkingObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(ParkingEvent event) {
        for (ParkingObserver observer : observers) {
            SwingUtilities.invokeLater(() -> observer.onParkingEvent(event));
        }
    }

    // ========== Entry Operations ==========

    public List<ParkingSpot> getAvailableSpots(VehicleType vehicleType) {
        Vehicle vehicle = createVehicle("TEMP", vehicleType);
        return spotDAO.getAvailableSpotsByTypes(vehicle.getAllowedSpotTypes());
    }

    public ParkingTicket enterVehicle(String licensePlate, VehicleType vehicleType,
                                       boolean hasHandicappedCard, String spotId) {
        licensePlate = licensePlate.toUpperCase().trim();

        // Check if vehicle is already parked
        ParkingTicket existing = ticketDAO.findActiveByPlate(licensePlate);
        if (existing != null) {
            throw new IllegalStateException("Vehicle " + licensePlate + " is already parked at spot " + existing.getSpotId());
        }

        // Verify spot is available
        ParkingSpot spot = spotDAO.getSpotById(spotId);
        if (spot == null) {
            throw new IllegalArgumentException("Spot " + spotId + " does not exist.");
        }
        if (spot.isOccupied()) {
            throw new IllegalStateException("Spot " + spotId + " is already occupied.");
        }

        // Verify vehicle type is compatible with spot type
        Vehicle vehicle = createVehicle(licensePlate, vehicleType);
        if (!vehicle.getAllowedSpotTypes().contains(spot.getSpotType())) {
            throw new IllegalArgumentException("Vehicle type " + vehicleType + " cannot park in " + spot.getSpotType() + " spot.");
        }

        // Create ticket
        String ticketId = "T-" + licensePlate + "-" + System.currentTimeMillis();
        LocalDateTime entryTime = LocalDateTime.now();
        ParkingTicket ticket = new ParkingTicket(ticketId, licensePlate, vehicleType,
                spotId, entryTime, hasHandicappedCard);

        // Update database
        spotDAO.markOccupied(spotId, licensePlate);
        ticketDAO.insert(ticket);

        // Issue reserved violation fine for any vehicle parking in reserved spot
        if (spot.getSpotType() == SpotType.RESERVED) {
            Fine reservedFine = FineCalculator.checkReservedViolationFine(
                    licensePlate, ticketId, currentFineScheme);
            fineDAO.insert(reservedFine);
        }

        // Notify observers
        notifyObservers(new ParkingEvent(ParkingEventType.SPOT_OCCUPIED, ticket));

        return ticket;
    }

    // ========== Exit Operations ==========

    public ParkingTicket lookupVehicle(String licensePlate) {
        return ticketDAO.findActiveByPlate(licensePlate.toUpperCase().trim());
    }

    public Receipt exitVehicle(String licensePlate, PaymentMethod paymentMethod, double amountPaid) {
        licensePlate = licensePlate.toUpperCase().trim();

        // Find active ticket
        ParkingTicket ticket = ticketDAO.findActiveByPlate(licensePlate);
        if (ticket == null) {
            throw new IllegalArgumentException("No active parking session found for " + licensePlate);
        }

        // Calculate duration
        LocalDateTime exitTime = LocalDateTime.now();
        ticket.setExitTime(exitTime);
        int durationHours = calculateDuration(ticket.getEntryTime(), exitTime);
        ticket.setDurationHours(durationHours);

        // Get spot info
        ParkingSpot spot = spotDAO.getSpotById(ticket.getSpotId());

        // Calculate parking fee
        double parkingFee = FeeCalculator.calculateFee(durationHours, spot.getSpotType(),
                ticket.isHasHandicappedCard());

        // Check if an overstay fine already exists for this ticket (created by detectAndCreateOverstayFines)
        List<Fine> existingTicketFines = fineDAO.findByTicketId(ticket.getTicketId());
        boolean hasOverstayFine = existingTicketFines.stream()
                .anyMatch(f -> "OVERSTAY".equals(f.getFineType()));

        // If no existing fine but vehicle overstayed, create one now
        if (!hasOverstayFine && durationHours > 24) {
            Fine overstayFine = FineCalculator.checkOverstayFine(licensePlate, ticket.getTicketId(),
                    durationHours, currentFineScheme);
            if (overstayFine != null) {
                fineDAO.insert(overstayFine);
            }
        }

        // Collect all unpaid fines for this plate (includes overstay fines from this
        // ticket and any unpaid fines from previous visits)
        List<Fine> allUnpaidFines = fineDAO.findUnpaidByPlate(licensePlate);

        double fineTotal = allUnpaidFines.stream().mapToDouble(Fine::getFineAmount).sum();
        double totalAmount = parkingFee + fineTotal;

        // Validate payment
        if (paymentMethod == PaymentMethod.CARD) {
            amountPaid = totalAmount;
        }
        if (amountPaid < totalAmount) {
            throw new IllegalArgumentException(
                    String.format("Insufficient payment. Total: RM %.2f, Paid: RM %.2f", totalAmount, amountPaid));
        }

        double changeAmount = amountPaid - totalAmount;

        // Update database
        ticketDAO.updateExit(ticket);
        spotDAO.markAvailable(ticket.getSpotId());

        // Mark all unpaid fines as paid
        for (Fine fine : allUnpaidFines) {
            fineDAO.markPaid(fine.getFineId());
        }

        // Record payment
        paymentDAO.insertPayment(ticket.getTicketId(), parkingFee, fineTotal,
                totalAmount, amountPaid, changeAmount, paymentMethod.name());

        // Build receipt
        Receipt receipt = new Receipt();
        receipt.setTicketId(ticket.getTicketId());
        receipt.setLicensePlate(licensePlate);
        receipt.setSpotId(ticket.getSpotId());
        receipt.setSpotType(spot.getSpotType());
        receipt.setEntryTime(ticket.getEntryTime());
        receipt.setExitTime(exitTime);
        receipt.setDurationHours(durationHours);
        receipt.setHourlyRate(spot.getSpotType().getHourlyRate());
        receipt.setParkingFee(parkingFee);
        receipt.setFines(allUnpaidFines);
        receipt.setFineTotal(fineTotal);
        receipt.setTotalAmount(totalAmount);
        receipt.setAmountPaid(amountPaid);
        receipt.setChangeAmount(changeAmount);
        receipt.setPaymentMethod(paymentMethod);

        // Notify observers
        notifyObservers(new ParkingEvent(ParkingEventType.SPOT_VACATED, receipt));
        notifyObservers(new ParkingEvent(ParkingEventType.PAYMENT_MADE, receipt));

        return receipt;
    }

    // ========== Admin Operations ==========

    /**
     * Scans all currently parked vehicles and creates unpaid fine records
     * for any that have overstayed (>24 units). Skips tickets that already
     * have an overstay fine to avoid duplicates.
     */
    public void detectAndCreateOverstayFines() {
        List<ParkingTicket> activeTickets = ticketDAO.findAllActive();
        LocalDateTime now = LocalDateTime.now();
        for (ParkingTicket ticket : activeTickets) {
            int duration = calculateDuration(ticket.getEntryTime(), now);
            if (duration > 24) {
                List<Fine> existingFines = fineDAO.findByTicketId(ticket.getTicketId());
                boolean hasOverstayFine = existingFines.stream()
                        .anyMatch(f -> "OVERSTAY".equals(f.getFineType()));
                if (!hasOverstayFine) {
                    Fine fine = FineCalculator.checkOverstayFine(
                            ticket.getLicensePlate(), ticket.getTicketId(),
                            duration, currentFineScheme);
                    if (fine != null) {
                        fineDAO.insert(fine);
                    }
                }
            }
        }
    }

    public FineScheme getCurrentFineScheme() {
        return currentFineScheme;
    }

    public void setFineScheme(FineScheme scheme) {
        this.currentFineScheme = scheme;
        paymentDAO.setConfigValue("fine_scheme", scheme.name());
        notifyObservers(new ParkingEvent(ParkingEventType.FINE_SCHEME_CHANGED, scheme));
    }

    // ========== Report / Query Operations ==========

    public List<ParkingSpot> getAllSpots() {
        return spotDAO.getAllSpots();
    }

    public List<ParkingSpot> getSpotsByFloor(int floor) {
        return spotDAO.getSpotsByFloor(floor);
    }

    public List<ParkingTicket> getActiveTickets() {
        return ticketDAO.findAllActive();
    }

    public List<Fine> getUnpaidFines() {
        return fineDAO.findAllUnpaid();
    }

    public List<Fine> getAllFines() {
        return fineDAO.findAll();
    }

    public double getTotalRevenue() {
        return paymentDAO.getTotalRevenue();
    }

    public double getTotalParkingFees() {
        return paymentDAO.getTotalParkingFees();
    }

    public double getTotalFinesCollected() {
        return paymentDAO.getTotalFinesCollected();
    }

    public int[] getOccupancyByFloor(int floor) {
        return spotDAO.getOccupancyByFloor(floor);
    }

    // ========== Test Mode ==========

    public boolean isTestMode() {
        return testMode;
    }

    public void setTestMode(boolean testMode) {
        this.testMode = testMode;
    }

    /**
     * Calculate parking duration units between entry and exit.
     * In normal mode: returns hours (ceiling-rounded).
     * In test mode: returns seconds (ceiling-rounded), so each second = 1 billing unit.
     */
    public int calculateDuration(LocalDateTime entry, LocalDateTime exit) {
        if (testMode) {
            long seconds = ChronoUnit.SECONDS.between(entry, exit);
            return Math.max(1, (int) seconds);
        } else {
            long minutes = ChronoUnit.MINUTES.between(entry, exit);
            int hours = (int) Math.ceil(minutes / 60.0);
            return Math.max(1, hours);
        }
    }

    /**
     * Returns the label for the duration unit ("hour(s)" or "second(s)" in test mode).
     */
    public String getDurationUnitLabel() {
        return testMode ? "second(s)" : "hour(s)";
    }

    // ========== Helper ==========

    private Vehicle createVehicle(String plate, VehicleType type) {
        switch (type) {
            case MOTORCYCLE: return new Motorcycle(plate);
            case CAR: return new Car(plate);
            case SUV_TRUCK: return new SUVTruck(plate);
            case HANDICAPPED: return new HandicappedVehicle(plate);
            default: throw new IllegalArgumentException("Unknown vehicle type: " + type);
        }
    }
}
