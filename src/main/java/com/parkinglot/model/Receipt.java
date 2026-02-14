package com.parkinglot.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Receipt {
    private String ticketId;
    private String licensePlate;
    private String spotId;
    private SpotType spotType;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private int durationHours;
    private double hourlyRate;
    private double parkingFee;
    private List<Fine> fines;
    private double fineTotal;
    private double totalAmount;
    private double amountPaid;
    private double changeAmount;
    private PaymentMethod paymentMethod;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String getTicketId() { return ticketId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }
    public String getSpotId() { return spotId; }
    public void setSpotId(String spotId) { this.spotId = spotId; }
    public SpotType getSpotType() { return spotType; }
    public void setSpotType(SpotType spotType) { this.spotType = spotType; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }
    public LocalDateTime getExitTime() { return exitTime; }
    public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }
    public int getDurationHours() { return durationHours; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
    public double getParkingFee() { return parkingFee; }
    public void setParkingFee(double parkingFee) { this.parkingFee = parkingFee; }
    public List<Fine> getFines() { return fines; }
    public void setFines(List<Fine> fines) { this.fines = fines; }
    public double getFineTotal() { return fineTotal; }
    public void setFineTotal(double fineTotal) { this.fineTotal = fineTotal; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }
    public double getChangeAmount() { return changeAmount; }
    public void setChangeAmount(double changeAmount) { this.changeAmount = changeAmount; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== EXIT RECEIPT ==========\n");
        sb.append(String.format("Ticket ID    : %s\n", ticketId));
        sb.append(String.format("License Plate: %s\n", licensePlate));
        sb.append(String.format("Spot         : %s (%s)\n", spotId, spotType));
        sb.append(String.format("Entry Time   : %s\n", entryTime.format(FMT)));
        sb.append(String.format("Exit Time    : %s\n", exitTime.format(FMT)));
        sb.append(String.format("Duration     : %d hour(s)\n", durationHours));
        sb.append("----------------------------------\n");
        sb.append(String.format("Hourly Rate  : RM %.2f\n", hourlyRate));
        sb.append(String.format("Parking Fee  : RM %.2f (%d hrs x RM %.2f)\n",
                parkingFee, durationHours, hourlyRate));
        if (fines != null && !fines.isEmpty()) {
            sb.append("----------------------------------\n");
            sb.append("Fines:\n");
            for (Fine fine : fines) {
                sb.append(String.format("  - %s: RM %.2f (Scheme %s)\n",
                        fine.getFineType(), fine.getFineAmount(), fine.getFineScheme()));
            }
            sb.append(String.format("Fine Total   : RM %.2f\n", fineTotal));
        }
        sb.append("==================================\n");
        sb.append(String.format("TOTAL AMOUNT : RM %.2f\n", totalAmount));
        sb.append(String.format("Amount Paid  : RM %.2f\n", amountPaid));
        sb.append(String.format("Change       : RM %.2f\n", changeAmount));
        sb.append(String.format("Payment      : %s\n", paymentMethod));
        sb.append("==================================\n");
        return sb.toString();
    }
}
