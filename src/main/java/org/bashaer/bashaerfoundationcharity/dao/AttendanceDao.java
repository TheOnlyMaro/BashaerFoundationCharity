package org.bashaer.bashaerfoundationcharity.dao;

import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class AttendanceDao {

    private static Connection connect() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS attendance (" +
                    "registration_id INTEGER PRIMARY KEY REFERENCES registrations(id), " +
                    "checked_in_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");
        }
        return conn;
    }

    // Returns false if the attendee is already checked in
    public static boolean checkIn(int registrationId) {
        String sql = "INSERT OR IGNORE INTO attendance (registration_id) VALUES (?)";
        try (PreparedStatement pstmt = connect().prepareStatement(sql)) {
            pstmt.setInt(1, registrationId);
            return pstmt.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Failed to check in: " + e.getMessage());
            return false;
        }
    }

    // Check-in time of every attendee who came, by registration id
    public static Map<Integer, String> getCheckIns() {
        Map<Integer, String> checkIns = new HashMap<>();
        String sql = "SELECT registration_id, datetime(checked_in_at, 'localtime') AS time FROM attendance";
        try (Statement stmt = connect().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                checkIns.put(rs.getInt("registration_id"), rs.getString("time"));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read attendance: " + e.getMessage());
        }
        return checkIns;
    }
}
