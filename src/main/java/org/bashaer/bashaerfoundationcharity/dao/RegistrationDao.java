package org.bashaer.bashaerfoundationcharity.dao;

import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;
import org.bashaer.bashaerfoundationcharity.model.Registration;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegistrationDao {

    private static Connection connect() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS registrations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "event_id INTEGER NOT NULL REFERENCES events(id), " +
                    "name TEXT NOT NULL, " +
                    "contact TEXT NOT NULL COLLATE NOCASE, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "UNIQUE (event_id, contact));");
        }
        return conn;
    }

    // Returns false if this contact is already registered for the event
    public static boolean register(int eventId, String name, String contact) {
        String sql = "INSERT INTO registrations (event_id, name, contact) SELECT ?, ?, ? " +
                "WHERE NOT EXISTS (SELECT 1 FROM registrations WHERE event_id = ? AND contact = ?)";
        try (PreparedStatement pstmt = connect().prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            pstmt.setString(2, name);
            pstmt.setString(3, contact);
            pstmt.setInt(4, eventId);
            pstmt.setString(5, contact);
            return pstmt.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Failed to register: " + e.getMessage());
            return false;
        }
    }

    public static void cancel(int registrationId) {
        try (PreparedStatement pstmt = connect().prepareStatement("DELETE FROM registrations WHERE id = ?")) {
            pstmt.setInt(1, registrationId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to cancel registration: " + e.getMessage());
        }
    }

    public static List<Registration> findByEvent(int eventId) {
        List<Registration> registrations = new ArrayList<>();
        try (PreparedStatement pstmt = connect().prepareStatement("SELECT * FROM registrations WHERE event_id = ? ORDER BY id")) {
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                registrations.add(new Registration(rs.getInt("id"), eventId, rs.getString("name"), rs.getString("contact")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read registrations: " + e.getMessage());
        }
        return registrations;
    }
}
