package com.fratt.gui;

import com.fratt.db.DatabaseManager;
import com.fratt.utils.PythonInvoker;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendanceApp extends JFrame {
    private final DatabaseManager db;
    private final PythonInvoker py;
    private final String pythonExe = "python3"; // change if needed
    
    // Modern color scheme
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SECONDARY_COLOR = new Color(46, 204, 113);
    private static final Color ACCENT_COLOR = new Color(155, 89, 182);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color BACKGROUND_COLOR = new Color(248, 249, 250);
    private static final Color CARD_COLOR = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    private static final Color TEXT_SECONDARY = new Color(108, 117, 125);

    public AttendanceApp(DatabaseManager db) {
        this.db = db;
        this.py = new PythonInvoker();
        
        // Modern window setup
        setTitle("Facial Recognition Attendance System");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Custom styling
        setupModernUI();
        
        // Create main layout
        createMainLayout();
    }
    
    private void setupModernUI() {
        // Set background color
        getContentPane().setBackground(BACKGROUND_COLOR);
        
        // Custom button styling
        UIManager.put("Button.background", PRIMARY_COLOR);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(12, 24, 12, 24));
        
        // Custom panel styling
        UIManager.put("Panel.background", BACKGROUND_COLOR);
        
        // Custom label styling
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Label.foreground", TEXT_PRIMARY);
    }
    
    private void createMainLayout() {
        setLayout(new BorderLayout());

        // Header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content panel
        JPanel contentPanel = createContentPanel();
        add(contentPanel, BorderLayout.CENTER);
        
        // Status panel
        JPanel statusPanel = createStatusPanel();
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_COLOR);
        header.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        // Title
        JLabel title = new JLabel("Facial Recognition Attendance System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.LEFT);
        
        // Subtitle
        JLabel subtitle = new JLabel("Modern AI-powered classroom management");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(255, 255, 255, 200));
        subtitle.setHorizontalAlignment(SwingConstants.LEFT);
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);
        
        header.add(titlePanel, BorderLayout.WEST);
        
        // Date display
        JLabel dateLabel = new JLabel(LocalDate.now().toString());
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        dateLabel.setForeground(Color.WHITE);
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        header.add(dateLabel, BorderLayout.EAST);
        
        return header;
    }
    
    private JPanel createContentPanel() {
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(BACKGROUND_COLOR);
        content.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        
        // Create action cards
        gbc.gridx = 0; gbc.gridy = 0;
        content.add(createActionCard("👤", "Enroll Student", "Add new students to the system", PRIMARY_COLOR, this::onEnroll), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        content.add(createActionCard("🧠", "Retrain Model", "Update AI model with new data", SECONDARY_COLOR, this::onRetrain), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        content.add(createActionCard("📷", "Take Attendance", "Start facial recognition", ACCENT_COLOR, this::onTakeAttendance), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        content.add(createActionCard("📧", "Email Report", "Send attendance reports", WARNING_COLOR, this::onEmail), gbc);
        
        return content;
    }
    
    private JPanel createActionCard(String icon, String title, String description, Color accentColor, java.util.function.Consumer<ActionEvent> action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0, 0, 0, 20), 1),
            new EmptyBorder(25, 25, 25, 25)
        ));
        card.setPreferredSize(new Dimension(300, 180));
        
        // Add shadow effect
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(0, 0, 5, 5),
            BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1)
        ));
        
        // Icon and title panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        topPanel.add(iconLabel, BorderLayout.NORTH);
        topPanel.add(titleLabel, BorderLayout.SOUTH);
        
        // Description
        JLabel descLabel = new JLabel("<html><div style='text-align: center;'>" + description + "</div></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Action button
        JButton actionButton = createModernButton("Start", accentColor);
        actionButton.addActionListener(action::accept);
        
        card.add(topPanel, BorderLayout.CENTER);
        card.add(descLabel, BorderLayout.SOUTH);
        
        // Add hover effect
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(CARD_COLOR.getRed(), CARD_COLOR.getGreen(), CARD_COLOR.getBlue(), 240));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(0, 0, 5, 5),
                    BorderFactory.createLineBorder(accentColor, 2)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD_COLOR);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(0, 0, 5, 5),
                    BorderFactory.createLineBorder(new Color(0, 0, 0, 30), 1)
                ));
            }
            
            @Override
            public void mouseClicked(MouseEvent e) {
                action.accept(new ActionEvent(card, ActionEvent.ACTION_PERFORMED, "click"));
            }
        });
        
        return card;
    }
    
    private JButton createModernButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(backgroundColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(backgroundColor);
            }
        });
        
        return button;
    }
    
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(52, 73, 94));
        statusPanel.setBorder(new EmptyBorder(15, 30, 15, 30));
        
        JLabel statusLabel = new JLabel("System Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setForeground(Color.WHITE);
        
        JLabel versionLabel = new JLabel("v1.0.0");
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        versionLabel.setForeground(new Color(255, 255, 255, 150));
        
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(versionLabel, BorderLayout.EAST);
        
        return statusPanel;
    }

    private void onEnroll(ActionEvent e) {
        showModernDialog("Enroll Student", "Add a new student to the system", 
            new String[]{"Name:", "Roll Number:", "Email:"}, 
            new JComponent[]{new JTextField(), new JTextField(), new JTextField()},
            (values) -> {
                String name = ((JTextField)values[0]).getText().trim();
                String roll = ((JTextField)values[1]).getText().trim();
                String email = ((JTextField)values[2]).getText().trim();
                
                if (name.isEmpty() || roll.isEmpty() || email.isEmpty()) {
                    showModernMessage("Error", "Please fill in all fields.", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
        try {
            int id = db.addStudent(roll, name, email);
            // create dataset dir
            Path dir = Path.of("dataset", String.valueOf(id));
            Files.createDirectories(dir);
                    showModernMessage("Success", 
                        String.format("Student added successfully!\n\nStudent ID: %d\nDataset folder: dataset/%d\n\nPlease add training images to the dataset folder and retrain the model.", id, id), 
                        JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
                    showModernMessage("Error", "Failed to add student: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
            });
    }

    private void onRetrain(ActionEvent e) {
        showModernMessage("Training Model", "Starting AI model training...\nThis may take a few minutes.", JOptionPane.INFORMATION_MESSAGE);
        
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
            ProcessBuilder pb = new ProcessBuilder(pythonExe, "python/train.py");
                pb.directory(new File(".."));
            pb.redirectErrorStream(true);
            Process p = pb.start();
                
            try (var br = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        publish("[TRAIN] " + line);
                    }
                }
                
                int exitCode = p.waitFor();
                if (exitCode == 0) {
                    publish("Training completed successfully!");
                } else {
                    publish("Training failed with exit code: " + exitCode);
                }
                return null;
            }
            
            @Override
            protected void process(List<String> chunks) {
                for (String chunk : chunks) {
                    System.out.println(chunk);
                }
            }
            
            @Override
            protected void done() {
                try {
                    get(); // Check for exceptions
                    showModernMessage("Success", "Model training completed successfully!", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
                    showModernMessage("Error", "Training failed: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
                }
        }
        };
        
        worker.execute();
    }

    private void onTakeAttendance(ActionEvent e) {
        showModernMessage("Taking Attendance", "Starting facial recognition...\nPlease look at the camera.", JOptionPane.INFORMATION_MESSAGE);
        
        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
            String out = "model/last_recognized.json";
            List<Integer> labels = py.runRecognition(pythonExe, "python/recognize.py", out, "--duration 6");
                publish("Recognition returned labels: " + labels);
                
            if (labels.isEmpty()) {
                    publish("No faces recognized.");
                    return null;
                }
                
                for (int lbl : labels) {
                    publish("Processing label: " + lbl);
                    // labels.json created by train.py maps numeric label->student_id
                    var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    var tree = mapper.readTree(new File("../model/labels.json"));
                    String studentIdStr = tree.get(String.valueOf(lbl)).asText();
                    publish("Student ID string: " + studentIdStr);
                    
                    // Convert student ID string to database ID
                    int studentId = Integer.parseInt(studentIdStr);
                    publish("Parsed student ID: " + studentId);
                    
                    try {
                        db.addAttendance(studentId, LocalDate.now(), LocalTime.now(), "PRESENT");
                        publish("Attendance recorded for student ID: " + studentId);
                    } catch (Exception ex) {
                        publish("Error recording attendance for student " + studentId + ": " + ex.getMessage());
                    }
                }
                return null;
            }
            
            @Override
            protected void process(List<String> chunks) {
                for (String chunk : chunks) {
                    System.out.println(chunk);
                }
            }
            
            @Override
            protected void done() {
                try {
                    get(); // Check for exceptions
                    showModernMessage("Success", "Attendance recorded successfully!", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
                    showModernMessage("Error", "Attendance failed: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
                }
        }
        };
        
        worker.execute();
    }

    private void onEmail(ActionEvent e) {
        try {
            List<String> rows = db.getAttendanceForDate(LocalDate.now());
            if (rows.isEmpty()) { 
                showModernMessage("No Data", "No attendance records found for today.", JOptionPane.INFORMATION_MESSAGE);
                return; 
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append("Attendance Report for ").append(LocalDate.now()).append("\n\n");
            for (String r : rows) sb.append(r).append("\n");
            
            showModernDialog("Email Configuration", "Configure email settings to send attendance report", 
                new String[]{"Teacher Email:", "SMTP Host:", "SMTP Port:", "SMTP Username:", "SMTP Password:", "From Email:"}, 
                new JComponent[]{
                    new JTextField(), 
                    new JTextField("smtp.gmail.com"), 
                    new JTextField("587"), 
                    new JTextField(), 
                    new JPasswordField(), 
                    new JTextField()
                },
                (values) -> {
                    String teacherEmail = ((JTextField)values[0]).getText().trim();
                    String smtpHost = ((JTextField)values[1]).getText().trim();
                    String smtpPortStr = ((JTextField)values[2]).getText().trim();
                    String smtpUser = ((JTextField)values[3]).getText().trim();
                    String smtpPass = new String(((JPasswordField)values[4]).getPassword());
                    String fromEmail = ((JTextField)values[5]).getText().trim();
                    
                    if (teacherEmail.isEmpty() || smtpHost.isEmpty() || smtpUser.isEmpty() || fromEmail.isEmpty()) {
                        showModernMessage("Error", "Please fill in all required fields.", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    
                    int smtpPort = 587;
                    try {
                        smtpPort = Integer.parseInt(smtpPortStr);
                    } catch (NumberFormatException ex) {
                        showModernMessage("Warning", "Invalid SMTP port. Using default 587.", JOptionPane.WARNING_MESSAGE);
                    }
                    
                    try {
                        EmailUtils.sendEmail(smtpHost, smtpPort, smtpUser, smtpPass, fromEmail, teacherEmail, 
                            "Class Attendance " + LocalDate.now(), sb.toString());
                        showModernMessage("Success", "Email sent successfully!", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        showModernMessage("Error", "Email failed: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
                    }
                });
        } catch (Exception ex) {
            ex.printStackTrace();
            showModernMessage("Error", "Failed to prepare email: " + ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Modern dialog helper methods
    private void showModernDialog(String title, String message, String[] labels, JComponent[] components, 
                                 java.util.function.Consumer<JComponent[]> onOk) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BACKGROUND_COLOR);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel headerLabel = new JLabel("<html><h2>" + title + "</h2><p>" + message + "</p></html>");
        headerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        headerLabel.setForeground(TEXT_PRIMARY);
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(CARD_COLOR);
        formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setForeground(TEXT_PRIMARY);
            formPanel.add(label, gbc);
            
            gbc.gridx = 1; gbc.gridy = i;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            components[i].setFont(new Font("Segoe UI", Font.PLAIN, 12));
            formPanel.add(components[i], gbc);
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0.0;
        }
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        JButton okButton = createModernButton("OK", PRIMARY_COLOR);
        JButton cancelButton = createModernButton("Cancel", TEXT_SECONDARY);
        
        okButton.addActionListener(e -> {
            onOk.accept(components);
            dialog.dispose();
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(okButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
    
    private void showModernMessage(String title, String message, int messageType) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BACKGROUND_COLOR);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Icon and message
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(CARD_COLOR);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        String icon = "";
        Color accentColor = PRIMARY_COLOR;
        switch (messageType) {
            case JOptionPane.ERROR_MESSAGE:
                icon = "❌";
                accentColor = DANGER_COLOR;
                break;
            case JOptionPane.WARNING_MESSAGE:
                icon = "⚠️";
                accentColor = WARNING_COLOR;
                break;
            case JOptionPane.INFORMATION_MESSAGE:
                icon = "ℹ️";
                accentColor = PRIMARY_COLOR;
                break;
        }
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 32));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel messageLabel = new JLabel("<html><div style='text-align: center;'>" + message.replace("\n", "<br>") + "</div></html>");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageLabel.setForeground(TEXT_PRIMARY);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        contentPanel.add(iconLabel, BorderLayout.NORTH);
        contentPanel.add(messageLabel, BorderLayout.CENTER);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(BACKGROUND_COLOR);
        
        JButton okButton = createModernButton("OK", accentColor);
        okButton.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okButton);
        
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
}