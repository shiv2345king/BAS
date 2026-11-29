package com.bas.dao;

import com.bas.config.DatabaseConfig;
import com.bas.model.Order;
import com.bas.model.OrderItem;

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
 * Data Access Object for Orders, Sales, and Invoicing.
 * Corresponds to DFD 0.3 Process Order (0.3.1, 0.3.2, 0.3.3, 0.3.4).
 */
public class OrderDAO {

    public synchronized boolean processOrderTransaction(Order order) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // Begin transaction

            // 1. Verify availability of every book item (0.3.2)
            String checkStockSql = "SELECT stock_quantity, title FROM books WHERE id = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(checkStockSql)) {
                for (OrderItem item : order.getItems()) {
                    psCheck.setInt(1, item.getBookId());
                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (rs.next()) {
                            int stock = rs.getInt("stock_quantity");
                            if (stock < item.getQuantity()) {
                                conn.rollback();
                                throw new SQLException("Insufficient stock for: " + rs.getString("title") + " (Available: " + stock + ", Requested: " + item.getQuantity() + ")");
                            }
                        } else {
                            conn.rollback();
                            throw new SQLException("Book with ID " + item.getBookId() + " not found!");
                        }
                    }
                }
            }

            // 2. Generate Order Number if not provided
            if (order.getOrderNumber() == null || order.getOrderNumber().trim().isEmpty()) {
                String timestamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
                order.setOrderNumber("ORD-" + timestamp);
            }

            // 3. Insert into orders table (0.3.3)
            String insertOrderSql = "INSERT INTO orders (order_number, customer_id, customer_name, total_amount, payment_mode, payment_status) VALUES (?, ?, ?, ?, ?, ?)";
            int generatedOrderId = -1;
            try (PreparedStatement psOrder = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                psOrder.setString(1, order.getOrderNumber());
                psOrder.setInt(2, order.getCustomerId());
                psOrder.setString(3, order.getCustomerName());
                psOrder.setDouble(4, order.getTotalAmount());
                psOrder.setString(5, order.getPaymentMode());
                psOrder.setString(6, order.getPaymentStatus());
                psOrder.executeUpdate();

                try (ResultSet gk = psOrder.getGeneratedKeys()) {
                    if (gk.next()) {
                        generatedOrderId = gk.getInt(1);
                        order.setId(generatedOrderId);
                    }
                }
            }

            // 4. Insert order items & decrement stock (0.3.3)
            String insertItemSql = "INSERT INTO order_items (order_id, book_id, book_title, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
            String updateStockSql = "UPDATE books SET stock_quantity = stock_quantity - ? WHERE id = ?";

            try (PreparedStatement psItem = conn.prepareStatement(insertItemSql);
                 PreparedStatement psStock = conn.prepareStatement(updateStockSql)) {
                for (OrderItem item : order.getItems()) {
                    item.setOrderId(generatedOrderId);

                    psItem.setInt(1, generatedOrderId);
                    psItem.setInt(2, item.getBookId());
                    psItem.setString(3, item.getBookTitle());
                    psItem.setInt(4, item.getQuantity());
                    psItem.setDouble(5, item.getUnitPrice());
                    psItem.setDouble(6, item.getSubtotal());
                    psItem.executeUpdate();

                    psStock.setInt(1, item.getQuantity());
                    psStock.setInt(2, item.getBookId());
                    psStock.executeUpdate();
                }
            }

            conn.commit(); // Commit transaction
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

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY id DESC";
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

    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY id DESC";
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

    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> list = new ArrayList<>();
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(
                            rs.getInt("id"),
                            rs.getInt("order_id"),
                            rs.getInt("book_id"),
                            rs.getString("book_title"),
                            rs.getInt("quantity"),
                            rs.getDouble("unit_price"),
                            rs.getDouble("subtotal")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Order getOrderById(int orderId) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapRow(rs);
                    order.setItems(getOrderItems(orderId));
                    return order;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE payment_status = 'COMPLETED'";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public int getTotalSalesCount() {
        String sql = "SELECT COUNT(*) FROM orders WHERE payment_status = 'COMPLETED'";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("id"),
                rs.getString("order_number"),
                rs.getInt("customer_id"),
                rs.getString("customer_name"),
                rs.getDouble("total_amount"),
                rs.getString("payment_mode"),
                rs.getString("payment_status"),
                rs.getString("created_at")
        );
    }
}
