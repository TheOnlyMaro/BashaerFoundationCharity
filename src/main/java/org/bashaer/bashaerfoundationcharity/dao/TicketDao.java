package org.bashaer.bashaerfoundationcharity.dao;

import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;
import org.bashaer.bashaerfoundationcharity.model.Payment;
import org.bashaer.bashaerfoundationcharity.model.TicketType;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TicketDao {

    private static Connection connect() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS ticket_types (" +
                    "id INTEGER PRIMARY KEY, " +
                    "name TEXT UNIQUE NOT NULL, " +
                    "price REAL NOT NULL);");
            stmt.execute("INSERT OR IGNORE INTO ticket_types (id, name, price) VALUES " +
                    "(1, 'Free', 0), (2, 'Standard', 10), (3, 'VIP', 50);");

            // One ticket per registration, payment columns stay empty for free tickets
            stmt.execute("CREATE TABLE IF NOT EXISTS tickets (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "registration_id INTEGER UNIQUE NOT NULL REFERENCES registrations(id), " +
                    "ticket_type_id INTEGER NOT NULL REFERENCES ticket_types(id), " +
                    "price REAL NOT NULL, " +
                    "payment_method TEXT, " +
                    "payment_reference TEXT, " +
                    "payment_status TEXT, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");
        }
        return conn;
    }

    public static List<TicketType> getTicketTypes() {
        List<TicketType> types = new ArrayList<>();
        try (Statement stmt = connect().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM ticket_types ORDER BY price")) {
            while (rs.next()) {
                types.add(new TicketType(rs.getInt("id"), rs.getString("name"), rs.getDouble("price")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read ticket types: " + e.getMessage());
        }
        return types;
    }

    // Payment is null for free tickets
    public static void saveTicket(int registrationId, TicketType type, Payment payment) {
        String sql = "INSERT INTO tickets (registration_id, ticket_type_id, price, payment_method, payment_reference, payment_status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connect().prepareStatement(sql)) {
            pstmt.setInt(1, registrationId);
            pstmt.setInt(2, type.id());
            pstmt.setDouble(3, type.price());
            pstmt.setString(4, payment == null ? null : payment.method());
            pstmt.setString(5, payment == null ? null : payment.reference());
            pstmt.setString(6, payment == null ? null : payment.status());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to save ticket: " + e.getMessage());
        }
    }

    // Ticket number, type and payment status by registration id
    public static Map<Integer, String> getTickets() {
        Map<Integer, String> tickets = new HashMap<>();
        String sql = "SELECT t.*, tt.name FROM tickets t JOIN ticket_types tt ON tt.id = t.ticket_type_id";
        try (Statement stmt = connect().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String status = rs.getString("payment_status");
                tickets.put(rs.getInt("registration_id"), "#" + rs.getInt("id") + " " + rs.getString("name")
                        + (status == null ? "" : " (" + status + ")"));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read tickets: " + e.getMessage());
        }
        return tickets;
    }
}
