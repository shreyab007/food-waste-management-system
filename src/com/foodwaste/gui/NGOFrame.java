package com.foodwaste.gui;

import com.foodwaste.database.DatabaseManager;
import static com.foodwaste.gui.components.CustomComponents.*;
import com.foodwaste.models.Donation;
import com.foodwaste.models.NGO;
import com.foodwaste.models.Pickup;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

/**
 * Dashboard UI for NGOs / Charities to browse, claim, and manage food collection requests.
 */
public class NGOFrame extends JFrame {
    private NGO ngo;
    private DatabaseManager dbManager;

    // GUI Components
    private JLabel totalMealsLabel;
    private JLabel activePickupsLabel;
    private JLabel totalSavedKgLabel;
    
    private JTable availableFoodTable;
    private DefaultTableModel availableModel;

    private JTable myPickupsTable;
    private DefaultTableModel myPickupsModel;

    public NGOFrame(NGO ngo) {
        this.ngo = ngo;
        this.dbManager = DatabaseManager.getInstance();
        initUI();
        refreshDashboard();
    }

    private void initUI() {
        setTitle("NGO Partner Dashboard - Food Waste Reduction System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 720);
        setLocationRelativeTo(null);

        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(BG_LIGHT);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(ACCENT_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel welcomeLabel = new JLabel(ngo.getWelcomeMessage());
        welcomeLabel.setFont(createFont("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(createFont("Segoe UI", Font.BOLD, 12));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(new Color(198, 40, 40));
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            this.dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        });
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        mainContainer.add(headerPanel, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(createFont("Segoe UI", Font.BOLD, 14));

        // TAB 1: Browse Food & Claim
        tabbedPane.addTab("Browse Available Food", createBrowseTab());

        // TAB 2: My Active Pickups
        tabbedPane.addTab("My Active Pickups", createPickupsTab());

        // TAB 3: NGO Impact Report
        tabbedPane.addTab("Impact Report", createImpactTab());

        mainContainer.add(tabbedPane, BorderLayout.CENTER);
        add(mainContainer);
    }

    private JPanel createBrowseTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Dashboard Small Info Row
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(100, 110));

        // Card 1: Total meals distributed
        CardPanel card1 = new CardPanel();
        card1.setLayout(new GridLayout(2, 1));
        JLabel title1 = new JLabel("Meals Distributed (Est.)", SwingConstants.CENTER);
        title1.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        title1.setForeground(TEXT_MUTED);
        totalMealsLabel = new JLabel("0 meals", SwingConstants.CENTER);
        totalMealsLabel.setFont(createFont("Segoe UI", Font.BOLD, 24));
        totalMealsLabel.setForeground(PRIMARY_COLOR);
        card1.add(title1);
        card1.add(totalMealsLabel);
        statsPanel.add(card1);

        // Card 2: Active pickups
        CardPanel card2 = new CardPanel();
        card2.setLayout(new GridLayout(2, 1));
        JLabel title2 = new JLabel("My Pending Pickups", SwingConstants.CENTER);
        title2.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        title2.setForeground(TEXT_MUTED);
        activePickupsLabel = new JLabel("0", SwingConstants.CENTER);
        activePickupsLabel.setFont(createFont("Segoe UI", Font.BOLD, 24));
        activePickupsLabel.setForeground(PENDING_COLOR.darker());
        card2.add(title2);
        card2.add(activePickupsLabel);
        statsPanel.add(card2);

        // Card 3: Saved Food
        CardPanel card3 = new CardPanel();
        card3.setLayout(new GridLayout(2, 1));
        JLabel title3 = new JLabel("Total Food Collected", SwingConstants.CENTER);
        title3.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        title3.setForeground(TEXT_MUTED);
        totalSavedKgLabel = new JLabel("0.0 kg", SwingConstants.CENTER);
        totalSavedKgLabel.setFont(createFont("Segoe UI", Font.BOLD, 24));
        totalSavedKgLabel.setForeground(ACCENT_COLOR);
        card3.add(title3);
        card3.add(totalSavedKgLabel);
        statsPanel.add(card3);

        panel.add(statsPanel, BorderLayout.NORTH);

        // Available Food List Table
        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setOpaque(false);
        tableContainer.setBorder(new EmptyBorder(15, 0, 0, 0));

        JLabel titleLbl = new JLabel("Surplus Food Listings Available Nearby");
        titleLbl.setFont(createFont("Segoe UI", Font.BOLD, 15));
        titleLbl.setForeground(TEXT_DARK);
        titleLbl.setBorder(new EmptyBorder(0, 0, 8, 0));
        tableContainer.add(titleLbl, BorderLayout.NORTH);

        String[] columns = {"ID", "Donor Restaurant", "Food Item Description", "Quantity", "Consume Before", "Pickup Address"};
        availableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        availableFoodTable = new JTable(availableModel);
        styleTable(availableFoodTable);

        JScrollPane scroll = new JScrollPane(availableFoodTable);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 240)));
        tableContainer.add(scroll, BorderLayout.CENTER);

        // Actions
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionsPanel.setOpaque(false);

        RoundedButton refreshBtn = new RoundedButton("Refresh Listings", ACCENT_COLOR);
        refreshBtn.addActionListener(e -> refreshDashboard());
        actionsPanel.add(refreshBtn);

        RoundedButton claimBtn = new RoundedButton("Accept & Claim Donation Request", PRIMARY_COLOR);
        claimBtn.addActionListener(this::handleClaimDonation);
        actionsPanel.add(claimBtn);

        tableContainer.add(actionsPanel, BorderLayout.SOUTH);
        panel.add(tableContainer, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPickupsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("Manage Your Claimed Food Pickups");
        header.setFont(createFont("Segoe UI", Font.BOLD, 16));
        header.setForeground(TEXT_DARK);
        header.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(header, BorderLayout.NORTH);

        String[] cols = {"Donation ID", "Donor Restaurant", "Food Item Details", "Pickup Status", "Date Assigned"};
        myPickupsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        myPickupsTable = new JTable(myPickupsModel);
        styleTable(myPickupsTable);

        JScrollPane scroll = new JScrollPane(myPickupsTable);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 240)));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);

        RoundedButton deliveryBtn = new RoundedButton("Mark as Collected & Distributed", PRIMARY_COLOR);
        deliveryBtn.addActionListener(this::handleMarkDelivered);
        bottom.add(deliveryBtn);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createImpactTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("System-Wide NGO Impact Leaderboard");
        title.setFont(createFont("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        title.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(title, BorderLayout.NORTH);

        String[] columns = {"NGO Name", "Total Collections Done", "Total Food Saved"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230, 235, 240)));
        panel.add(scroll, BorderLayout.CENTER);

        JButton updateBtn = new JButton("Fetch Live System Metrics");
        updateBtn.setFont(createFont("Segoe UI", Font.BOLD, 13));
        updateBtn.addActionListener(e -> {
            model.setRowCount(0);
            List<String[]> list = dbManager.getNgoImpactReport();
            for (String[] row : list) {
                model.addRow(row);
            }
        });
        updateBtn.doClick(); // initial seed load

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(updateBtn);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshDashboard() {
        // 1. Refresh stats
        List<Pickup> pickups = dbManager.getPickupsByNGO(ngo.getId());
        
        int pendingPickups = 0;
        double savedKg = 0.0;
        
        myPickupsModel.setRowCount(0);

        for (Pickup p : pickups) {
            if ("ACCEPTED".equalsIgnoreCase(p.getPickupStatus())) {
                pendingPickups++;
            }
            
            // Add active or past pickups to My Active Pickups if status is not completed
            if (!"DELIVERED".equals(p.getPickupStatus())) {
                myPickupsModel.addRow(new Object[]{
                        p.getDonationId(),
                        p.getDonorName(),
                        p.getFoodItem(),
                        p.getPickupStatus(),
                        p.getActionDate()
                });
            }
        }

        // Compute exact food saving for this NGO from DB
        List<String[]> report = dbManager.getNgoImpactReport();
        double ngoTotalKg = 0.0;
        for (String[] row : report) {
            if (row[0].equalsIgnoreCase(ngo.getName())) {
                try {
                    String cleanVal = row[2].replace(" kg", "").trim();
                    ngoTotalKg = Double.parseDouble(cleanVal);
                } catch (Exception ex) {
                    // Fail-safe
                }
                break;
            }
        }

        // 1 kg of food is roughly equivalent to 2.5 meals served
        int mealsServed = (int) Math.round(ngoTotalKg * 2.5);

        totalMealsLabel.setText(mealsServed + " meals");
        activePickupsLabel.setText(String.valueOf(pendingPickups));
        totalSavedKgLabel.setText(String.format("%.1f kg", ngoTotalKg));

        // 2. Load available food table
        availableModel.setRowCount(0);
        List<Donation> availableList = dbManager.getPendingDonations();
        for (Donation d : availableList) {
            availableModel.addRow(new Object[]{
                    d.getId(),
                    d.getDonorName(),
                    d.getFoodItem(),
                    d.getQuantity() + " kg",
                    d.getExpiryTime(),
                    d.getPickupLocation()
            });
        }
    }

    private void handleClaimDonation(ActionEvent e) {
        int selectedRow = availableFoodTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an available food listing from the table.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int donationId = (Integer) availableModel.getValueAt(selectedRow, 0);
        String donorName = (String) availableModel.getValueAt(selectedRow, 1);
        String item = (String) availableModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Do you want to claim this donation: \"" + item + "\" from \"" + donorName + "\"?\n" +
                "You will be responsible for collecting the food.",
                "Accept Donation Request", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = dbManager.acceptDonation(donationId, ngo.getId());
            if (success) {
                JOptionPane.showMessageDialog(this, "Donation claimed successfully!\nPlease check the 'My Active Pickups' tab for details.", "Claim Confirmed", JOptionPane.INFORMATION_MESSAGE);
                refreshDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to claim. The food might have been claimed by another NGO.", "Action Denied", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleMarkDelivered(ActionEvent e) {
        int selectedRow = myPickupsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a pickup from your active listing table.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int donationId = (Integer) myPickupsModel.getValueAt(selectedRow, 0);
        String foodItem = (String) myPickupsModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm that you have collected and safely distributed \"" + foodItem + "\"?\n" +
                "This will mark the transaction as completed.",
                "Complete Pickup Handover", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = dbManager.confirmDelivery(donationId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Pickup and distribution verified!\nTotal food saved metrics updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Could not confirm delivery. Try again.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
