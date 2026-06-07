package com.foodwaste.gui;

import com.foodwaste.database.DatabaseManager;
import static com.foodwaste.gui.components.CustomComponents.*;
import com.foodwaste.models.Donor;
import com.foodwaste.models.NGO;
import com.foodwaste.models.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Modern login and user registration interface.
 */
public class LoginFrame extends JFrame {
    private CardLayout rightCardLayout;
    private JPanel rightPanel;
    private DatabaseManager dbManager;

    // Login Form fields
    private RoundedTextField loginUserField;
    private RoundedPasswordField loginPassField;

    // Register Form fields
    private RoundedTextField regUserField;
    private RoundedPasswordField regPassField;
    private RoundedTextField regNameField;
    private RoundedTextField regContactField;
    private RoundedTextField regAddressField;
    private JComboBox<String> roleCombo;

    // Donor Specific Fields
    private JPanel donorFieldsPanel;
    private JComboBox<String> businessTypeCombo;

    // NGO Specific Fields
    private JPanel ngoFieldsPanel;
    private RoundedTextField regNoField;
    private JSpinner capacitySpinner;

    public LoginFrame() {
        dbManager = DatabaseManager.getInstance();
        initUI();
    }

    private void initUI() {
        setTitle("Food Waste Reduction & Donation Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with split layout
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(Color.WHITE);

        // LEFT PANEL: Branding
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Draw elegant vertical gradient
                GradientPaint gp = new GradientPaint(0, 0, new Color(46, 125, 50), 0, getHeight(), new Color(27, 94, 32));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        leftPanel.setLayout(new GridBagLayout());
        leftPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        // Left Panel content
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel titleLabel = new JLabel("<html><center>Food Waste Reduction<br>& Donation System</center></html>", SwingConstants.CENTER);
        titleLabel.setFont(createFont("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 15, 0);
        leftPanel.add(titleLabel, gbc);

        JLabel sloganLabel = new JLabel("<html><center>Connecting surplus food donors with local NGOs to minimize waste and support needy communities.</center></html>", SwingConstants.CENTER);
        sloganLabel.setFont(createFont("Segoe UI", Font.PLAIN, 15));
        sloganLabel.setForeground(new Color(220, 245, 220));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 40, 0);
        leftPanel.add(sloganLabel, gbc);

        // Features list
        JPanel featuresPanel = new JPanel();
        featuresPanel.setOpaque(false);
        featuresPanel.setLayout(new BoxLayout(featuresPanel, BoxLayout.Y_AXIS));
        
        String[] features = {
            "✓ Register surplus food items easily",
            "✓ Real-time NGO notification system",
            "✓ Streamlined pickup & handover management",
            "✓ Donation analytics and saved food metrics"
        };
        for (String feat : features) {
            JLabel lbl = new JLabel(feat);
            lbl.setFont(createFont("Segoe UI", Font.BOLD, 14));
            lbl.setForeground(Color.WHITE);
            lbl.setBorder(new EmptyBorder(5, 0, 5, 0));
            featuresPanel.add(lbl);
        }
        gbc.gridy = 2;
        leftPanel.add(featuresPanel, gbc);

        mainPanel.add(leftPanel);

        // RIGHT PANEL: CardLayout switcher for Login / Registration
        rightCardLayout = new CardLayout();
        rightPanel = new JPanel(rightCardLayout);
        rightPanel.setBackground(Color.WHITE);

        // Create cards
        JPanel loginCard = createLoginCard();
        JPanel registerCard = createRegisterCard();

        rightPanel.add(loginCard, "LOGIN");
        rightPanel.add(registerCard, "REGISTER");

        mainPanel.add(rightPanel);

        add(mainPanel);
        rightCardLayout.show(rightPanel, "LOGIN");
    }

    private JPanel createLoginCard() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(40, 50, 40, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 0, 5, 0);

        // Title
        JLabel headLabel = new JLabel("Welcome Back", SwingConstants.LEFT);
        headLabel.setFont(createFont("Segoe UI", Font.BOLD, 26));
        headLabel.setForeground(TEXT_DARK);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        panel.add(headLabel, gbc);

        JLabel subLabel = new JLabel("Log in to your donor or NGO account", SwingConstants.LEFT);
        subLabel.setFont(createFont("Segoe UI", Font.PLAIN, 14));
        subLabel.setForeground(TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 30, 0);
        panel.add(subLabel, gbc);

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(createFont("Segoe UI", Font.BOLD, 12));
        userLabel.setForeground(TEXT_DARK);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(userLabel, gbc);

        loginUserField = new RoundedTextField(20);
        loginUserField.setText("donor1"); // Pre-fill for ease of review
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 15, 0);
        panel.add(loginUserField, gbc);

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(createFont("Segoe UI", Font.BOLD, 12));
        passLabel.setForeground(TEXT_DARK);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(passLabel, gbc);

        loginPassField = new RoundedPasswordField(20);
        loginPassField.setText("password"); // Pre-fill for ease of review
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 25, 0);
        panel.add(loginPassField, gbc);

