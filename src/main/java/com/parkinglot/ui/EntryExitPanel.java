package com.parkinglot.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.ParkingTicket;
import com.parkinglot.model.PaymentMethod;
import com.parkinglot.model.Receipt;
import com.parkinglot.model.SpotType;
import com.parkinglot.model.VehicleType;
import com.parkinglot.observer.ParkingEvent;
import com.parkinglot.observer.ParkingObserver;
import com.parkinglot.service.FeeCalculator;
import com.parkinglot.service.ParkingLotManager;

public class EntryExitPanel extends JPanel implements ParkingObserver {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ParkingLotManager manager = ParkingLotManager.getInstance();

    // Entry fields
    private JTextField entryPlateField;
    private JComboBox<VehicleType> vehicleTypeCombo;
    private JCheckBox handicappedCardCheck;

    // Exit fields
    private JTextField exitPlateField;
    private JTextArea exitInfoArea;
    private JComboBox<PaymentMethod> paymentMethodCombo;
    private JTextField amountPaidField;
    private JButton processPaymentBtn;
    private ParkingTicket currentExitTicket;

    public EntryExitPanel() {
        setLayout(new GridLayout(1, 2, 10, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createEntryPanel());
        add(createExitPanel());
    }

    private JPanel createEntryPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder("Vehicle Entry"));

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("License Plate:"), gbc);
        gbc.gridx = 1;
        entryPlateField = new JTextField(15);
        form.add(entryPlateField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Vehicle Type:"), gbc);
        gbc.gridx = 1;
        vehicleTypeCombo = new JComboBox<>(VehicleType.values());
        form.add(vehicleTypeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        handicappedCardCheck = new JCheckBox("Has Handicapped Card");
        handicappedCardCheck.setEnabled(false);
        form.add(handicappedCardCheck, gbc);

        vehicleTypeCombo.addActionListener(e -> {
            VehicleType selected = (VehicleType) vehicleTypeCombo.getSelectedItem();
            handicappedCardCheck.setEnabled(selected == VehicleType.HANDICAPPED);
            if (selected == VehicleType.HANDICAPPED) {
                handicappedCardCheck.setSelected(true);
            } else {
                handicappedCardCheck.setSelected(false);
            }
        });

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton findSpotsBtn = new JButton("Find Available Spots");
        findSpotsBtn.addActionListener(e -> showSpotSelection());
        form.add(findSpotsBtn, gbc);

        panel.add(form, BorderLayout.NORTH);
        return panel;
    }

    private void showSpotSelection() {
        String plate = entryPlateField.getText().trim();
        if (plate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a license plate number.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        VehicleType type = (VehicleType) vehicleTypeCombo.getSelectedItem();
        boolean hasCard = handicappedCardCheck.isSelected();

        List<ParkingSpot> available = manager.getAvailableSpots(type);
        if (available.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available spots for this vehicle type.",
                    "No Spots", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Show spot selection dialog
        String[] columns = {"Spot ID", "Floor", "Row", "Spot", "Type", "Rate (RM/hr)"};
        Object[][] data = new Object[available.size()][6];
        for (int i = 0; i < available.size(); i++) {
            ParkingSpot s = available.get(i);
            double rate = s.getSpotType().getHourlyRate();
            if (hasCard && s.getSpotType() == SpotType.HANDICAPPED) {
                rate = 0.0;
            } else if (hasCard) {
                rate = 2.0;
            }
            data[i] = new Object[]{s.getSpotId(), s.getFloorNumber(), s.getRowNumber(),
                    s.getSpotNumber(), s.getSpotType(), String.format("%.2f", rate)};
        }

        JTable table = new JTable(new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(500, 300));

        int result = JOptionPane.showConfirmDialog(this, scrollPane,
                "Select a Parking Spot", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION && table.getSelectedRow() >= 0) {
            String spotId = (String) table.getValueAt(table.getSelectedRow(), 0);
            try {
                ParkingTicket ticket = manager.enterVehicle(plate, type, hasCard, spotId);
                String ticketInfo = String.format(
                        "Vehicle Parked Successfully!\n\n" +
                        "Ticket ID: %s\n" +
                        "License Plate: %s\n" +
                        "Spot: %s\n" +
                        "Entry Time: %s\n",
                        ticket.getTicketId(), ticket.getLicensePlate(),
                        ticket.getSpotId(), ticket.getEntryTime().format(FMT));
                JOptionPane.showMessageDialog(this, ticketInfo,
                        "Parking Ticket", JOptionPane.INFORMATION_MESSAGE);
                entryPlateField.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createExitPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder("Vehicle Exit"));

        // Lookup form
        JPanel lookupPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lookupPanel.add(new JLabel("License Plate:"));
        exitPlateField = new JTextField(15);
        lookupPanel.add(exitPlateField);
        JButton lookupBtn = new JButton("Look Up");
        lookupBtn.addActionListener(e -> lookupVehicle());
        lookupPanel.add(lookupBtn);

        // Info display
        exitInfoArea = new JTextArea(12, 30);
        exitInfoArea.setEditable(false);
        exitInfoArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        // Payment form
        JPanel paymentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        paymentPanel.add(new JLabel("Payment Method:"));
        paymentMethodCombo = new JComboBox<>(PaymentMethod.values());
        paymentPanel.add(paymentMethodCombo);
        paymentPanel.add(new JLabel("Amount (RM):"));
        amountPaidField = new JTextField(10);
        paymentPanel.add(amountPaidField);
        processPaymentBtn = new JButton("Process Payment");
        processPaymentBtn.setEnabled(false);
        processPaymentBtn.addActionListener(e -> processPayment());
        paymentPanel.add(processPaymentBtn);

        paymentMethodCombo.addActionListener(e -> {
            amountPaidField.setEnabled(paymentMethodCombo.getSelectedItem() == PaymentMethod.CASH);
            if (paymentMethodCombo.getSelectedItem() == PaymentMethod.CARD) {
                amountPaidField.setText("");
            }
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(lookupPanel, BorderLayout.NORTH);
        topPanel.add(new JScrollPane(exitInfoArea), BorderLayout.CENTER);

        panel.add(topPanel, BorderLayout.CENTER);
        panel.add(paymentPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void lookupVehicle() {
        String plate = exitPlateField.getText().trim();
        if (plate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a license plate number.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        currentExitTicket = manager.lookupVehicle(plate);
        if (currentExitTicket == null) {
            exitInfoArea.setText("No active parking session found for: " + plate.toUpperCase());
            processPaymentBtn.setEnabled(false);
            return;
        }

        // Calculate estimated fee
        ParkingLotManager mgr = ParkingLotManager.getInstance();
        List<ParkingSpot> allSpots = mgr.getAllSpots();
        ParkingSpot spot = allSpots.stream()
                .filter(s -> s.getSpotId().equals(currentExitTicket.getSpotId()))
                .findFirst().orElse(null);

        LocalDateTime now = LocalDateTime.now();
        int hours = manager.calculateDuration(currentExitTicket.getEntryTime(), now);

        double fee = 0;
        String spotTypeName = "N/A";
        if (spot != null) {
            fee = FeeCalculator.calculateFee(hours, spot.getSpotType(), currentExitTicket.isHasHandicappedCard());
            spotTypeName = spot.getSpotType().name();
        }

        // Check for reserved violation fine (created at entry, applies to all vehicles)
        double reservedFine = 0;
        if (spot != null && spot.getSpotType() == com.parkinglot.model.SpotType.RESERVED) {
            reservedFine = 50.0;
        }

        // Check potential overstay fine
        double potentialFine = 0;
        if (hours > 24) {
            potentialFine = estimateOverstayFine(hours);
        }

        double total = fee + potentialFine + reservedFine;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("License Plate : %s\n", currentExitTicket.getLicensePlate()));
        sb.append(String.format("Vehicle Type  : %s\n", currentExitTicket.getVehicleType()));
        sb.append(String.format("Spot          : %s (%s)\n", currentExitTicket.getSpotId(), spotTypeName));
        sb.append(String.format("Entry Time    : %s\n", currentExitTicket.getEntryTime().format(FMT)));
        sb.append(String.format("Current Time  : %s\n", now.format(FMT)));
        sb.append(String.format("Duration      : %d %s\n", hours, manager.getDurationUnitLabel()));
        sb.append("----------------------------------\n");
        sb.append(String.format("Parking Fee   : RM %.2f\n", fee));
        if (reservedFine > 0) {
            sb.append(String.format("Reserved Fine : RM %.2f\n", reservedFine));
        }
        if (potentialFine > 0) {
            sb.append(String.format("Overstay Fine : RM %.2f (Scheme %s)\n",
                    potentialFine, mgr.getCurrentFineScheme().name()));
        }
        sb.append("==================================\n");
        sb.append(String.format("TOTAL DUE     : RM %.2f\n", total));

        exitInfoArea.setText(sb.toString());
        processPaymentBtn.setEnabled(true);
    }

    private double estimateOverstayFine(int hours) {
        com.parkinglot.model.Fine fine = com.parkinglot.service.FineCalculator.checkOverstayFine(
                "EST", "EST", hours, manager.getCurrentFineScheme());
        return fine != null ? fine.getFineAmount() : 0;
    }

    private void processPayment() {
        if (currentExitTicket == null) return;

        PaymentMethod method = (PaymentMethod) paymentMethodCombo.getSelectedItem();
        double amountPaid = 0;

        if (method == PaymentMethod.CASH) {
            String amtText = amountPaidField.getText().trim();
            if (amtText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter the payment amount.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                amountPaid = Double.parseDouble(amtText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount. Please enter a number.",
                        "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            Receipt receipt = manager.exitVehicle(currentExitTicket.getLicensePlate(), method, amountPaid);
            JTextArea receiptArea = new JTextArea(receipt.toString());
            receiptArea.setEditable(false);
            receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            JScrollPane scrollPane = new JScrollPane(receiptArea);
            scrollPane.setPreferredSize(new Dimension(450, 400));
            JOptionPane.showMessageDialog(this, scrollPane, "Exit Receipt", JOptionPane.INFORMATION_MESSAGE);

            // Reset exit form
            exitPlateField.setText("");
            exitInfoArea.setText("");
            amountPaidField.setText("");
            processPaymentBtn.setEnabled(false);
            currentExitTicket = null;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Payment Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onParkingEvent(ParkingEvent event) {
        // No auto-refresh needed for entry/exit panel
    }
}
