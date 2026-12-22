package org.bashaer.bashaerfoundationcharity.dao;

import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDao {

    private static Connection connect() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS messages (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "channel TEXT NOT NULL, " +
                    "recipient TEXT NOT NULL, " +
                    "body TEXT NOT NULL, " +
                    "sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");
        }
        return conn;
    }

    public static void saveMessage(String channel, String recipient, String body) {
        String sql = "INSERT INTO messages (channel, recipient, body) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connect().prepareStatement(sql)) {
            pstmt.setString(1, channel);
            pstmt.setString(2, recipient);
            pstmt.setString(3, body);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to save message: " + e.getMessage());
        }
    }

    // Newest first
    public static List<String> getHistory() {
        List<String> history = new ArrayList<>();
        try (Statement stmt = connect().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT *, datetime(sent_at, 'localtime') AS local_time FROM messages ORDER BY id DESC")) {
            while (rs.next()) {
                history.add(rs.getString("local_time") + "  " + rs.getString("channel") + " to "
                        + rs.getString("recipient") + ": " + rs.getString("body"));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read messages: " + e.getMessage());
        }
        return history;
    }
}
