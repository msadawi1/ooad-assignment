package com.parkinglot.ui;

import com.parkinglot.model.*;
import com.parkinglot.observer.*;
import com.parkinglot.service.ParkingLotManager;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportPanel extends JPanel implements ParkingObserver {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ParkingLotManager manager = ParkingLotManager.getInstance();

    private DefaultTableModel currentVehiclesModel;
    private JLabel revenueFeesLabel;
    private JLabel revenueFinesLabel;
    private JLabel revenueTotalLabel;
    private DefaultTableModel occupancyModel;
    private DefaultTableModel outstandingFinesModel;
    private DefaultTableModel allFinesModel;
    private JLabel outstandingTotalLabel;

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Current Vehicles", createCurrentVehiclesTab());
        tabs.addTab("Revenue", createRevenueTab());
        tabs.addTab("Occupancy", createOccupancyTab());
        tabs.addTab("Fine Report", createFineReportTab());

        add(tabs, BorderLayout.CENTER);

        // Refresh button
        JButton refreshBtn = new JButton("Refresh All Reports");
        refreshBtn.addActionListener(e -> refreshData());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel createCurrentVehiclesTab() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"License Plate", "Vehicle Type", "Spot ID", "Spot Type", "Entry Time", "Duration"};
        currentVehiclesModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(currentVehiclesModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRevenueTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Total Parking Fees Collected:"), gbc);
        gbc.gridx = 1;
        revenueFeesLabel = new JLabel("RM 0.00");
        revenueFeesLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        panel.add(revenueFeesLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Total Fines Collected:"), gbc);
        gbc.gridx = 1;
        revenueFinesLabel = new JLabel("RM 0.00");
        revenueFinesLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        panel.add(revenueFinesLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Total Revenue:"), gbc);
        gbc.gridx = 1;
        revenueTotalLabel = new JLabel("RM 0.00");
        revenueTotalLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        revenueTotalLabel.setForeground(new Color(0, 128, 0));
        panel.add(revenueTotalLabel, gbc);

        return panel;
    }

    private JPanel createOccupancyTab() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Floor", "Occupied", "Total", "Occupancy %"};
        occupancyModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(occupancyModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createFineReportTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // Top: Outstanding (unpaid) fines
        JPanel outstandingPanel = new JPanel(new BorderLayout());
        outstandingPanel.setBorder(new TitledBorder("Outstanding Fines (Unpaid)"));

        String[] outCols = {"License Plate", "Ticket ID", "Fine Type", "Amount (RM)", "Scheme", "Date"};
        outstandingFinesModel = new DefaultTableModel(outCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable outTable = new JTable(outstandingFinesModel);
        outstandingPanel.add(new JScrollPane(outTable), BorderLayout.CENTER);

        outstandingTotalLabel = new JLabel("Outstanding Total: RM 0.00");
        outstandingTotalLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        outstandingTotalLabel.setForeground(new Color(200, 0, 0));
        outstandingTotalLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        outstandingPanel.add(outstandingTotalLabel, BorderLayout.SOUTH);

        // Bottom: All fines history
        JPanel allPanel = new JPanel(new BorderLayout());
        allPanel.setBorder(new TitledBorder("All Fines History"));

        String[] allCols = {"License Plate", "Ticket ID", "Fine Type", "Amount (RM)", "Scheme", "Status", "Date"};
        allFinesModel = new DefaultTableModel(allCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable allTable = new JTable(allFinesModel);
        allPanel.add(new JScrollPane(allTable), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, outstandingPanel, allPanel);
        splitPane.setResizeWeight(0.5);
        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    public void refreshData() {
        // Detect overstay fines for currently parked vehicles
        manager.detectAndCreateOverstayFines();

        refreshCurrentVehicles();
        refreshRevenue();
        refreshOccupancy();
        refreshFineReport();
    }

    private void refreshCurrentVehicles() {
        currentVehiclesModel.setRowCount(0);
        List<ParkingTicket> tickets = manager.getActiveTickets();
        List<ParkingSpot> allSpots = manager.getAllSpots();
        LocalDateTime now = LocalDateTime.now();
        String unitLabel = manager.getDurationUnitLabel();

        for (ParkingTicket t : tickets) {
            int dur = manager.calculateDuration(t.getEntryTime(), now);

            String spotType = allSpots.stream()
                    .filter(s -> s.getSpotId().equals(t.getSpotId()))
                    .map(s -> s.getSpotType().name())
                    .findFirst().orElse("N/A");

            currentVehiclesModel.addRow(new Object[]{
                    t.getLicensePlate(), t.getVehicleType(),
                    t.getSpotId(), spotType,
                    t.getEntryTime().format(FMT),
                    dur + " " + unitLabel
            });
        }
    }

    private void refreshRevenue() {
        revenueFeesLabel.setText(String.format("RM %.2f", manager.getTotalParkingFees()));
        revenueFinesLabel.setText(String.format("RM %.2f", manager.getTotalFinesCollected()));
        revenueTotalLabel.setText(String.format("RM %.2f", manager.getTotalRevenue()));
    }

    private void refreshOccupancy() {
        occupancyModel.setRowCount(0);
        int grandOccupied = 0, grandTotal = 0;
        for (int f = 1; f <= 5; f++) {
            int[] occ = manager.getOccupancyByFloor(f);
            double pct = occ[1] > 0 ? (occ[0] * 100.0 / occ[1]) : 0;
            occupancyModel.addRow(new Object[]{
                    "Floor " + f, occ[0], occ[1], String.format("%.1f%%", pct)
            });
            grandOccupied += occ[0];
            grandTotal += occ[1];
        }
        double grandPct = grandTotal > 0 ? (grandOccupied * 100.0 / grandTotal) : 0;
        occupancyModel.addRow(new Object[]{
                "TOTAL", grandOccupied, grandTotal, String.format("%.1f%%", grandPct)
        });
    }

    private void refreshFineReport() {
        // Outstanding (unpaid) fines
        outstandingFinesModel.setRowCount(0);
        List<Fine> unpaidFines = manager.getUnpaidFines();
        double outstandingTotal = 0;
        for (Fine f : unpaidFines) {
            outstandingFinesModel.addRow(new Object[]{
                    f.getLicensePlate(), f.getTicketId(), f.getFineType(),
                    String.format("%.2f", f.getFineAmount()), f.getFineScheme(),
                    f.getCreatedAt().format(FMT)
            });
            outstandingTotal += f.getFineAmount();
        }
        outstandingTotalLabel.setText(String.format("Outstanding Total: RM %.2f (%d fine(s))",
                outstandingTotal, unpaidFines.size()));

        // All fines history
        allFinesModel.setRowCount(0);
        List<Fine> allFines = manager.getAllFines();
        for (Fine f : allFines) {
            allFinesModel.addRow(new Object[]{
                    f.getLicensePlate(), f.getTicketId(), f.getFineType(),
                    String.format("%.2f", f.getFineAmount()), f.getFineScheme(),
                    f.isPaid() ? "Paid" : "UNPAID",
                    f.getCreatedAt().format(FMT)
            });
        }
    }

    @Override
    public void onParkingEvent(ParkingEvent event) {
        refreshData();
    }
}
