package org.bashaer.bashaerfoundationcharity.dao;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.bashaer.bashaerfoundationcharity.model.CategoryItem;
import org.bashaer.bashaerfoundationcharity.model.DatabaseConnection;

import java.sql.*;

public class CategoryDao {

    public static ObservableList<CategoryItem> getAllCategories() {
        ObservableList<CategoryItem> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM donation_categories";
        Connection conn = DatabaseConnection.getInstance().getConnection();

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS donation_categories (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT UNIQUE NOT NULL, " +
                    "description TEXT, " +
                    "status TEXT DEFAULT 'ACTIVE', " +
                    "allocated_budget REAL DEFAULT 0.0, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");

            // Seed permanent required categories only if missing (INSERT OR IGNORE would still use up ids)
            stmt.execute("INSERT INTO donation_categories (name, description) " +
                    "SELECT 'Any/All', 'General unrestricted fund; acts as wildcard for reads and default destination' " +
                    "WHERE NOT EXISTS (SELECT 1 FROM donation_categories WHERE name = 'Any/All');");
            stmt.execute("INSERT INTO donation_categories (name, description) " +
                    "SELECT 'Other', 'Default placeholder for unclassified events and general contributions' " +
                    "WHERE NOT EXISTS (SELECT 1 FROM donation_categories WHERE name = 'Other');");
        } catch (SQLException e) {
            e.printStackTrace();
        }

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new CategoryItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Returns false if the name is already taken, "food" and "Food" count as the same name
    public static boolean addCategory(String name, String description) {
        String sql = "INSERT INTO donation_categories (name, description, status) SELECT ?, ?, 'ACTIVE' " +
                "WHERE NOT EXISTS (SELECT 1 FROM donation_categories WHERE name = ? COLLATE NOCASE)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, description);
            pstmt.setString(3, name);
            return pstmt.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Failed to add category: " + e.getMessage());
            return false;
        }
    }

    // Only the description, donations and events refer to a category by its name
    public static void updateDescription(int id, String description) {
        String sql = "UPDATE donation_categories SET description = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, description);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to update category: " + e.getMessage());
        }
    }

    // Returns false if the category is protected or still used by a donation or an event
    public static boolean deleteCategory(int id) {
        DonationDao.initializeTables();
        EventDao.initializeEventTable();
        String sql = "DELETE FROM donation_categories WHERE id = ? AND name NOT IN ('Any/All', 'Other') " +
                "AND name NOT IN (SELECT category FROM events) " +
                "AND NOT EXISTS (SELECT 1 FROM donations WHERE category = donation_categories.name)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() == 1;
        } catch (SQLException e) {
            System.err.println("Failed to delete category: " + e.getMessage());
            return false;
        }
    }
}