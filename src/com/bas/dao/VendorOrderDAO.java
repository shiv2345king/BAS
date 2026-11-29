package com.bas.dao;

import com.bas.config.DatabaseConfig;
import com.bas.model.VendorOrder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Data Access Object for Vendor Supply & Deliveries.
 * Corresponds to DFD 0.5 (0.5.1, 0.5.2, 0.5.3, 0.5.4).
 */
public class VendorOrderDAO {

    public boolean createVendorOrder(VendorOrder vo) {
        String sql = "INSERT INTO vendor_orders (vendor_id, vendor_name, book_id, book_title, quantity, unit_price, total_cost, status, invoice_number) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING', ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vo.getVendorId());
            ps.setString(2, vo.getVendorName());
            ps.setInt(3, vo.getBookId());
            ps.setString(4, vo.getBookTitle());
            ps.setInt(5, vo.getQuantity());
            ps.setDouble(6, vo.getUnitPrice());
            ps.setDouble(7, vo.getTotalCost());
            ps.setString(8, vo.getInvoiceNumber() != null ? vo.getInvoiceNumber() : "");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<VendorOrder> getAllVendorOrders() {
        List<VendorOrder> list = new ArrayList<>();
        String sql = "SELECT * FROM vendor_orders ORDER BY id DESC";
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

    public List<VendorOrder> getOrdersByVendor(int vendorId) {
        List<VendorOrder> list = new ArrayList<>();
        String sql = "SELECT * FROM vendor_orders WHERE vendor_id = ? ORDER BY id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vendorId);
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

    /**
     * DFD 0.5.3 & 0.5.4:
     * Vendor confirms delivery -> generates invoice bill -> updates inventory automatically!
     */
    public synchronized boolean confirmDeliveryAndIncrementStock(int vendorOrderId, String invoiceNum) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Get vendor order details
            int bookId = -1;
            int quantity = 0;
            String status = null;
            String getVoSql = "SELECT book_id, quantity, status FROM vendor_orders WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(getVoSql)) {
                ps.setInt(1, vendorOrderId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        bookId = rs.getInt("book_id");
                        quantity = rs.getInt("quantity");
                        status = rs.getString("status");
                    }
                }
            }

            if (status == null) {
                conn.rollback();
                throw new SQLException("Vendor order #" + vendorOrderId + " not found!");
            }

            if ("DELIVERED".equalsIgnoreCase(status)) {
                conn.rollback();
                throw new SQLException("This supply order is already marked as DELIVERED!");
            }

            String deliveredTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

            // 2. Mark vendor order as DELIVERED and set invoice number (0.5.3)
            String updateVoSql = "UPDATE vendor_orders SET status = 'DELIVERED', invoice_number = ?, delivered_at = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateVoSql)) {
                ps.setString(1, invoiceNum);
                ps.setString(2, deliveredTime);
                ps.setInt(3, vendorOrderId);
                ps.executeUpdate();
            }

            // 3. Update inventory: increment stock automatically (0.5.4)
            if (bookId > 0) {
                String updateStockSql = "UPDATE books SET stock_quantity = stock_quantity + ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updateStockSql)) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, bookId);
                    ps.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public int getPendingSupplyCount(int vendorId) {
        String sql = vendorId > 0
                ? "SELECT COUNT(*) FROM vendor_orders WHERE vendor_id = ? AND status = 'PENDING'"
                : "SELECT COUNT(*) FROM vendor_orders WHERE status = 'PENDING'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (vendorId > 0) {
                ps.setInt(1, vendorId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private VendorOrder mapRow(ResultSet rs) throws SQLException {
        return new VendorOrder(
                rs.getInt("id"),
                rs.getInt("vendor_id"),
                rs.getString("vendor_name"),
                rs.getInt("book_id"),
                rs.getString("book_title"),
                rs.getInt("quantity"),
                rs.getDouble("unit_price"),
                rs.getDouble("total_cost"),
                rs.getString("status"),
                rs.getString("invoice_number"),
                rs.getString("created_at"),
                rs.getString("delivered_at")
        );
    }
}
