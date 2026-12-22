package org.bashaer.bashaerfoundationcharity.dao;

import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;
import org.bashaer.bashaerfoundationcharity.model.Volunteer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VolunteerDao {

    private static Connection connect() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS volunteers (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "contact TEXT, " +
                    "skills TEXT, " +
                    "availability TEXT);");
            stmt.execute("CREATE TABLE IF NOT EXISTS volunteer_assignments (" +
                    "volunteer_id INTEGER REFERENCES volunteers(id), " +
                    "event_id INTEGER REFERENCES events(id), " +
                    "hours REAL DEFAULT 0, " +
                    "PRIMARY KEY (volunteer_id, event_id));");
        }
        return conn;
    }

    private static int update(String sql, Object... params) {
        try (PreparedStatement pstmt = connect().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Volunteer update failed: " + e.getMessage());
            return 0;
        }
    }

    public static void addVolunteer(String name, String contact, String skills, String availability) {
        update("INSERT INTO volunteers (name, contact, skills, availability) VALUES (?, ?, ?, ?)",
                name, contact, skills, availability);
    }

    public static void deleteVolunteer(int id) {
        update("DELETE FROM volunteer_assignments WHERE volunteer_id = ?", id);
        update("DELETE FROM volunteers WHERE id = ?", id);
    }

    public static boolean assignToEvent(int volunteerId, int eventId) {
        return update("INSERT OR IGNORE INTO volunteer_assignments (volunteer_id, event_id) VALUES (?, ?)",
                volunteerId, eventId) == 1;
    }

    public static boolean logHours(int volunteerId, int eventId, double hours) {
        return update("UPDATE volunteer_assignments SET hours = hours + ? WHERE volunteer_id = ? AND event_id = ?",
                hours, volunteerId, eventId) == 1;
    }

    // Matches the keyword against skills and availability, an empty keyword returns everyone
    public static List<Volunteer> findVolunteers(String keyword) {
        List<Volunteer> volunteers = new ArrayList<>();
        String sql = "SELECT v.*, COALESCE(SUM(a.hours), 0) AS hours FROM volunteers v " +
                "LEFT JOIN volunteer_assignments a ON a.volunteer_id = v.id " +
                "WHERE v.skills || ' ' || v.availability LIKE ? GROUP BY v.id";
        try (PreparedStatement pstmt = connect().prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                volunteers.add(new Volunteer(rs.getInt("id"), rs.getString("name"), rs.getString("contact"),
                        rs.getString("skills"), rs.getString("availability"), rs.getDouble("hours")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read volunteers: " + e.getMessage());
        }
        return volunteers;
    }
}
