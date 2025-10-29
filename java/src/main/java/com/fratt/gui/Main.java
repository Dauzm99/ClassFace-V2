package com.fratt.gui;

import com.fratt.db.DatabaseManager;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseManager db = new DatabaseManager("../attendance.db");
                AttendanceApp app = new AttendanceApp(db);
                app.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to start app: " + e.getMessage());
            }
        });
    }
}