        // Login Button
        RoundedButton loginBtn = new RoundedButton("Log In");
        loginBtn.addActionListener(this::handleLogin);
        gbc.gridy = 6;
        panel.add(loginBtn, gbc);

        // Link to Register
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        JLabel noAccountLbl = new JLabel("Don't have an account? ");
        noAccountLbl.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        noAccountLbl.setForeground(TEXT_MUTED);
        JButton registerLink = new JButton("Sign Up");
        registerLink.setFont(createFont("Segoe UI", Font.BOLD, 13));
        registerLink.setForeground(PRIMARY_COLOR);
        registerLink.setBorderPainted(false);
        registerLink.setContentAreaFilled(false);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.addActionListener(e -> rightCardLayout.show(rightPanel, "REGISTER"));

        footer.add(noAccountLbl);
        footer.add(registerLink);
        gbc.gridy = 7;
        gbc.insets = new Insets(20, 0, 0, 0);
        panel.add(footer, gbc);

        return panel;
    }

    private JPanel createRegisterCard() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        
        // Header
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 40, 10, 40));
        
        JLabel title = new JLabel("Create Account");
        title.setFont(createFont("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);
        
        JLabel subtitle = new JLabel("Join as a food donor or an NGO partner");
        subtitle.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);
        
        headerPanel.add(title);
        headerPanel.add(subtitle);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Form fields with ScrollPane to prevent overflow on smaller displays
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(Color.WHITE);
        formContainer.setBorder(new EmptyBorder(10, 40, 10, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 4, 0);

        int row = 0;

        // Role Combo Box
        JLabel roleLabel = new JLabel("I want to register as a:");
        roleLabel.setFont(createFont("Segoe UI", Font.BOLD, 11));
        roleLabel.setForeground(TEXT_DARK);
        gbc.gridy = row++;
        formContainer.add(roleLabel, gbc);

        roleCombo = new JComboBox<>(new String[]{"Donor (Restaurant/Individual)", "NGO (Charity/Food Bank)"});
        roleCombo.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        roleCombo.addActionListener(this::toggleRoleFields);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        formContainer.add(roleCombo, gbc);

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(createFont("Segoe UI", Font.BOLD, 11));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 2, 0);
        formContainer.add(userLabel, gbc);

        regUserField = new RoundedTextField(20);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(regUserField, gbc);

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(createFont("Segoe UI", Font.BOLD, 11));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 2, 0);
        formContainer.add(passLabel, gbc);

        regPassField = new RoundedPasswordField(20);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(regPassField, gbc);

        // Name
        JLabel nameLabel = new JLabel("Organization / Business Name");
        nameLabel.setFont(createFont("Segoe UI", Font.BOLD, 11));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 2, 0);
        formContainer.add(nameLabel, gbc);

        regNameField = new RoundedTextField(20);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(regNameField, gbc);

        // Contact
        JLabel contactLabel = new JLabel("Contact Number");
        contactLabel.setFont(createFont("Segoe UI", Font.BOLD, 11));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 2, 0);
        formContainer.add(contactLabel, gbc);

        regContactField = new RoundedTextField(20);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        formContainer.add(regContactField, gbc);

        // Address
        JLabel addressLabel = new JLabel("Address");
        addressLabel.setFont(createFont("Segoe UI", Font.BOLD, 11));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 2, 0);
        formContainer.add(addressLabel, gbc);

        regAddressField = new RoundedTextField(20);
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        formContainer.add(regAddressField, gbc);

        // Dynamic Panel container for role-specific settings
        JPanel dynamicContainer = new JPanel(new CardLayout());
        dynamicContainer.setBackground(Color.WHITE);

        // Donor specific panel
        donorFieldsPanel = new JPanel(new GridBagLayout());
        donorFieldsPanel.setBackground(Color.WHITE);
        GridBagConstraints dGbc = new GridBagConstraints();
        dGbc.gridx = 0; dGbc.gridy = 0; dGbc.weightx = 1.0; dGbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel busTypeLabel = new JLabel("Business Type");
        busTypeLabel.setFont(createFont("Segoe UI", Font.BOLD, 11));
        donorFieldsPanel.add(busTypeLabel, dGbc);
        
        businessTypeCombo = new JComboBox<>(new String[]{"Restaurant", "Hotel", "Wedding Hall", "Individual", "Food Retailer"});
        businessTypeCombo.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        dGbc.gridy = 1; dGbc.insets = new Insets(2, 0, 5, 0);
        donorFieldsPanel.add(businessTypeCombo, dGbc);

        // NGO specific panel
        ngoFieldsPanel = new JPanel(new GridBagLayout());
        ngoFieldsPanel.setBackground(Color.WHITE);
        GridBagConstraints nGbc = new GridBagConstraints();
        nGbc.gridx = 0; nGbc.gridy = 0; nGbc.weightx = 1.0; nGbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel regNoLabel = new JLabel("NGO Registration ID");
        regNoLabel.setFont(createFont("Segoe UI", Font.BOLD, 11));
        ngoFieldsPanel.add(regNoLabel, nGbc);

        regNoField = new RoundedTextField(20);
        nGbc.gridy = 1; nGbc.insets = new Insets(2, 0, 8, 0);
        ngoFieldsPanel.add(regNoField, nGbc);

        JLabel capLabel = new JLabel("Daily Meals Served Capacity");
        capLabel.setFont(createFont("Segoe UI", Font.BOLD, 11));
        nGbc.gridy = 2; nGbc.insets = new Insets(0, 0, 2, 0);
        ngoFieldsPanel.add(capLabel, nGbc);

        capacitySpinner = new JSpinner(new SpinnerNumberModel(100, 10, 10000, 50));
        capacitySpinner.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        nGbc.gridy = 3; nGbc.insets = new Insets(0, 0, 5, 0);
        ngoFieldsPanel.add(capacitySpinner, nGbc);

        dynamicContainer.add(donorFieldsPanel, "DONOR_CARD");
        dynamicContainer.add(ngoFieldsPanel, "NGO_CARD");

        gbc.gridy = row++;
        formContainer.add(dynamicContainer, gbc);

        JScrollPane scrollPane = new JScrollPane(formContainer);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Footer Actions
        JPanel footerPanel = new JPanel(new GridBagLayout());
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(new EmptyBorder(10, 40, 20, 40));
        GridBagConstraints fGbc = new GridBagConstraints();
        fGbc.gridx = 0; fGbc.weightx = 1.0; fGbc.fill = GridBagConstraints.HORIZONTAL;

        RoundedButton regBtn = new RoundedButton("Sign Up");
        regBtn.addActionListener(this::handleRegister);
        fGbc.gridy = 0; fGbc.insets = new Insets(0, 0, 5, 0);
        footerPanel.add(regBtn, fGbc);

        JPanel linkBox = new JPanel(new FlowLayout(FlowLayout.CENTER));
        linkBox.setOpaque(false);
        JLabel existLbl = new JLabel("Already have an account? ");
        existLbl.setFont(createFont("Segoe UI", Font.PLAIN, 13));
        existLbl.setForeground(TEXT_MUTED);
        
        JButton loginLink = new JButton("Log In");
        loginLink.setFont(createFont("Segoe UI", Font.BOLD, 13));
        loginLink.setForeground(PRIMARY_COLOR);
        loginLink.setBorderPainted(false);
        loginLink.setContentAreaFilled(false);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addActionListener(e -> rightCardLayout.show(rightPanel, "LOGIN"));
        
        linkBox.add(existLbl);
        linkBox.add(loginLink);
        
        fGbc.gridy = 1;
        footerPanel.add(linkBox, fGbc);

        panel.add(footerPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void toggleRoleFields(ActionEvent e) {
        CardLayout cl = (CardLayout) ((JPanel) donorFieldsPanel.getParent()).getLayout();
        if (roleCombo.getSelectedIndex() == 0) {
            cl.show((JPanel) donorFieldsPanel.getParent(), "DONOR_CARD");
        } else {
            cl.show((JPanel) donorFieldsPanel.getParent(), "NGO_CARD");
        }
    }

    private void handleLogin(ActionEvent e) {
        String username = loginUserField.getText().trim();
        String password = new String(loginPassField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User authenticatedUser = dbManager.authenticateUser(username, password);

        if (authenticatedUser != null) {
            JOptionPane.showMessageDialog(this, "Login Successful!\n" + authenticatedUser.getWelcomeMessage(), "Success", JOptionPane.INFORMATION_MESSAGE);
            this.dispose();

            // Open dashboard based on role
            if ("DONOR".equalsIgnoreCase(authenticatedUser.getRole())) {
                SwingUtilities.invokeLater(() -> new DonorFrame((Donor) authenticatedUser).setVisible(true));
            } else if ("NGO".equalsIgnoreCase(authenticatedUser.getRole())) {
                SwingUtilities.invokeLater(() -> new NGOFrame((NGO) authenticatedUser).setVisible(true));
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister(ActionEvent e) {
        String username = regUserField.getText().trim();
        String password = new String(regPassField.getPassword()).trim();
        String name = regNameField.getText().trim();
        String contact = regContactField.getText().trim();
        String address = regAddressField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || name.isEmpty() || contact.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all core fields.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User newUser;
        if (roleCombo.getSelectedIndex() == 0) {
            // Donor
            String businessType = (String) businessTypeCombo.getSelectedItem();
            newUser = new Donor(0, username, password, name, contact, address, businessType);
        } else {
            // NGO
            String regNo = regNoField.getText().trim();
            int capacity = (Integer) capacitySpinner.getValue();

            if (regNo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please specify NGO Registration ID.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            newUser = new NGO(0, username, password, name, contact, address, regNo, capacity);
        }

        boolean success = dbManager.registerUser(newUser);

        if (success) {
            JOptionPane.showMessageDialog(this, "Registration Successful! You can now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            rightCardLayout.show(rightPanel, "LOGIN");
            loginUserField.setText(username);
            loginPassField.setText(password);
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists. Please choose a different one.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
