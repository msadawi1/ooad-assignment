package com.parkinglot.ui;

import com.parkinglot.model.*;
import com.parkinglot.observer.*;
import com.parkinglot.service.FineScheme;
import com.parkinglot.service.ParkingLotManager;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminPanel extends JPanel implements ParkingObserver {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ParkingLotManager manager = ParkingLotManager.getInstance();

    private JComboBox<Integer> floorCombo;
    private JPanel floorMapPanel;
    private JLabel occupancyLabel;
    private JLabel revenueLabel;
    private JComboBox<FineScheme> fineSchemeCombo;
    private DefaultTableModel parkedVehiclesModel;
    private DefaultTableModel finesModel;

    public AdminPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: floor selector + stats + fine scheme + refresh
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controlsPanel.add(new JLabel("Floor:"));
        floorCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        floorCombo.addActionListener(e -> refreshFloorMap());
        controlsPanel.add(floorCombo);

        controlsPanel.add(Box.createHorizontalStrut(20));
        occupancyLabel = new JLabel("Occupancy: -");
        occupancyLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        controlsPanel.add(occupancyLabel);

        controlsPanel.add(Box.createHorizontalStrut(20));
        revenueLabel = new JLabel("Total Revenue: RM 0.00");
        revenueLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        controlsPanel.add(revenueLabel);

        controlsPanel.add(Box.createHorizontalStrut(20));
        controlsPanel.add(new JLabel("Fine Scheme:"));
        fineSchemeCombo = new JComboBox<>(FineScheme.values());
        fineSchemeCombo.setSelectedItem(manager.getCurrentFineScheme());
        controlsPanel.add(fineSchemeCombo);
        JButton setSchemeBtn = new JButton("Set");
        setSchemeBtn.addActionListener(e -> {
            FineScheme selected = (FineScheme) fineSchemeCombo.getSelectedItem();
            manager.setFineScheme(selected);
            JOptionPane.showMessageDialog(this,
                    "Fine scheme changed to: " + selected.toString() +
                    "\nThis will apply to future exits.",
                    "Fine Scheme Updated", JOptionPane.INFORMATION_MESSAGE);
        });
        controlsPanel.add(setSchemeBtn);

        controlsPanel.add(Box.createHorizontalStrut(20));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshData());
        controlsPanel.add(refreshBtn);

        topPanel.add(controlsPanel, BorderLayout.NORTH);

        // Floor map
        floorMapPanel = new JPanel(new GridLayout(4, 5, 3, 3));
        floorMapPanel.setBorder(new TitledBorder("Floor Map"));
        floorMapPanel.setPreferredSize(new Dimension(600, 200));
        topPanel.add(floorMapPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Bottom: tables
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 10, 0));

        // Parked vehicles table
        String[] vehicleCols = {"Plate", "Type", "Spot", "Entry Time", "Duration"};
        parkedVehiclesModel = new DefaultTableModel(vehicleCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable vehiclesTable = new JTable(parkedVehiclesModel);
        JScrollPane vehicleScroll = new JScrollPane(vehiclesTable);
        vehicleScroll.setBorder(new TitledBorder("Currently Parked Vehicles"));
        tablesPanel.add(vehicleScroll);

        // Fines table
        String[] fineCols = {"Plate", "Fine Type", "Amount (RM)", "Scheme", "Status", "Date"};
        finesModel = new DefaultTableModel(fineCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable finesTable = new JTable(finesModel);
        JScrollPane finesScroll = new JScrollPane(finesTable);
        finesScroll.setBorder(new TitledBorder("Unpaid Fines"));
        tablesPanel.add(finesScroll);

        add(tablesPanel, BorderLayout.CENTER);

        // Initial load
        refreshData();
    }

    public void refreshData() {
        // Detect overstay fines for currently parked vehicles
        manager.detectAndCreateOverstayFines();

        refreshFloorMap();
        refreshStats();
        refreshParkedVehicles();
        refreshFines();
    }

    private void refreshFloorMap() {
        int floor = (int) floorCombo.getSelectedItem();
        List<ParkingSpot> spots = manager.getSpotsByFloor(floor);

        floorMapPanel.removeAll();
        for (ParkingSpot spot : spots) {
            JButton btn = new JButton("<html><center><small>" + spot.getSpotId() +
                    "<br>" + spot.getSpotType().name().charAt(0) + "</small></center></html>");
            btn.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
            btn.setMargin(new Insets(2, 2, 2, 2));

            if (spot.isOccupied()) {
                btn.setBackground(new Color(255, 100, 100));
                btn.setToolTipText(spot.getSpotId() + " - " + spot.getSpotType() +
                        " - OCCUPIED by " + spot.getCurrentPlate());
            } else {
                switch (spot.getSpotType()) {
                    case COMPACT:
                        btn.setBackground(new Color(144, 238, 144));
                        break;
                    case REGULAR:
                        btn.setBackground(new Color(100, 200, 100));
                        break;
                    case HANDICAPPED:
                        btn.setBackground(new Color(100, 150, 255));
                        break;
                    case RESERVED:
                        btn.setBackground(new Color(255, 215, 0));
                        break;
                }
                btn.setToolTipText(spot.getSpotId() + " - " + spot.getSpotType() +
                        " - AVAILABLE - RM " + String.format("%.2f", spot.getSpotType().getHourlyRate()) + "/hr");
            }
            btn.setOpaque(true);
            btn.setBorderPainted(true);
            floorMapPanel.add(btn);
        }
        floorMapPanel.revalidate();
        floorMapPanel.repaint();
    }

    private void refreshStats() {
        int floor = (int) floorCombo.getSelectedItem();
        int[] occ = manager.getOccupancyByFloor(floor);
        int totalOccupied = 0;
        int totalSpots = 0;
        for (int f = 1; f <= 5; f++) {
            int[] fo = manager.getOccupancyByFloor(f);
            totalOccupied += fo[0];
            totalSpots += fo[1];
        }
        occupancyLabel.setText(String.format("Floor %d: %d/%d | Total: %d/%d (%.0f%%)",
                floor, occ[0], occ[1], totalOccupied, totalSpots,
                totalSpots > 0 ? (totalOccupied * 100.0 / totalSpots) : 0));
        revenueLabel.setText(String.format("Total Revenue: RM %.2f", manager.getTotalRevenue()));
    }

    private void refreshParkedVehicles() {
        parkedVehiclesModel.setRowCount(0);
        List<ParkingTicket> tickets = manager.getActiveTickets();
        LocalDateTime now = LocalDateTime.now();
        String unitLabel = manager.getDurationUnitLabel();
        for (ParkingTicket t : tickets) {
            int dur = manager.calculateDuration(t.getEntryTime(), now);
            parkedVehiclesModel.addRow(new Object[]{
                    t.getLicensePlate(), t.getVehicleType(),
                    t.getSpotId(), t.getEntryTime().format(FMT),
                    dur + " " + unitLabel
            });
        }
    }

    private void refreshFines() {
        finesModel.setRowCount(0);
        List<Fine> unpaidFines = manager.getUnpaidFines();
        for (Fine f : unpaidFines) {
            finesModel.addRow(new Object[]{
                    f.getLicensePlate(), f.getFineType(),
                    String.format("%.2f", f.getFineAmount()),
                    f.getFineScheme(), "UNPAID",
                    f.getCreatedAt().format(FMT)
            });
        }
    }

    @Override
    public void onParkingEvent(ParkingEvent event) {
        refreshData();
    }
}
