package com.bas.dao;

import com.bas.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Period-Based Sales Reports & Analytics.
 * Corresponds to DFD 0.6 Sales Reports (0.6.1, 0.6.2, 0.6.3).
 */
public class ReportDAO {

    public static class SalesReportSummary {
        private String startDate;
        private String endDate;
        private int totalOrders;
        private int totalBooksSold;
        private double totalRevenue;
        private List<SalesReportRow> rows = new ArrayList<>();

        public SalesReportSummary(String startDate, String endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
        }

        public String getStartDate() { return startDate; }
        public String getEndDate() { return endDate; }
        public int getTotalOrders() { return totalOrders; }
        public void setTotalOrders(int totalOrders) { this.totalOrders = totalOrders; }
        public int getTotalBooksSold() { return totalBooksSold; }
        public void setTotalBooksSold(int totalBooksSold) { this.totalBooksSold = totalBooksSold; }
        public double getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }
        public List<SalesReportRow> getRows() { return rows; }
        public void addRow(SalesReportRow row) { this.rows.add(row); }
    }

    public static class SalesReportRow {
        private String orderNumber;
        private String date;
        private String customerName;
        private String bookTitle;
        private int quantity;
        private double unitPrice;
        private double subtotal;
        private String paymentMode;

        public SalesReportRow(String orderNumber, String date, String customerName, String bookTitle, int quantity, double unitPrice, double subtotal, String paymentMode) {
            this.orderNumber = orderNumber;
            this.date = date;
            this.customerName = customerName;
            this.bookTitle = bookTitle;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.subtotal = subtotal;
            this.paymentMode = paymentMode;
        }

        public String getOrderNumber() { return orderNumber; }
        public String getDate() { return date; }
        public String getCustomerName() { return customerName; }
        public String getBookTitle() { return bookTitle; }
        public int getQuantity() { return quantity; }
        public double getUnitPrice() { return unitPrice; }
        public double getSubtotal() { return subtotal; }
        public String getPaymentMode() { return paymentMode; }
    }

    public static class TopBookStat {
        private String title;
        private int totalQuantitySold;
        private double totalRevenue;

        public TopBookStat(String title, int totalQuantitySold, double totalRevenue) {
            this.title = title;
            this.totalQuantitySold = totalQuantitySold;
            this.totalRevenue = totalRevenue;
        }

        public String getTitle() { return title; }
        public int getTotalQuantitySold() { return totalQuantitySold; }
        public double getTotalRevenue() { return totalRevenue; }
    }

    /**
     * DFD 0.6: Generate sales report for user-specified date range or period.
     */
    public SalesReportSummary generateSalesReport(String startDate, String endDate) {
        SalesReportSummary summary = new SalesReportSummary(startDate, endDate);
        StringBuilder sql = new StringBuilder(
                "SELECT o.order_number, o.created_at, o.customer_name, oi.book_title, oi.quantity, oi.unit_price, oi.subtotal, o.payment_mode "
                        + "FROM orders o "
                        + "JOIN order_items oi ON o.id = oi.order_id "
                        + "WHERE o.payment_status = 'COMPLETED' "
        );

        List<Object> params = new ArrayList<>();
        if (startDate != null && !startDate.trim().isEmpty()) {
            sql.append("AND date(o.created_at) >= date(?) ");
            params.add(startDate.trim());
        }
        if (endDate != null && !endDate.trim().isEmpty()) {
            sql.append("AND date(o.created_at) <= date(?) ");
            params.add(endDate.trim());
        }

        sql.append("ORDER BY o.created_at DESC");

        int totalOrdersCount = 0;
        int totalBooksCount = 0;
        double revenueSum = 0.0;
        Map<String, Boolean> distinctOrders = new HashMap<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String orderNo = rs.getString("order_number");
                    String date = rs.getString("created_at");
                    String customer = rs.getString("customer_name");
                    String bookTitle = rs.getString("book_title");
                    int qty = rs.getInt("quantity");
                    double unitPrice = rs.getDouble("unit_price");
                    double subtotal = rs.getDouble("subtotal");
                    String payMode = rs.getString("payment_mode");

                    distinctOrders.put(orderNo, true);
                    totalBooksCount += qty;
                    revenueSum += subtotal;

                    summary.addRow(new SalesReportRow(orderNo, date, customer, bookTitle, qty, unitPrice, subtotal, payMode));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        summary.setTotalOrders(distinctOrders.size());
        summary.setTotalBooksSold(totalBooksCount);
        summary.setTotalRevenue(revenueSum);

        return summary;
    }

    public List<TopBookStat> getTopSellingBooks(int limit) {
        List<TopBookStat> list = new ArrayList<>();
        String sql = "SELECT oi.book_title, SUM(oi.quantity) AS total_qty, SUM(oi.subtotal) AS total_rev "
                + "FROM order_items oi "
                + "JOIN orders o ON o.id = oi.order_id "
                + "WHERE o.payment_status = 'COMPLETED' "
                + "GROUP BY oi.book_title "
                + "ORDER BY total_qty DESC "
                + "LIMIT ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TopBookStat(
                            rs.getString("book_title"),
                            rs.getInt("total_qty"),
                            rs.getDouble("total_rev")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Revenue per day for the last {@code days} days, ending on the most recent sale date
     * (so the chart is never empty just because the PC clock differs from the data).
     */
    public java.util.LinkedHashMap<String, Double> getDailyRevenue(int days) {
        java.util.TreeMap<java.time.LocalDate, Double> raw = new java.util.TreeMap<>();
        String sql = "SELECT date(created_at) AS d, SUM(total_amount) AS rev FROM orders "
                + "WHERE payment_status = 'COMPLETED' GROUP BY date(created_at) ORDER BY d";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String d = rs.getString("d");
                if (d != null) raw.put(java.time.LocalDate.parse(d), rs.getDouble("rev"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        java.util.LinkedHashMap<String, Double> out = new java.util.LinkedHashMap<>();
        if (raw.isEmpty()) return out;
        java.time.LocalDate last = raw.lastKey();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("d MMM", java.util.Locale.ENGLISH);
        for (int i = days - 1; i >= 0; i--) {
            java.time.LocalDate d = last.minusDays(i);
            out.put(d.format(fmt), raw.getOrDefault(d, 0.0));
        }
        return out;
    }
}
