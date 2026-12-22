package org.bashaer.bashaerfoundationcharity.dao;

import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;
import org.bashaer.bashaerfoundationcharity.model.Payment;

import java.sql.*;

public class PaymentDao {

    private static Connection connect() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS payments (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "donation_id INTEGER NOT NULL REFERENCES donations(id) ON DELETE CASCADE, " +
                    "method TEXT NOT NULL, " +
                    "amount REAL NOT NULL, " +
                    "reference TEXT NOT NULL, " +
                    "status TEXT NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");
        }
        return conn;
    }

    public static void savePayment(int donationId, Payment payment) {
        String sql = "INSERT INTO payments (donation_id, method, amount, reference, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connect().prepareStatement(sql)) {
            pstmt.setInt(1, donationId);
            pstmt.setString(2, payment.method());
            pstmt.setDouble(3, payment.amount());
            pstmt.setString(4, payment.reference());
            pstmt.setString(5, payment.status());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to save payment: " + e.getMessage());
        }
    }

    public static void deleteByDonation(int donationId) {
        try (PreparedStatement pstmt = connect().prepareStatement("DELETE FROM payments WHERE donation_id = ?")) {
            pstmt.setInt(1, donationId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to delete payment: " + e.getMessage());
        }
    }

    // Returns null for in-kind donations and donations made before payments existed
    public static Payment findByDonation(int donationId) {
        try (PreparedStatement pstmt = connect().prepareStatement("SELECT * FROM payments WHERE donation_id = ?")) {
            pstmt.setInt(1, donationId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Payment(rs.getString("method"), rs.getDouble("amount"),
                        rs.getString("reference"), rs.getString("status"));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read payment: " + e.getMessage());
        }
        return null;
    }
}
