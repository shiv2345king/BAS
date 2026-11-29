package com.bas.config;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * SQLite JDBC Database Connection & Schema Manager.
 * Compatible with DB Browser for SQLite.
 */
public class DatabaseConfig {

    private static final String DB_DIR = "data";
    private static final String DB_FILE = "data/bookshop.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_FILE;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found in classpath: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        ensureDataDirectoryExists();
        return DriverManager.getConnection(DB_URL);
    }

    private static void ensureDataDirectoryExists() {
        File dir = new File(DB_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static void initializeDatabase() {
        ensureDataDirectoryExists();

        String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "username TEXT UNIQUE NOT NULL, "
                + "password TEXT NOT NULL, "
                + "full_name TEXT NOT NULL, "
                + "role TEXT NOT NULL, " // SHOP_OWNER, SHOPKEEPER, CUSTOMER, VENDOR
                + "email TEXT, "
                + "phone TEXT, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ");";

        String createBooksTable = "CREATE TABLE IF NOT EXISTS books ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "isbn TEXT UNIQUE NOT NULL, "
                + "title TEXT NOT NULL, "
                + "author TEXT NOT NULL, "
                + "publisher TEXT NOT NULL, "
                + "category TEXT NOT NULL, "
                + "price REAL NOT NULL, "
                + "stock_quantity INTEGER NOT NULL DEFAULT 0, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ");";

        String createOrdersTable = "CREATE TABLE IF NOT EXISTS orders ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "order_number TEXT UNIQUE NOT NULL, "
                + "customer_id INTEGER, "
                + "customer_name TEXT NOT NULL, "
                + "total_amount REAL NOT NULL, "
                + "payment_mode TEXT NOT NULL, " // CASH, CARD, UPI
                + "payment_status TEXT NOT NULL, " // COMPLETED, PENDING
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(customer_id) REFERENCES users(id)"
                + ");";

        String createOrderItemsTable = "CREATE TABLE IF NOT EXISTS order_items ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "order_id INTEGER NOT NULL, "
                + "book_id INTEGER NOT NULL, "
                + "book_title TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "unit_price REAL NOT NULL, "
                + "subtotal REAL NOT NULL, "
                + "FOREIGN KEY(order_id) REFERENCES orders(id) ON DELETE CASCADE, "
                + "FOREIGN KEY(book_id) REFERENCES books(id)"
                + ");";

        String createBookRequestsTable = "CREATE TABLE IF NOT EXISTS book_requests ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "customer_id INTEGER NOT NULL, "
                + "customer_name TEXT NOT NULL, "
                + "book_title TEXT NOT NULL, "
                + "author TEXT NOT NULL, "
                + "publisher TEXT, "
                + "notes TEXT, "
                + "status TEXT DEFAULT 'PENDING', " // PENDING, ORDERED_FROM_VENDOR, FULFILLED, REJECTED
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(customer_id) REFERENCES users(id)"
                + ");";

        String createVendorOrdersTable = "CREATE TABLE IF NOT EXISTS vendor_orders ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "vendor_id INTEGER NOT NULL, "
                + "vendor_name TEXT NOT NULL, "
                + "book_id INTEGER, "
                + "book_title TEXT NOT NULL, "
                + "quantity INTEGER NOT NULL, "
                + "unit_price REAL NOT NULL, "
                + "total_cost REAL NOT NULL, "
                + "status TEXT DEFAULT 'PENDING', " // PENDING, DELIVERED, CANCELLED
                + "invoice_number TEXT, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "delivered_at TIMESTAMP, "
                + "FOREIGN KEY(vendor_id) REFERENCES users(id)"
                + ");";

        String createFeedbackTable = "CREATE TABLE IF NOT EXISTS feedback ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "customer_id INTEGER NOT NULL, "
                + "customer_name TEXT NOT NULL, "
                + "book_title TEXT, "
                + "rating INTEGER NOT NULL CHECK(rating >= 1 AND rating <= 5), "
                + "comments TEXT NOT NULL, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(customer_id) REFERENCES users(id)"
                + ");";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createBooksTable);
            stmt.execute(createOrdersTable);
            stmt.execute(createOrderItemsTable);
            stmt.execute(createBookRequestsTable);
            stmt.execute(createVendorOrdersTable);
            stmt.execute(createFeedbackTable);

            seedInitialData(conn);
        } catch (SQLException e) {
            System.err.println("Error initializing database schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void seedInitialData(Connection conn) throws SQLException {
        // 1. Seed Users if not present
        String checkUsers = "SELECT COUNT(*) FROM users";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(checkUsers)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertUser = "INSERT INTO users (username, password, full_name, role, email, phone) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertUser)) {
                    // Shop Owner (Shirshendu Podder)
                    ps.setString(1, "owner");
                    ps.setString(2, "owner123");
                    ps.setString(3, "Shirshendu Podder (Shop Owner)");
                    ps.setString(4, "SHOP_OWNER");
                    ps.setString(5, "owner@bookshop.com");
                    ps.setString(6, "+91 98301 11222");
                    ps.executeUpdate();

                    // Shopkeeper (Shougata Sikder)
                    ps.setString(1, "shopkeeper");
                    ps.setString(2, "keeper123");
                    ps.setString(3, "Shougata Sikder (Shopkeeper)");
                    ps.setString(4, "SHOPKEEPER");
                    ps.setString(5, "keeper@bookshop.com");
                    ps.setString(6, "+91 98302 33445");
                    ps.executeUpdate();

                    // Customer (Shiladitya Saha)
                    ps.setString(1, "customer");
                    ps.setString(2, "cust123");
                    ps.setString(3, "Shiladitya Saha (Customer)");
                    ps.setString(4, "CUSTOMER");
                    ps.setString(5, "shiladitya@gmail.com");
                    ps.setString(6, "+91 98303 55667");
                    ps.executeUpdate();

                    // Vendor (Shivam Gupta)
                    ps.setString(1, "vendor");
                    ps.setString(2, "vendor123");
                    ps.setString(3, "Shivam Gupta (Eastern Book Distributors)");
                    ps.setString(4, "VENDOR");
                    ps.setString(5, "shivam.vendor@easternbooks.com");
                    ps.setString(6, "+91 98304 77889");
                    ps.executeUpdate();
                }
            }
        }

        // 2. Seed Books if empty
        String checkBooks = "SELECT COUNT(*) FROM books";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(checkBooks)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertBook = "INSERT INTO books (isbn, title, author, publisher, category, price, stock_quantity) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertBook)) {
                    Object[][] seedBooks = {
                        {"978-0132350884", "Clean Code", "Robert C. Martin", "Prentice Hall", "Computer Science", 650.00, 25},
                        {"978-0201633610", "Design Patterns: Elements of Reusable Object-Oriented Software", "Erich Gamma et al.", "Addison-Wesley", "Software Engineering", 820.00, 18},
                        {"978-0134685991", "Effective Java (3rd Edition)", "Joshua Bloch", "Addison-Wesley", "Programming", 750.00, 30},
                        {"978-0262033848", "Introduction to Algorithms (CLRS)", "Thomas H. Cormen", "MIT Press", "Computer Science", 1250.00, 15},
                        {"978-0131103627", "The C Programming Language", "Brian W. Kernighan & Dennis Ritchie", "Prentice Hall", "Computer Science", 420.00, 20},
                        {"978-0321573513", "Algorithms (4th Edition)", "Robert Sedgewick & Kevin Wayne", "Addison-Wesley", "Algorithms", 890.00, 12},
                        {"978-0596007126", "Head First Design Patterns", "Eric Freeman & Elisabeth Robson", "O'Reilly", "Software Engineering", 680.00, 22},
                        {"978-1449373320", "Designing Data-Intensive Applications", "Martin Kleppmann", "O'Reilly", "Database & Systems", 990.00, 14},
                        {"978-0062316097", "Sapiens: A Brief History of Humankind", "Yuval Noah Harari", "Harper", "Non-Fiction", 499.00, 40},
                        {"978-0743273565", "The Great Gatsby", "F. Scott Fitzgerald", "Scribner", "Literature", 299.00, 35},
                        {"978-0451524935", "1984", "George Orwell", "Signet Classic", "Fiction", 350.00, 28},
                        {"978-0143424123", "Wings of Fire", "A.P.J. Abdul Kalam", "Universities Press", "Biography", 380.00, 50}
                    };

                    for (Object[] b : seedBooks) {
                        ps.setString(1, (String) b[0]);
                        ps.setString(2, (String) b[1]);
                        ps.setString(3, (String) b[2]);
                        ps.setString(4, (String) b[3]);
                        ps.setString(5, (String) b[4]);
                        ps.setDouble(6, (Double) b[5]);
                        ps.setInt(7, (Integer) b[6]);
                        ps.executeUpdate();
                    }
                }
            }
        }

        // 3. Seed Sample Book Requests & Feedback if empty
        String checkReq = "SELECT COUNT(*) FROM book_requests";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(checkReq)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertReq = "INSERT INTO book_requests (customer_id, customer_name, book_title, author, publisher, notes, status) VALUES "
                        + "(3, 'Shiladitya Saha (Customer)', 'Operating System Concepts (Dinosaur Book)', 'Silberschatz, Galvin, Gagne', 'Wiley', 'Required for Semester 5 OS Lab', 'PENDING'), "
                        + "(3, 'Shiladitya Saha (Customer)', 'Artificial Intelligence: A Modern Approach', 'Stuart Russell & Peter Norvig', 'Pearson', 'Urgent exam reference book', 'ORDERED_FROM_VENDOR');";
                stmt.executeUpdate(insertReq);
            }
        }

        String checkVend = "SELECT COUNT(*) FROM vendor_orders";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(checkVend)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertVO = "INSERT INTO vendor_orders (vendor_id, vendor_name, book_id, book_title, quantity, unit_price, total_cost, status, invoice_number) VALUES "
                        + "(4, 'Shivam Gupta (Eastern Book Distributors)', 1, 'Clean Code', 20, 480.00, 9600.00, 'PENDING', 'INV-2026-001'), "
                        + "(4, 'Shivam Gupta (Eastern Book Distributors)', 3, 'Effective Java (3rd Edition)', 15, 550.00, 8250.00, 'DELIVERED', 'INV-2026-002');";
                stmt.executeUpdate(insertVO);
            }
        }

        String checkFeedback = "SELECT COUNT(*) FROM feedback";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(checkFeedback)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertFb = "INSERT INTO feedback (customer_id, customer_name, book_title, rating, comments) VALUES "
                        + "(3, 'Shiladitya Saha (Customer)', 'Clean Code', 5, 'Exceptional book! Arrived in pristine condition. Highly recommended for every developer.'), "
                        + "(3, 'Shiladitya Saha (Customer)', 'Introduction to Algorithms (CLRS)', 4, 'Very helpful reference for college exams. Fast delivery at the bookshop.');";
                stmt.executeUpdate(insertFb);
            }
        }

        // 4. Seed initial completed order for reports
        String checkOrders = "SELECT COUNT(*) FROM orders";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(checkOrders)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String insertOrder = "INSERT INTO orders (order_number, customer_id, customer_name, total_amount, payment_mode, payment_status) VALUES "
                        + "('ORD-20261101-1001', 3, 'Shiladitya Saha (Customer)', 1400.00, 'CARD', 'COMPLETED'), "
                        + "('ORD-20261115-1002', 3, 'Shiladitya Saha (Customer)', 499.00, 'UPI', 'COMPLETED');";
                stmt.executeUpdate(insertOrder);

                String insertItems = "INSERT INTO order_items (order_id, book_id, book_title, quantity, unit_price, subtotal) VALUES "
                        + "(1, 1, 'Clean Code', 1, 650.00, 650.00), "
                        + "(1, 3, 'Effective Java (3rd Edition)', 1, 750.00, 750.00), "
                        + "(2, 9, 'Sapiens: A Brief History of Humankind', 1, 499.00, 499.00);";
                stmt.executeUpdate(insertItems);
            }
        }
    }
}
