package com.foodwaste.database;

import com.foodwaste.models.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles database connections and queries using JDBC with SQLite.
 * Demonstrates Exception Handling and JDBC connectivity.
 */
public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:foodwaste.db";
    private static DatabaseManager instance;

    // Private constructor (Singleton pattern)
    private DatabaseManager() {
        initializeDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found in classpath. Ensure sqlite-jdbc jar is included.");
            e.printStackTrace();
        }
        return DriverManager.getConnection(DB_URL);
    }

    private void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Enable foreign keys
            stmt.execute("PRAGMA foreign_keys = ON;");

            // Create users table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "name TEXT NOT NULL," +
                    "contact TEXT NOT NULL," +
                    "address TEXT NOT NULL," +
                    "role TEXT NOT NULL," +
                    "business_type TEXT," + // for Donors
                    "registration_number TEXT," + // for NGOs
                    "capacity INTEGER" + // for NGOs
                    ");");

            // Create donations table
            stmt.execute("CREATE TABLE IF NOT EXISTS donations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "donor_id INTEGER NOT NULL," +
                    "food_item TEXT NOT NULL," +
                    "quantity REAL NOT NULL," +
                    "expiry_time TEXT NOT NULL," +
                    "pickup_location TEXT NOT NULL," +
                    "status TEXT NOT NULL," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY(donor_id) REFERENCES users(id) ON DELETE CASCADE" +
                    ");");

            // Create pickups table
            stmt.execute("CREATE TABLE IF NOT EXISTS pickups (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "donation_id INTEGER NOT NULL UNIQUE," +
                    "ngo_id INTEGER NOT NULL," +
                    "pickup_status TEXT NOT NULL," + // "ACCEPTED", "DELIVERED"
                    "action_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY(donation_id) REFERENCES donations(id) ON DELETE CASCADE," +
                    "FOREIGN KEY(ngo_id) REFERENCES users(id) ON DELETE CASCADE" +
                    ");");

            // Seed initial data if tables are empty
            seedInitialData(conn);

        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void seedInitialData(Connection conn) throws SQLException {
        // Check if users exist
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return; // Database already seeded
            }
        }

        System.out.println("Seeding database with default test data...");

        // Insert initial donors
        String insertUserSql = "INSERT INTO users (username, password, name, contact, address, role, business_type, registration_number, capacity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertUserSql)) {
            // Donor 1
            pstmt.setString(1, "donor1");
            pstmt.setString(2, "password"); // Hardcoded for simplicity in demo
            pstmt.setString(3, "The Royal Bistro");
            pstmt.setString(4, "+1-555-0199");
            pstmt.setString(5, "102 Gourmet Boulevard, Downtown");
            pstmt.setString(6, "DONOR");
            pstmt.setString(7, "Restaurant");
            pstmt.setNull(8, Types.VARCHAR);
            pstmt.setNull(9, Types.INTEGER);
            pstmt.executeUpdate();

            // Donor 2
            pstmt.setString(1, "donor2");
            pstmt.setString(2, "password");
            pstmt.setString(3, "Grand Plaza Hotel");
            pstmt.setString(4, "+1-555-0144");
            pstmt.setString(5, "55 Luxury Avenue, Mid-Town");
            pstmt.setString(6, "DONOR");
            pstmt.setString(7, "Hotel");
            pstmt.setNull(8, Types.VARCHAR);
            pstmt.setNull(9, Types.INTEGER);
            pstmt.executeUpdate();

            // NGO 1
            pstmt.setString(1, "ngo1");
            pstmt.setString(2, "password");
            pstmt.setString(3, "Feed the Needy Foundation");
            pstmt.setString(4, "+1-555-0900");
            pstmt.setString(5, "77 Charity Lane, Sector 4");
            pstmt.setString(6, "NGO");
            pstmt.setNull(7, Types.VARCHAR);
            pstmt.setString(8, "REG-77890-NY");
            pstmt.setInt(9, 500);
            pstmt.executeUpdate();

            // NGO 2
            pstmt.setString(1, "ngo2");
            pstmt.setString(2, "password");
            pstmt.setString(3, "Green Hope Food Bank");
            pstmt.setString(4, "+1-555-0811");
            pstmt.setString(5, "12 Hope Street, East District");
            pstmt.setString(6, "NGO");
            pstmt.setNull(7, Types.VARCHAR);
            pstmt.setString(8, "REG-12445-NGO");
            pstmt.setInt(9, 200);
            pstmt.executeUpdate();
        }

        // Insert initial donations
        String insertDonationSql = "INSERT INTO donations (donor_id, food_item, quantity, expiry_time, pickup_location, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertDonationSql)) {
            // Donation 1 (Pending)
            pstmt.setInt(1, 1); // The Royal Bistro
            pstmt.setString(2, "Surplus Fried Rice & Curry");
            pstmt.setDouble(3, 15.5); // 15.5 kg
            pstmt.setString(4, "Today 23:00");
            pstmt.setString(5, "Back door reception, 102 Gourmet Blvd");
            pstmt.setString(6, "PENDING");
            pstmt.setString(7, "2026-06-07 10:00:00");
            pstmt.executeUpdate();

            // Donation 2 (Pending)
            pstmt.setInt(1, 2); // Grand Plaza Hotel
            pstmt.setString(2, "Assorted Sandwiches & Baked Pastries");
            pstmt.setDouble(3, 8.0); // 8 kg
            pstmt.setString(4, "Today 18:30");
            pstmt.setString(5, "Banquet Hall Kitchen Dock, 55 Luxury Ave");
            pstmt.setString(6, "PENDING");
            pstmt.setString(7, "2026-06-07 11:30:00");
            pstmt.executeUpdate();

            // Donation 3 (Delivered)
            pstmt.setInt(1, 1);
            pstmt.setString(2, "Vegetable Pasta & Bread rolls");
            pstmt.setDouble(3, 12.0);
            pstmt.setString(4, "Yesterday 22:00");
            pstmt.setString(5, "102 Gourmet Blvd");
            pstmt.setString(6, "DELIVERED");
            pstmt.setString(7, "2026-06-06 09:00:00");
            pstmt.executeUpdate();
        }

        // Insert completed pickup for Donation 3
        String insertPickupSql = "INSERT INTO pickups (donation_id, ngo_id, pickup_status, action_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertPickupSql)) {
            pstmt.setInt(1, 3); // Donation 3
            pstmt.setInt(2, 3); // Feed the Needy Foundation (id 3 in users table)
            pstmt.setString(3, "DELIVERED");
            pstmt.setString(4, "2026-06-06 14:30:00");
            pstmt.executeUpdate();
        }
    }

    // --- USER MANAGEMENT FUNCTIONS ---

    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (username, password, name, contact, address, role, business_type, registration_number, capacity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword()); // Plaintext for demonstration ease
            pstmt.setString(3, user.getName());
            pstmt.setString(4, user.getContact());
            pstmt.setString(5, user.getAddress());
            pstmt.setString(6, user.getRole());

            if (user instanceof Donor) {
                pstmt.setString(7, ((Donor) user).getBusinessType());
                pstmt.setNull(8, Types.VARCHAR);
                pstmt.setNull(9, Types.INTEGER);
            } else if (user instanceof NGO) {
                pstmt.setNull(7, Types.VARCHAR);
                pstmt.setString(8, ((NGO) user).getRegistrationNumber());
                pstmt.setInt(9, ((NGO) user).getCapacity());
            }

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Registration failed: " + e.getMessage());
            return false;
        }
    }

    public User authenticateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String contact = rs.getString("contact");
                    String address = rs.getString("address");
                    String role = rs.getString("role");

                    if ("DONOR".equalsIgnoreCase(role)) {
                        String bType = rs.getString("business_type");
                        return new Donor(id, username, password, name, contact, address, bType);
                    } else if ("NGO".equalsIgnoreCase(role)) {
                        String regNo = rs.getString("registration_number");
                        int cap = rs.getInt("capacity");
                        return new NGO(id, username, password, name, contact, address, regNo, cap);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
        }
        return null;
    }

    // --- FOOD DONATION FUNCTIONS ---

    public boolean addDonation(Donation donation) {
        String sql = "INSERT INTO donations (donor_id, food_item, quantity, expiry_time, pickup_location, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, donation.getDonorId());
            pstmt.setString(2, donation.getFoodItem());
            pstmt.setDouble(3, donation.getQuantity());
            pstmt.setString(4, donation.getExpiryTime());
            pstmt.setString(5, donation.getPickupLocation());
            pstmt.setString(6, donation.getStatus());

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.err.println("Failed to add donation: " + e.getMessage());
            return false;
        }
    }

    public List<Donation> getPendingDonations() {
        List<Donation> list = new ArrayList<>();
        String sql = "SELECT d.*, u.name as donor_name FROM donations d " +
                     "JOIN users u ON d.donor_id = u.id " +
                     "WHERE d.status = 'PENDING' " +
                     "ORDER BY d.id DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Donation d = new Donation(
                        rs.getInt("id"),
                        rs.getInt("donor_id"),
                        rs.getString("donor_name"),
                        rs.getString("food_item"),
                        rs.getDouble("quantity"),
                        rs.getString("expiry_time"),
                        rs.getString("pickup_location"),
                        rs.getString("status"),
                        rs.getString("created_at")
                );
                list.add(d);
            }
        } catch (SQLException e) {
            System.err.println("Failed to load pending donations: " + e.getMessage());
        }
        return list;
    }

    public List<Donation> getDonationsByDonor(int donorId) {
        List<Donation> list = new ArrayList<>();
        String sql = "SELECT d.*, u.name as donor_name FROM donations d " +
                     "JOIN users u ON d.donor_id = u.id " +
                     "WHERE d.donor_id = ? " +
                     "ORDER BY d.id DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, donorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Donation d = new Donation(
                            rs.getInt("id"),
                            rs.getInt("donor_id"),
                            rs.getString("donor_name"),
                            rs.getString("food_item"),
                            rs.getDouble("quantity"),
                            rs.getString("expiry_time"),
                            rs.getString("pickup_location"),
                            rs.getString("status"),
                            rs.getString("created_at")
                    );
                    list.add(d);
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to load donations for donor: " + e.getMessage());
        }
        return list;
    }

    // --- NGO REQUEST AND PICKUP FUNCTIONS ---

    public boolean acceptDonation(int donationId, int ngoId) {
        Connection conn = null;
        PreparedStatement updateDonation = null;
        PreparedStatement insertPickup = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Transaction begins

            // 1. Update donation status to ACCEPTED
            String updateSql = "UPDATE donations SET status = 'ACCEPTED' WHERE id = ? AND status = 'PENDING'";
            updateDonation = conn.prepareStatement(updateSql);
            updateDonation.setInt(1, donationId);
            int rowsUpdated = updateDonation.executeUpdate();

            if (rowsUpdated == 0) {
                conn.rollback();
                return false; // Donation was not pending or doesn't exist
            }

            // 2. Insert record into pickups
            String insertSql = "INSERT INTO pickups (donation_id, ngo_id, pickup_status) VALUES (?, ?, 'ACCEPTED')";
            insertPickup = conn.prepareStatement(insertSql);
            insertPickup.setInt(1, donationId);
            insertPickup.setInt(2, ngoId);
            insertPickup.executeUpdate();

            conn.commit(); // Transaction succeeds
            return true;

        } catch (SQLException e) {
            System.err.println("Transaction failed to accept donation: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            try {
                if (updateDonation != null) updateDonation.close();
                if (insertPickup != null) insertPickup.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean confirmDelivery(int donationId) {
        Connection conn = null;
        PreparedStatement updateDonation = null;
        PreparedStatement updatePickup = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Transaction begins

            // 1. Update donation status to DELIVERED
            String updateDonationSql = "UPDATE donations SET status = 'DELIVERED' WHERE id = ? AND status = 'ACCEPTED'";
            updateDonation = conn.prepareStatement(updateDonationSql);
            updateDonation.setInt(1, donationId);
            int rows = updateDonation.executeUpdate();

            if (rows == 0) {
                conn.rollback();
                return false;
            }

            // 2. Update pickup status to DELIVERED
            String updatePickupSql = "UPDATE pickups SET pickup_status = 'DELIVERED', action_date = CURRENT_TIMESTAMP WHERE donation_id = ?";
            updatePickup = conn.prepareStatement(updatePickupSql);
            updatePickup.setInt(1, donationId);
            updatePickup.executeUpdate();

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Transaction failed to confirm delivery: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            try {
                if (updateDonation != null) updateDonation.close();
                if (updatePickup != null) updatePickup.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public List<Pickup> getPickupsByNGO(int ngoId) {
        List<Pickup> list = new ArrayList<>();
        String sql = "SELECT p.*, n.name as ngo_name, don.name as donor_name, d.food_item " +
                     "FROM pickups p " +
                     "JOIN donations d ON p.donation_id = d.id " +
                     "JOIN users n ON p.ngo_id = n.id " +
                     "JOIN users don ON d.donor_id = don.id " +
                     "WHERE p.ngo_id = ? " +
                     "ORDER BY p.id DESC";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, ngoId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Pickup p = new Pickup(
                            rs.getInt("id"),
                            rs.getInt("donation_id"),
                            rs.getInt("ngo_id"),
                            rs.getString("ngo_name"),
                            rs.getString("donor_name"),
                            rs.getString("food_item"),
                            rs.getString("pickup_status"),
                            rs.getString("action_date")
                    );
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to load pickups for NGO: " + e.getMessage());
        }
        return list;
    }

    // --- REPORT & METRIC FUNCTIONS ---

    public double getTotalFoodSaved() {
        String sql = "SELECT SUM(quantity) FROM donations WHERE status = 'DELIVERED'";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Failed to compute total food saved: " + e.getMessage());
        }
        return 0.0;
    }

    public int getSavedDonationsCount() {
        String sql = "SELECT COUNT(*) FROM donations WHERE status = 'DELIVERED'";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Failed to compute saved count: " + e.getMessage());
        }
        return 0;
    }

    public List<String[]> getDonationSummaryReport() {
        List<String[]> report = new ArrayList<>();
        String sql = "SELECT d.food_item, d.quantity, d.status, don.name as donor, IFNULL(ngo.name, 'N/A') as ngo, d.created_at " +
                     "FROM donations d " +
                     "JOIN users don ON d.donor_id = don.id " +
                     "LEFT JOIN pickups p ON p.donation_id = d.id " +
                     "LEFT JOIN users ngo ON p.ngo_id = ngo.id " +
                     "ORDER BY d.id DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                report.add(new String[]{
                        rs.getString("food_item"),
                        String.format("%.1f kg", rs.getDouble("quantity")),
                        rs.getString("status"),
                        rs.getString("donor"),
                        rs.getString("ngo"),
                        rs.getString("created_at")
                });
            }
        } catch (SQLException e) {
            System.err.println("Failed to build summary report: " + e.getMessage());
        }
        return report;
    }

    public List<String[]> getNgoImpactReport() {
        List<String[]> report = new ArrayList<>();
        String sql = "SELECT u.name as ngo_name, COUNT(p.id) as collections, SUM(d.quantity) as total_kg " +
                     "FROM users u " +
                     "JOIN pickups p ON u.id = p.ngo_id " +
                     "JOIN donations d ON p.donation_id = d.id " +
                     "WHERE p.pickup_status = 'DELIVERED' " +
                     "GROUP BY u.id " +
                     "ORDER BY total_kg DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                report.add(new String[]{
                        rs.getString("ngo_name"),
                        String.valueOf(rs.getInt("collections")),
                        String.format("%.1f kg", rs.getDouble("total_kg"))
                });
            }
        } catch (SQLException e) {
            System.err.println("Failed to load NGO impact report: " + e.getMessage());
        }
        return report;
    }
}
