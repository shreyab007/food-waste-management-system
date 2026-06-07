package com.foodwaste.gui;

import com.foodwaste.database.DatabaseManager;
import static com.foodwaste.gui.components.CustomComponents.*;
import com.foodwaste.models.Donation;
import com.foodwaste.models.Donor;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

/**
 * Dashboard UI for Food Donors (restaurants, hotels, etc.).
 */
public class DonorFrame extends JFrame {
    private Donor donor;
    private DatabaseManager dbManager;

    // GUI Components
    private JLabel savedFoodLabel;
    private JLabel activeDonationsLabel;
    private JLabel totalDonationsLabel;
    private JTable activeDonationsTable;
    private DefaultTableModel tableModel;

    // Form inputs
    private RoundedTextField foodItemField;
    private JSpinner quantitySpinner;
    private RoundedTextField expiryField;
    private RoundedTextField locationField;

    public DonorFrame(Donor donor) {
        this.donor = donor;
        this.dbManager = DatabaseManager.getInstance();
        initUI();
        refreshDashboard();
    }

    private void initUI() {
        setTitle("Donor Dashboard - Food Waste Reduction System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Sidebar Navigation
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(BG_LIGHT);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 25, 15, 25));
        
        JLabel welcomeLabel = new JLabel(donor.getWelcomeMessage());
        welcomeLabel.setFont(createFont("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(createFont("Segoe UI", Font.BOLD, 12));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(198, 40, 40)); // Dark red
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            this.dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        });
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        mainContainer.add(headerPanel, BorderLayout.NORTH);

        // Tabbed Panel
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(createFont("Segoe UI", Font.BOLD, 14));

        // TAB 1: Overview Dashboard
        tabbedPane.addTab("Dashboard Overview", createOverviewTab());

        // TAB 2: Register Surplus Food
        tabbedPane.addTab("Donate Food", createDonateTab());

        // TAB 3: History & Reports
        tabbedPane.addTab("My Reports", createReportsTab());

