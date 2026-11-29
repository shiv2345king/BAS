package com.bas.dao;

import com.bas.config.DatabaseConfig;
import com.bas.model.Feedback;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Customer Feedback & Ratings.
 * Corresponds to DFD 0.4 Manage feedback (0.4.1, 0.4.2, 0.4.3, 0.4.4).
 */
public class FeedbackDAO {

    public boolean addFeedback(Feedback fb) {
        // Validate rating range (0.4.2)
        if (fb.getRating() < 1 || fb.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5 stars.");
        }
        if (fb.getComments() == null || fb.getComments().trim().isEmpty()) {
            throw new IllegalArgumentException("Feedback comments cannot be empty.");
        }

        String sql = "INSERT INTO feedback (customer_id, customer_name, book_title, rating, comments) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fb.getCustomerId());
            ps.setString(2, fb.getCustomerName());
            ps.setString(3, fb.getBookTitle() != null ? fb.getBookTitle().trim() : "General Store Service");
            ps.setInt(4, fb.getRating());
            ps.setString(5, fb.getComments().trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Feedback> getAllFeedback() {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback ORDER BY id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Feedback> getFeedbackByCustomer(int customerId) {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE customer_id = ? ORDER BY id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public double getAverageRating() {
        String sql = "SELECT AVG(rating) FROM feedback";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private Feedback mapRow(ResultSet rs) throws SQLException {
        return new Feedback(
                rs.getInt("id"),
                rs.getInt("customer_id"),
                rs.getString("customer_name"),
                rs.getString("book_title"),
                rs.getInt("rating"),
                rs.getString("comments"),
                rs.getString("created_at")
        );
    }
}
