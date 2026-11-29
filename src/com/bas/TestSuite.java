package com.bas;

import com.bas.config.DatabaseConfig;
import com.bas.dao.BookDAO;
import com.bas.dao.BookRequestDAO;
import com.bas.dao.FeedbackDAO;
import com.bas.dao.OrderDAO;
import com.bas.dao.ReportDAO;
import com.bas.dao.UserDAO;
import com.bas.dao.VendorOrderDAO;
import com.bas.demo.BASPrototypeDemo;
import com.bas.model.AcademicBook;
import com.bas.model.Book;
import com.bas.model.BookRequest;
import com.bas.model.CustomerUser;
import com.bas.model.Feedback;
import com.bas.model.FictionBook;
import com.bas.model.Order;
import com.bas.model.OrderItem;
import com.bas.model.Publication;
import com.bas.model.ShopOwnerUser;
import com.bas.model.ShopkeeperUser;
import com.bas.model.User;
import com.bas.model.VendorOrder;
import com.bas.model.VendorUser;
import com.bas.service.payment.CardPayment;
import com.bas.service.payment.CashPayment;
import com.bas.service.payment.PaymentFactory;
import com.bas.service.payment.PaymentProcessor;
import com.bas.service.payment.UpiPayment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Comprehensive Automated System Test Suite for Bookshop Automation System (BAS).
 * Validates all Functional Requirements, DFDs, and PCC-CS-503 Requirements 4 & 5:
 * 1. Database Connection & Schema Health
 * 2. Sign Up & Authentication for ALL 4 Roles
 * 3. DFD 0.2 Inventory Management (CRUD & Stock)
 * 4. DFD 0.3 POS Sales Transaction & Atomic Stock Decrement
 * 5. Customer Demands / Book Requests
 * 6. DFD 0.5 Vendor Supply & Automatic Stock Inflow
 * 7. DFD 0.4 Feedback & Ratings Validation
 * 8. DFD 0.6 Period-Based Sales Reports
 * 9. PCC-CS-503 Requirement 4: OOP Inheritance, Polymorphism, Abstraction, Encapsulation
 * 10. PCC-CS-503 Requirement 5: Prototype Execution
 */
public class TestSuite {

    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("       RUNNING COMPREHENSIVE AUTOMATED TEST SUITE — BAS v2.0          ");
        System.out.println("======================================================================\n");

        testDatabaseInitialization();
        testRoleSignUpAndAuth();
        testInventoryManagement();
        testSalesOrderProcessing();
        testCustomerDemands();
        testVendorSupplyAndAutoStock();
        testFeedbackAndRatings();
        testPeriodSalesReports();
        testOOPRequirements();
        testPrototypeExecution();

        System.out.println("\n======================================================================");
        System.out.println("                         TEST EXECUTION SUMMARY                       ");
        System.out.println("======================================================================");
        System.out.printf(" TOTAL TESTS EXECUTED : %d%n", testsPassed + testsFailed);
        System.out.printf(" TESTS PASSED         : %d [PASSED]%n", testsPassed);
        System.out.printf(" TESTS FAILED         : %d%n", testsFailed);
        System.out.println("======================================================================");

