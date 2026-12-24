package org.bashaer.bashaerfoundationcharity.dao;

import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;
import org.bashaer.bashaerfoundationcharity.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Lookup tables for the roles and the dashboard tabs each role can see
public class RoleDao {

    private static Connection connect() throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS roles (" +
                    "id INTEGER PRIMARY KEY, " +
                    "name TEXT UNIQUE NOT NULL, " +
                    "needs_password INTEGER NOT NULL DEFAULT 0);");
            stmt.execute("CREATE TABLE IF NOT EXISTS role_tabs (" +
                    "role_id INTEGER NOT NULL REFERENCES roles(id), " +
                    "tab TEXT NOT NULL, " + // title of the tab in main_dashboard.fxml
                    "PRIMARY KEY (role_id, tab));");

            stmt.execute("INSERT OR IGNORE INTO roles (name, needs_password) VALUES ('Guest', 0), ('Volunteer', 0), ('Admin', 1);");

            // Only adds tabs that are not in the table yet, so changes made to the table are kept
            stmt.execute("INSERT INTO role_tabs (role_id, tab) " +
                    "SELECT r.id, d.column2 FROM (VALUES " +
                    "('Guest', 'Donor Portal'), ('Guest', 'Event Registration'), " +
                    "('Volunteer', 'Volunteer Portal'), ('Volunteer', 'Event Registration'), " +
                    "('Admin', 'Donor Portal'), ('Admin', 'Event Manager Portal'), ('Admin', 'Event Registration'), " +
                    "('Admin', 'Attendance'), ('Admin', 'Beneficiaries'), ('Admin', 'Volunteer Portal'), ('Admin', 'Volunteer Management'), " +
                    "('Admin', 'Messages'), ('Admin', 'Category Management (CRUD)'), ('Admin', 'Admin')" +
                    ") d JOIN roles r ON r.name = d.column1 " +
                    "WHERE d.column2 NOT IN (SELECT tab FROM role_tabs);");
        }
        return conn;
    }

    public static List<Role> getAllRoles() {
        List<Role> roles = new ArrayList<>();
        try (Statement stmt = connect().createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM roles ORDER BY id")) {
            while (rs.next()) {
                roles.add(new Role(rs.getInt("id"), rs.getString("name"), rs.getBoolean("needs_password")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read roles: " + e.getMessage());
        }
        return roles;
    }

    public static List<String> getTabs(int roleId) {
        List<String> tabs = new ArrayList<>();
        try (PreparedStatement pstmt = connect().prepareStatement("SELECT tab FROM role_tabs WHERE role_id = ?")) {
            pstmt.setInt(1, roleId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tabs.add(rs.getString("tab"));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read role tabs: " + e.getMessage());
        }
        return tabs;
    }
}
