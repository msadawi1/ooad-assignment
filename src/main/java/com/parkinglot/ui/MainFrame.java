package com.parkinglot.ui;

import com.parkinglot.service.ParkingLotManager;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Parking Lot Management System");
        setSize(1200, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ParkingLotManager manager = ParkingLotManager.getInstance();

        JTabbedPane tabbedPane = new JTabbedPane();

        EntryExitPanel entryExitPanel = new EntryExitPanel();
        AdminPanel adminPanel = new AdminPanel();
        ReportPanel reportPanel = new ReportPanel();

        // Register as observers
        manager.addObserver(entryExitPanel);
        manager.addObserver(adminPanel);
        manager.addObserver(reportPanel);

        tabbedPane.addTab("Entry / Exit", entryExitPanel);
        tabbedPane.addTab("Admin", adminPanel);
        tabbedPane.addTab("Reports", reportPanel);

        // Refresh panels when tab is selected
        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected instanceof AdminPanel) {
                ((AdminPanel) selected).refreshData();
            } else if (selected instanceof ReportPanel) {
                ((ReportPanel) selected).refreshData();
            }
        });

        add(tabbedPane);
    }
}
