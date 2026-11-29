package com.bas.dao;

import com.bas.config.DatabaseConfig;
import com.bas.model.BookRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Customer Book Requests (demands for unavailable titles).
 */
public class BookRequestDAO {

    public boolean createRequest(BookRequest req) {
        String sql = "INSERT INTO book_requests (customer_id, customer_name, book_title, author, publisher, notes, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, req.getCustomerId());
            ps.setString(2, req.getCustomerName());
            ps.setString(3, req.getBookTitle());
            ps.setString(4, req.getAuthor());
            ps.setString(5, req.getPublisher());
            ps.setString(6, req.getNotes());
            ps.setString(7, req.getStatus() != null ? req.getStatus() : "PENDING");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<BookRequest> getAllRequests() {
        List<BookRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM book_requests ORDER BY id DESC";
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

    public List<BookRequest> getRequestsByCustomer(int customerId) {
        List<BookRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM book_requests WHERE customer_id = ? ORDER BY id DESC";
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

    public boolean updateStatus(int requestId, String newStatus) {
        String sql = "UPDATE book_requests SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getPendingCount() {
        String sql = "SELECT COUNT(*) FROM book_requests WHERE status = 'PENDING'";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private BookRequest mapRow(ResultSet rs) throws SQLException {
        return new BookRequest(
                rs.getInt("id"),
                rs.getInt("customer_id"),
                rs.getString("customer_name"),
                rs.getString("book_title"),
                rs.getString("author"),
                rs.getString("publisher"),
                rs.getString("notes"),
                rs.getString("status"),
                rs.getString("created_at")
        );
    }
}