        if (testsFailed == 0) {
            System.out.println(" 🎉 ALL AUTOMATED TESTS COMPLETED WITH 100% SUCCESS!");
        } else {
            System.err.println(" ❌ SOME TESTS FAILED.");
            System.exit(1);
        }
    }

    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            testsPassed++;
            System.out.printf(" [PASS] %s%n", testName);
        } else {
            testsFailed++;
            System.err.printf(" [FAIL] %s%n", testName);
        }
    }

    private static void testDatabaseInitialization() {
        System.out.println("▶ TEST SUITE 1: Database Initialization & Tables Health");
        try {
            DatabaseConfig.initializeDatabase();
            assertTrue("Database connects and tables initialized without exception", true);
        } catch (Exception e) {
            assertTrue("Database initialization threw error: " + e.getMessage(), false);
        }
    }

    private static void testRoleSignUpAndAuth() {
        System.out.println("\n▶ TEST SUITE 2: Sign Up & Authentication for All 4 Roles");
        UserDAO userDAO = new UserDAO();
        long ts = System.currentTimeMillis();

        User newOwner = new User(0, "owner_" + ts, "pass123", "Test Owner", "SHOP_OWNER", "owner@test.com", "9800000001", null);
        assertTrue("Shop Owner self-registration is rejected (single pre-provisioned owner)", !userDAO.register(newOwner));
        User authOwner = userDAO.authenticate("owner", "owner123");
        assertTrue("Pre-provisioned Shop Owner authentication succeeds", authOwner != null && "SHOP_OWNER".equals(authOwner.getRole()));

        User newKeeper = new User(0, "keeper_" + ts, "pass123", "Test Shopkeeper", "SHOPKEEPER", "keeper@test.com", "9800000002", null);
        assertTrue("Shopkeeper registration succeeds", userDAO.register(newKeeper));
        User authKeeper = userDAO.authenticate("keeper_" + ts, "pass123");
        assertTrue("Shopkeeper authentication succeeds", authKeeper != null && "SHOPKEEPER".equals(authKeeper.getRole()));

        User newCust = new User(0, "cust_" + ts, "pass123", "Test Customer", "CUSTOMER", "cust@test.com", "9800000003", null);
        assertTrue("Customer registration succeeds", userDAO.register(newCust));
        User authCust = userDAO.authenticate("cust_" + ts, "pass123");
        assertTrue("Customer authentication succeeds", authCust != null && "CUSTOMER".equals(authCust.getRole()));

        User newVendor = new User(0, "vendor_" + ts, "pass123", "Test Vendor", "VENDOR", "vendor@test.com", "9800000004", null);
        assertTrue("Vendor registration succeeds", userDAO.register(newVendor));
        User authVendor = userDAO.authenticate("vendor_" + ts, "pass123");
        assertTrue("Vendor authentication succeeds", authVendor != null && "VENDOR".equals(authVendor.getRole()));

        User invalidAuth = userDAO.authenticate("owner_" + ts, "wrong_pass");
        assertTrue("Authentication correctly rejects invalid password", invalidAuth == null);
    }

    private static void testInventoryManagement() {
        System.out.println("\n▶ TEST SUITE 3: DFD 0.2 Inventory Management (CRUD & Stock)");
        BookDAO bookDAO = new BookDAO();
        long ts = System.currentTimeMillis();
        String testIsbn = "978-" + (ts % 1000000000L);

        Book book = new Book(0, testIsbn, "Test Automation Book", "Test Author", "Test Publishing", "Computer Science", 599.00, 20, null);
        assertTrue("Add new book record (DFD 0.2.1)", bookDAO.addBook(book));

        List<Book> searchResults = bookDAO.searchBooks("Test Automation Book", "Computer Science");
        assertTrue("Search book by keyword & category succeeds", !searchResults.isEmpty());
        Book retrieved = searchResults.get(0);
        assertTrue("Retrieved book title matches", "Test Automation Book".equals(retrieved.getTitle()));

        retrieved.setPrice(649.00);
        retrieved.setTitle("Updated Test Automation Book");
        assertTrue("Update book record (DFD 0.2.2)", bookDAO.updateBook(retrieved));

        Book recheck = bookDAO.getBookById(retrieved.getId());
        assertTrue("Book price successfully updated to ₹649", recheck != null && recheck.getPrice() == 649.00);

        bookDAO.updateStock(retrieved.getId(), 5);
        Book stockCheck = bookDAO.getBookById(retrieved.getId());
        assertTrue("Book stock adjusted from 20 to 25 units", stockCheck != null && stockCheck.getStockQuantity() == 25);

        assertTrue("Delete book record (DFD 0.2.3)", bookDAO.deleteBook(retrieved.getId()));
        assertTrue("Deleted book is no longer in inventory", bookDAO.getBookById(retrieved.getId()) == null);
    }

    private static void testSalesOrderProcessing() {
        System.out.println("\n▶ TEST SUITE 4: DFD 0.3 POS Sales Transaction & Atomic Stock Update");
        BookDAO bookDAO = new BookDAO();
        OrderDAO orderDAO = new OrderDAO();

        Book targetBook = bookDAO.getAllBooks().get(0);
        int initialStock = targetBook.getStockQuantity();

        int qtyToBuy = 2;
        double unitPrice = targetBook.getPrice();
        double total = qtyToBuy * unitPrice;

        Order order = new Order();
        order.setCustomerName("Automated Test Buyer");
        order.setCustomerId(3);
        order.setTotalAmount(total);
        order.setPaymentMode("UPI");
        order.setPaymentStatus("COMPLETED");
        order.addItem(new OrderItem(targetBook.getId(), targetBook.getTitle(), qtyToBuy, unitPrice));

        try {
            assertTrue("Atomic sales transaction executed (DFD 0.3.3)", orderDAO.processOrderTransaction(order));
            assertTrue("Order Number generated: " + order.getOrderNumber(), order.getOrderNumber() != null && order.getOrderNumber().startsWith("ORD-"));

            Book afterBook = bookDAO.getBookById(targetBook.getId());
            assertTrue("Book stock decremented by " + qtyToBuy + " (Was " + initialStock + ", Now " + afterBook.getStockQuantity() + ")",
                    afterBook.getStockQuantity() == initialStock - qtyToBuy);

            Order fetched = orderDAO.getOrderById(order.getId());
            assertTrue("Order fetched by ID matches total amount", fetched != null && Math.abs(fetched.getTotalAmount() - total) < 0.01);
            assertTrue("Order items line count matches", fetched.getItems().size() == 1);
        } catch (Exception e) {
            assertTrue("Sales transaction threw error: " + e.getMessage(), false);
        }
    }

    private static void testCustomerDemands() {
        System.out.println("\n▶ TEST SUITE 5: Customer Demands & Unavailable Book Requests");
        BookRequestDAO dao = new BookRequestDAO();

        BookRequest req = new BookRequest(0, 3, "Shiladitya Saha", "Deep Learning with PyTorch", "Eli Stevens", "Manning", "Needed for project work", "PENDING", null);
        assertTrue("Customer submit unavailable book request (Function 6)", dao.createRequest(req));

        List<BookRequest> requests = dao.getRequestsByCustomer(3);
        assertTrue("Customer demands retrieved successfully", !requests.isEmpty());

        BookRequest lastReq = requests.get(0);
        assertTrue("Shopkeeper/Owner update demand status to ORDERED_FROM_VENDOR", dao.updateStatus(lastReq.getId(), "ORDERED_FROM_VENDOR"));
    }

    private static void testVendorSupplyAndAutoStock() {
        System.out.println("\n▶ TEST SUITE 6: DFD 0.5 Vendor Supply & Automatic Stock Inflow");
        VendorOrderDAO vendorOrderDAO = new VendorOrderDAO();
        BookDAO bookDAO = new BookDAO();

        Book sampleBook = bookDAO.getAllBooks().get(1);
        int preStock = sampleBook.getStockQuantity();
        int supplyQty = 15;

        VendorOrder vo = new VendorOrder(0, 4, "Shivam Gupta (Vendor)", sampleBook.getId(), sampleBook.getTitle(), supplyQty, 400.0, supplyQty * 400.0, "PENDING", "", null, null);
        assertTrue("Bookstore places supply order to vendor (DFD 0.5.1 / 0.5.2)", vendorOrderDAO.createVendorOrder(vo));

        List<VendorOrder> vendorOrders = vendorOrderDAO.getOrdersByVendor(4);
        VendorOrder latest = vendorOrders.get(0);

        try {
            String invoice = "INV-AUTO-" + System.currentTimeMillis();
            assertTrue("Vendor confirms supply delivery and generates invoice (DFD 0.5.3)",
                    vendorOrderDAO.confirmDeliveryAndIncrementStock(latest.getId(), invoice));

            Book postStockBook = bookDAO.getBookById(sampleBook.getId());
            assertTrue("DFD 0.5.4: Automatic Inventory Update! Stock increased by " + supplyQty + " (Was " + preStock + ", Now " + postStockBook.getStockQuantity() + ")",
                    postStockBook.getStockQuantity() == preStock + supplyQty);
        } catch (Exception e) {
            assertTrue("Vendor supply confirmation failed: " + e.getMessage(), false);
        }
    }

    private static void testFeedbackAndRatings() {
        System.out.println("\n▶ TEST SUITE 7: DFD 0.4 Feedback & Ratings Validation");
        FeedbackDAO feedbackDAO = new FeedbackDAO();

        Feedback fb = new Feedback(0, 3, "Shiladitya Saha", "Clean Code", 5, "Classy bookstore and fast automated billing!", null);
        assertTrue("Submit 5-star customer feedback (DFD 0.4.1)", feedbackDAO.addFeedback(fb));

        try {
            Feedback invalidFb = new Feedback(0, 3, "Customer", "Clean Code", 6, "Invalid rating", null);
            feedbackDAO.addFeedback(invalidFb);
            assertTrue("Feedback validator should reject rating > 5", false);
        } catch (IllegalArgumentException e) {
            assertTrue("Feedback validation correctly rejected out-of-range rating (DFD 0.4.2)", true);
        }

        double avg = feedbackDAO.getAverageRating();
        assertTrue("Average rating calculated (" + String.format("%.2f", avg) + " ★)", avg >= 1.0 && avg <= 5.0);
    }

    private static void testPeriodSalesReports() {
        System.out.println("\n▶ TEST SUITE 8: DFD 0.6 Period-Based Sales Reports & Analytics");
        ReportDAO reportDAO = new ReportDAO();

        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        ReportDAO.SalesReportSummary summary = reportDAO.generateSalesReport("2026-01-01", today);

        assertTrue("Generate period sales report for date range (DFD 0.6.1 & 0.6.3)", summary != null);
        assertTrue("Report calculates total revenue: ₹ " + String.format("%.2f", summary.getTotalRevenue()), summary.getTotalRevenue() > 0);
        assertTrue("Report calculates completed orders count: " + summary.getTotalOrders(), summary.getTotalOrders() > 0);
        assertTrue("Report contains itemized transaction rows", !summary.getRows().isEmpty());

        List<ReportDAO.TopBookStat> topBooks = reportDAO.getTopSellingBooks(5);
        assertTrue("Top-selling books ranking generated", !topBooks.isEmpty());
    }

    private static void testOOPRequirements() {
        System.out.println("\n▶ TEST SUITE 9: PCC-CS-503 Requirement 4 (Inheritance, Polymorphism, Abstraction, Encapsulation)");

        // 1. Publication -> AcademicBook Polymorphism
        AcademicBook academic = new AcademicBook(201, "978-0131103627", "The C Programming Language", "K&R", "Prentice Hall", 400.00, 10, "CS-201", 3);
        double academicExpected = 400.00 * 0.85; // 15% discount
        assertTrue("AcademicBook inherits Publication and applies 15% polymorphic discount", Math.abs(academic.calculateDiscountedPrice() - academicExpected) < 0.01);

        // 2. Publication -> FictionBook Polymorphism
        FictionBook fiction = new FictionBook(202, "978-0451524935", "1984", "George Orwell", "Signet", 300.00, 12, "Dystopian Fiction", true);
        double fictionExpected = 300.00 * 0.95; // 5% discount
        assertTrue("FictionBook inherits Publication and applies 5% polymorphic discount", Math.abs(fiction.calculateDiscountedPrice() - fictionExpected) < 0.01);

        // 3. User Subclasses
        CustomerUser custUser = new CustomerUser(301, "shila_cust", "pass", "Shiladitya Saha", "s@test.com", "123", 250);
        assertTrue("CustomerUser inherits User and calculates Silver Reader tier", custUser.getRoleDescription().contains("Silver Reader"));

        ShopkeeperUser keeperUser = new ShopkeeperUser(302, "shoug_keep", "pass", "Shougata Sikder", "k@test.com", "123", "TERM-01");
        assertTrue("ShopkeeperUser inherits User and stores POS Terminal ID", keeperUser.getRoleDescription().contains("TERM-01"));

        ShopOwnerUser ownerUser = new ShopOwnerUser(303, "shir_own", "pass", "Shirshendu Podder", "o@test.com", "123", "Kolkata VIP Road");
        assertTrue("ShopOwnerUser inherits User and stores Executive Branch", ownerUser.getRoleDescription().contains("Kolkata VIP Road"));

        VendorUser vendorUser = new VendorUser(304, "shiv_vend", "pass", "Shivam Gupta", "v@test.com", "123", "Eastern Books", "19AAACE1234F1Z5");
        assertTrue("VendorUser inherits User and stores GSTIN/Company", vendorUser.getRoleDescription().contains("Eastern Books"));

        // 4. PaymentProcessor Abstraction & Polymorphism
        PaymentProcessor cash = PaymentFactory.getProcessor("CASH", 500.00, null);
        PaymentProcessor card = PaymentFactory.getProcessor("CARD", 500.00, "1234567812345678");
        PaymentProcessor upi = PaymentFactory.getProcessor("UPI", 500.00, "user@upi");

        assertTrue("CashPayment calculates 0% processing fee", cash.calculateProcessingFee(500.00) == 0.0);
        assertTrue("CardPayment calculates card gateway fee", card.calculateProcessingFee(500.00) > 0.0);
        assertTrue("UpiPayment validates UPI VPA format", upi.processPayment(500.00, "REF"));

        // 5. Encapsulation Business Rule Validation
        try {
            academic.setPrice(-50.0);
            assertTrue("Encapsulation should reject negative price", false);
        } catch (IllegalArgumentException e) {
            assertTrue("Encapsulation successfully prevents negative price (₹" + e.getMessage() + ")", true);
        }
    }

    private static void testPrototypeExecution() {
        System.out.println("\n▶ TEST SUITE 10: PCC-CS-503 Requirement 5 (Prototype Implementation Demo)");
        try {
            BASPrototypeDemo.main(new String[0]);
            assertTrue("BAS Prototype Demo executes end-to-end interactions with zero errors", true);
        } catch (Exception e) {
            assertTrue("Prototype execution failed: " + e.getMessage(), false);
        }
    }
}