        mainContainer.add(tabbedPane, BorderLayout.CENTER);
        add(mainContainer);
    }

    private JPanel createOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Stats Cards Panel
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);

        // Card 1: Saved Food
        CardPanel card1 = new CardPanel();
        card1.setLayout(new GridLayout(2, 1));
        JLabel title1 = new JLabel("Food Saved (Total)", SwingConstants.CENTER);
        title1.setFont(createFont("Segoe UI", Font.PLAIN, 14));
        title1.setForeground(TEXT_MUTED);
        savedFoodLabel = new JLabel("0.0 kg", SwingConstants.CENTER);
        savedFoodLabel.setFont(createFont("Segoe UI", Font.BOLD, 28));
        savedFoodLabel.setForeground(PRIMARY_COLOR);
        card1.add(title1);
        card1.add(savedFoodLabel);
        statsPanel.add(card1);

        // Card 2: Active Claims
        CardPanel card2 = new CardPanel();
        card2.setLayout(new GridLayout(2, 1));
        JLabel title2 = new JLabel("Pending/Claimed Handovers", SwingConstants.CENTER);
        title2.setFont(createFont("Segoe UI", Font.PLAIN, 14));
        title2.setForeground(TEXT_MUTED);
        activeDonationsLabel = new JLabel("0", SwingConstants.CENTER);
        activeDonationsLabel.setFont(createFont("Segoe UI", Font.BOLD, 28));
        activeDonationsLabel.setForeground(PENDING_COLOR.darker());
        card2.add(title2);
        card2.add(activeDonationsLabel);
        statsPanel.add(card2);

        // Card 3: Total Posted
        CardPanel card3 = new CardPanel();
        card3.setLayout(new GridLayout(2, 1));
        JLabel title3 = new JLabel("Total Listings Posted", SwingConstants.CENTER);
        title3.setFont(createFont("Segoe UI", Font.PLAIN, 14));
        title3.setForeground(TEXT_MUTED);
        totalDonationsLabel = new JLabel("0", SwingConstants.CENTER);
        totalDonationsLabel.setFont(createFont("Segoe UI", Font.BOLD, 28));
        totalDonationsLabel.setForeground(ACCENT_COLOR);
        card3.add(title3);
        card3.add(totalDonationsLabel);
        statsPanel.add(card3);

        panel.add(statsPanel, BorderLayout.NORTH);

        // Center Panel: Active donations listing table
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setOpaque(false);
        tableContainer.setBorder(new EmptyBorder(20, 0, 0, 0));

        JLabel listHeader = new JLabel("Manage Active Food Listings");
        listHeader.setFont(createFont("Segoe UI", Font.BOLD, 16));
        listHeader.setForeground(TEXT_DARK);
        listHeader.setBorder(new EmptyBorder(0, 0, 10, 0));
        tableContainer.add(listHeader, BorderLayout.NORTH);

        // Table initialization
        String[] columnNames = {"ID", "Food Item", "Quantity", "Expiry Time", "Pickup Location", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only
            }
        };
        activeDonationsTable = new JTable(tableModel);
        styleTable(activeDonationsTable);
        JScrollPane scrollPane = new JScrollPane(activeDonationsTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 240)));
        tableContainer.add(scrollPane, BorderLayout.CENTER);

        // Buttons Bar
        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionsBar.setOpaque(false);
        
        RoundedButton refreshBtn = new RoundedButton("Refresh Data", ACCENT_COLOR);
        refreshBtn.addActionListener(e -> refreshDashboard());
        actionsBar.add(refreshBtn);

        RoundedButton confirmHandoverBtn = new RoundedButton("Confirm Handover / Pickup", PRIMARY_COLOR);
        confirmHandoverBtn.addActionListener(this::handleConfirmHandover);
        actionsBar.add(confirmHandoverBtn);

        tableContainer.add(actionsBar, BorderLayout.SOUTH);
        panel.add(tableContainer, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDonateTab() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG_LIGHT);
        mainPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        CardPanel formCard = new CardPanel();
        formCard.setLayout(new GridBagLayout());
        formCard.setPreferredSize(new Dimension(550, 480));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(10, 20, 10, 20);

        int row = 0;

        JLabel formTitle = new JLabel("Register Surplus Food Details");
        formTitle.setFont(createFont("Segoe UI", Font.BOLD, 20));
        formTitle.setForeground(PRIMARY_COLOR);
        formTitle.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = row++;
        formCard.add(formTitle, gbc);

        // Food Item Field
        JLabel foodLabel = new JLabel("Food Item Name / Description:");
        foodLabel.setFont(createFont("Segoe UI", Font.BOLD, 12));
        gbc.gridy = row++;
        gbc.insets = new Insets(10, 20, 2, 20);
        formCard.add(foodLabel, gbc);

        foodItemField = new RoundedTextField(20);
        foodItemField.setToolTipText("e.g. 15 servings of veg biryani, leftover breads");
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 20, 10, 20);
        formCard.add(foodItemField, gbc);

        // Quantity Field
        JLabel qtyLabel = new JLabel("Quantity (in Kilograms / Liters / Servings):");
        qtyLabel.setFont(createFont("Segoe UI", Font.BOLD, 12));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 20, 2, 20);
        formCard.add(qtyLabel, gbc);

        quantitySpinner = new JSpinner(new SpinnerNumberModel(5.0, 0.5, 500.0, 1.0));
        quantitySpinner.setFont(createFont("Segoe UI", Font.PLAIN, 14));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 20, 10, 20);
        formCard.add(quantitySpinner, gbc);

        // Expiry Field
        JLabel expiryLabel = new JLabel("Consume Before / Expiry Time:");
        expiryLabel.setFont(createFont("Segoe UI", Font.BOLD, 12));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 20, 2, 20);
        formCard.add(expiryLabel, gbc);

        expiryField = new RoundedTextField(20);
        expiryField.setText("Today 22:00");
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 20, 10, 20);
        formCard.add(expiryField, gbc);

        // Pickup Location Field
        JLabel locLabel = new JLabel("Specific Pickup Instructions / Location:");
        locLabel.setFont(createFont("Segoe UI", Font.BOLD, 12));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 20, 2, 20);
        formCard.add(locLabel, gbc);

        locationField = new RoundedTextField(20);
        locationField.setText(donor.getAddress()); // Default to business location
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 20, 20, 20);
        formCard.add(locationField, gbc);

        // Submit Button
        RoundedButton submitBtn = new RoundedButton("Submit Food Donation Listing");
        submitBtn.addActionListener(this::handlePostDonation);
        gbc.gridy = row++;
        gbc.insets = new Insets(10, 20, 10, 20);
        formCard.add(submitBtn, gbc);

        // Center formCard in the tab
        GridBagConstraints centerGbc = new GridBagConstraints();
        centerGbc.gridx = 0;
        centerGbc.gridy = 0;
        mainPanel.add(formCard, centerGbc);

        return mainPanel;
    }

    private JPanel createReportsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Historical Listings & Saved Food Analytics");
        title.setFont(createFont("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        title.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(title, BorderLayout.NORTH);

        // Build simple table of all listings
        String[] columns = {"ID", "Food Description", "Quantity", "Post Date", "Status"};
        DefaultTableModel reportsModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable reportsTable = new JTable(reportsModel);
        styleTable(reportsTable);
        JScrollPane scroll = new JScrollPane(reportsTable);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 240)));
        panel.add(scroll, BorderLayout.CENTER);

        // Load report data
        JButton refreshReportBtn = new JButton("Update History Log");
        refreshReportBtn.setFont(createFont("Segoe UI", Font.BOLD, 13));
        refreshReportBtn.addActionListener(e -> {
            reportsModel.setRowCount(0);
            List<Donation> list = dbManager.getDonationsByDonor(donor.getId());
            for (Donation d : list) {
                reportsModel.addRow(new Object[]{
                        d.getId(),
                        d.getFoodItem(),
                        d.getQuantity() + " kg",
                        d.getCreatedAt(),
                        d.getStatus()
                });
            }
        });
        
        // Initial load
        refreshReportBtn.doClick();

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(refreshReportBtn);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshDashboard() {
        // Load stats from database
        List<Donation> allDonations = dbManager.getDonationsByDonor(donor.getId());
        int totalPosted = allDonations.size();
        
        double savedKg = 0.0;
        int activeCount = 0;
        
        // Clear active listings table
        tableModel.setRowCount(0);

        for (Donation d : allDonations) {
            if ("DELIVERED".equals(d.getStatus())) {
                savedKg += d.getQuantity();
            } else {
                activeCount++;
                // Add active items to JTable
                tableModel.addRow(new Object[]{
                        d.getId(),
                        d.getFoodItem(),
                        d.getQuantity() + " kg",
                        d.getExpiryTime(),
                        d.getPickupLocation(),
                        d.getStatus()
                });
            }
        }

        // Set Labels
        savedFoodLabel.setText(String.format("%.1f kg", savedKg));
        activeDonationsLabel.setText(String.valueOf(activeCount));
        totalDonationsLabel.setText(String.valueOf(totalPosted));
    }

    private void handlePostDonation(ActionEvent e) {
        String foodItem = foodItemField.getText().trim();
        double quantity = (Double) quantitySpinner.getValue();
        String expiry = expiryField.getText().trim();
        String location = locationField.getText().trim();

        if (foodItem.isEmpty() || expiry.isEmpty() || location.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all donation details.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Donation donation = new Donation(donor.getId(), foodItem, quantity, expiry, location);
        boolean success = dbManager.addDonation(donation);

        if (success) {
            JOptionPane.showMessageDialog(this, "Food donation registered successfully!\nNGOs will be notified.", "Listing Posted", JOptionPane.INFORMATION_MESSAGE);
            // Clear fields
            foodItemField.setText("");
            quantitySpinner.setValue(5.0);
            expiryField.setText("Today 22:00");
            locationField.setText(donor.getAddress());
            
            // Refresh
            refreshDashboard();
        } else {
            JOptionPane.showMessageDialog(this, "Could not post donation. Database error.", "Post Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleConfirmHandover(ActionEvent e) {
        int selectedRow = activeDonationsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an accepted donation from the table below.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int donationId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String status = (String) tableModel.getValueAt(selectedRow, 5);

        if (!"ACCEPTED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "You can only confirm handovers for claimed donations (status: ACCEPTED).\n" +
                    "Please wait for an NGO to accept this food listing.", "Action Denied", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Has the NGO successfully collected the food details for listing #" + donationId + "?",
                "Confirm Handover", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = dbManager.confirmDelivery(donationId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Handover completed! Thank you for reducing food waste.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to confirm handover. Try again.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
