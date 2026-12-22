package org.bashaer.bashaerfoundationcharity.dao;

import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;
import org.bashaer.bashaerfoundationcharity.model.Donation;
import org.bashaer.bashaerfoundationcharity.model.InKindDonation;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.AnonymousDonorDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.DonationDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.LogisticsFeeDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.decorator.ProcessingFeeCoveredDecorator;
import org.bashaer.bashaerfoundationcharity.pattern.factory.DonationFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DonationDao {

    private static void initializeTables() {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS donations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "donor_name TEXT NOT NULL, " +
                    "donation_type TEXT NOT NULL, " +
                    "category TEXT, " +
                    "base_amount REAL NOT NULL, " +
                    "amount REAL NOT NULL, " +
                    "item_description TEXT, " +
                    "quantity INTEGER DEFAULT 1, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");

            stmt.execute("CREATE TABLE IF NOT EXISTS modifiers (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "modifier_code TEXT UNIQUE NOT NULL, " +
                    "description TEXT, " +
                    "multiply_amount REAL DEFAULT 1.0, " +
                    "add_amount REAL DEFAULT 0.0);");

            stmt.execute("CREATE TABLE IF NOT EXISTS donation_modifiers (" +
                    "donation_id INTEGER, " +
                    "modifier_id INTEGER, " +
                    "PRIMARY KEY (donation_id, modifier_id), " +
                    "FOREIGN KEY (donation_id) REFERENCES donations(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY (modifier_id) REFERENCES modifiers(id));");

            stmt.execute("INSERT OR IGNORE INTO modifiers (modifier_code, description, multiply_amount, add_amount) VALUES " +
                    "('PROCESSING_FEE', '3% Processing Fee', 1.03, 0.0), " +
                    "('LOGISTICS_FEE', 'Flat Logistics Fee', 1.0, 15.0), " +
                    "('ANONYMOUS', 'Anonymous Donor Flag', 1.0, 0.0);");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static int saveDonation(Donation donation, double baseAmount, String category) {
        String insertDonationSQL = "INSERT INTO donations (donor_name, donation_type, category, base_amount, amount, item_description, quantity) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getInstance().getConnection();

        initializeTables();

        // 1. Unwrap Decorators to extract In-Kind metadata
        Donation baseDonation = donation.getBaseDonation();

        int donationId = -1;
        String itemDesc = null;
        int quantity = 1;

        if (baseDonation instanceof InKindDonation) {
            InKindDonation inKind = (InKindDonation) baseDonation;
            itemDesc = inKind.getItemDescription();
            quantity = inKind.getQuantity();
        }

        // 2. Insert Core Donation Record with Category
        try (PreparedStatement pstmt = conn.prepareStatement(insertDonationSQL, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, donation.getDonorName());
            pstmt.setString(2, donation.getDonationType());
            pstmt.setString(3, category);
            pstmt.setDouble(4, baseAmount);
            pstmt.setDouble(5, donation.getAmount());
            pstmt.setString(6, itemDesc);
            pstmt.setInt(7, quantity);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    donationId = rs.getInt(1);
                }
            }
            System.out.println("Donation saved successfully under category: " + category);
        } catch (SQLException e) {
            System.err.println("Failed to save donation: " + e.getMessage());
            return -1;
        }

        // 3. Link Applied Decorators in Junction Table
        if (donationId != -1) {
            checkAndLinkModifier(conn, donationId, donation, ProcessingFeeCoveredDecorator.class, "PROCESSING_FEE");
            checkAndLinkModifier(conn, donationId, donation, LogisticsFeeDecorator.class, "LOGISTICS_FEE");
            checkAndLinkModifier(conn, donationId, donation, AnonymousDonorDecorator.class, "ANONYMOUS");
        }
        return donationId;
    }

    private static void checkAndLinkModifier(Connection conn, int donationId, Donation donation, Class<?> decoratorClass, String code) {
        boolean isApplied = false;
        Donation curr = donation;
        while (curr instanceof DonationDecorator) {
            if (decoratorClass.isInstance(curr)) {
                isApplied = true;
                break;
            }
            curr = ((DonationDecorator) curr).getDecoratedDonation();
        }

        if (isApplied) {
            String sql = "INSERT OR IGNORE INTO donation_modifiers (donation_id, modifier_id) " +
                    "SELECT ?, id FROM modifiers WHERE modifier_code = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, donationId);
                pstmt.setString(2, code);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private static final String SELECT_DONATIONS =
            "SELECT d.*, datetime(d.created_at, 'localtime') AS local_date, " +
                    "GROUP_CONCAT(m.modifier_code) AS modifiers FROM donations d " +
                    "LEFT JOIN donation_modifiers dm ON d.id = dm.donation_id " +
                    "LEFT JOIN modifiers m ON dm.modifier_id = m.id ";

    public static List<Donation> getAllDonations() {
        initializeTables();
        List<Donation> donations = new ArrayList<>();
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_DONATIONS + "GROUP BY d.id")) {
            while (rs.next()) {
                donations.add(buildDonation(rs));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read donations: " + e.getMessage());
        }
        return donations;
    }

    public static void updateDonation(int id, double baseAmount, String category) {
        Donation donation = fetchById(id);
        if (donation == null) return;
        donation.getBaseDonation().setAmount(baseAmount); // decorators then recalculate the final amount

        String sql = "UPDATE donations SET base_amount = ?, amount = ?, category = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, baseAmount);
            pstmt.setDouble(2, donation.getAmount());
            pstmt.setString(3, category);
            pstmt.setInt(4, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to update donation: " + e.getMessage());
        }
    }

    public static void deleteDonation(int id) {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM donation_modifiers WHERE donation_id = " + id);
            stmt.executeUpdate("DELETE FROM donations WHERE id = " + id);
        } catch (SQLException e) {
            System.err.println("Failed to delete donation: " + e.getMessage());
        }
    }

    // Returns null if there is no donation with this id
    public static Donation fetchById(int id) {
        initializeTables();
        String sql = SELECT_DONATIONS + "WHERE d.id = ? GROUP BY d.id";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? buildDonation(rs) : null;
            }
        } catch (SQLException e) {
            System.err.println("Failed to fetch donation: " + e.getMessage());
            return null;
        }
    }

    // Rebuilds the donation object and its decorators from a stored row
    private static Donation buildDonation(ResultSet rs) throws SQLException {
        String type = "Monetary Funds".equals(rs.getString("donation_type")) ? "monetary" : "inkind";
        Donation donation = DonationFactory.createDonation(type, rs.getDouble("base_amount"),
                rs.getString("donor_name"), rs.getString("item_description"), rs.getInt("quantity"));
        donation.setAmount(rs.getDouble("base_amount"));
        donation.setRecordInfo(rs.getInt("id"), rs.getString("category"), rs.getString("local_date"));

        String modifiers = rs.getString("modifiers") == null ? "" : rs.getString("modifiers");
        if (modifiers.contains("ANONYMOUS")) donation = new AnonymousDonorDecorator(donation);
        if (modifiers.contains("PROCESSING_FEE")) donation = new ProcessingFeeCoveredDecorator(donation);
        if (modifiers.contains("LOGISTICS_FEE")) donation = new LogisticsFeeDecorator(donation);
        return donation;
    }

    public static void readDonations() {
        String sql = "SELECT d.*, GROUP_CONCAT(m.modifier_code) as modifiers " +
                "FROM donations d " +
                "LEFT JOIN donation_modifiers dm ON d.id = dm.donation_id " +
                "LEFT JOIN modifiers m ON dm.modifier_id = m.id " +
                "GROUP BY d.id";
        Connection conn = DatabaseConnection.getInstance().getConnection();

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id") +
                        ", Donor: " + rs.getString("donor_name") +
                        ", Type: " + rs.getString("donation_type") +
                        ", Category: " + rs.getString("category") +
                        ", Qty: " + rs.getInt("quantity") +
                        ", Desc: " + (rs.getString("item_description") != null ? rs.getString("item_description") : "N/A") +
                        ", Final: $" + rs.getDouble("amount") +
                        ", Modifiers: " + (rs.getString("modifiers") != null ? rs.getString("modifiers") : "None"));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read donations: " + e.getMessage());
        }
    }
}