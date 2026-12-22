package org.bashaer.bashaerfoundationcharity.dao;

import org.bashaer.bashaerfoundationcharity.model.Beneficiary;
import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BeneficiaryDao {

    private static Connection connect() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS beneficiaries (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "contact TEXT, " +
                    "needs TEXT, " +
                    "progress TEXT DEFAULT 'Waiting');");
            stmt.execute("CREATE TABLE IF NOT EXISTS distributions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "beneficiary_id INTEGER REFERENCES beneficiaries(id), " +
                    "item TEXT NOT NULL, " +
                    "quantity INTEGER NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");
        }
        return conn;
    }

    private static void update(String sql, Object... params) {
        try (PreparedStatement pstmt = connect().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Beneficiary update failed: " + e.getMessage());
        }
    }

    public static void addBeneficiary(String name, String contact, String needs) {
        update("INSERT INTO beneficiaries (name, contact, needs) VALUES (?, ?, ?)", name, contact, needs);
    }

    public static void deleteBeneficiary(int id) {
        update("DELETE FROM distributions WHERE beneficiary_id = ?", id);
        update("DELETE FROM beneficiaries WHERE id = ?", id);
    }

    public static void updateProgress(int id, String progress) {
        update("UPDATE beneficiaries SET progress = ? WHERE id = ?", progress, id);
    }

    public static void recordDistribution(int beneficiaryId, String item, int quantity) {
        update("INSERT INTO distributions (beneficiary_id, item, quantity) VALUES (?, ?, ?)", beneficiaryId, item, quantity);
    }

    public static List<Beneficiary> getAllBeneficiaries() {
        List<Beneficiary> beneficiaries = new ArrayList<>();
        String sql = "SELECT b.*, COALESCE(SUM(d.quantity), 0) AS items FROM beneficiaries b " +
                "LEFT JOIN distributions d ON d.beneficiary_id = b.id GROUP BY b.id";
        try (Statement stmt = connect().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                beneficiaries.add(new Beneficiary(rs.getInt("id"), rs.getString("name"), rs.getString("contact"),
                        rs.getString("needs"), rs.getString("progress"), rs.getInt("items")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read beneficiaries: " + e.getMessage());
        }
        return beneficiaries;
    }
}
