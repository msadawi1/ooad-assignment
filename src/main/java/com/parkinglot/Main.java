package com.parkinglot;

import com.parkinglot.service.ParkingLotManager;
import com.parkinglot.ui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Use system look and feel for professional appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default look and feel
        }

        // Pass --test to use per-second billing (for testing)
        boolean testMode = false;
        for (String arg : args) {
            if ("--test".equalsIgnoreCase(arg)) {
                testMode = true;
            }
        }

        boolean finalTestMode = testMode;
        SwingUtilities.invokeLater(() -> {
            if (finalTestMode) {
                ParkingLotManager.getInstance().setTestMode(true);
                System.out.println("[TEST MODE] Billing per second instead of per hour.");
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
