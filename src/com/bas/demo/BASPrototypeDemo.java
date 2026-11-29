package com.bas.demo;

import com.bas.model.AcademicBook;
import com.bas.model.CustomerUser;
import com.bas.model.FictionBook;
import com.bas.model.Order;
import com.bas.model.OrderItem;
import com.bas.model.Publication;
import com.bas.model.ShopkeeperUser;
import com.bas.service.payment.PaymentFactory;
import com.bas.service.payment.PaymentProcessor;

import java.util.ArrayList;
import java.util.List;

/**
 * Prototype Implementation Driver demonstrating Requirement 5 (PCC-CS-503):
 * - Demonstrates object creation of specialized classes.
 * - Demonstrates polymorphic method calls (discounts, payments, descriptions).
 * - Demonstrates interaction between objects:
 *   1. Customer browsing and selecting books.
 *   2. Polymorphic discount calculation.
 *   3. Shopkeeper processing transaction.
 *   4. Polymorphic payment processing (UPI / Card / Cash).
 *   5. Automatic inventory stock deduction and receipt generation.
 */
public class BASPrototypeDemo {

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   DEPARTMENT OF COMPUTER SCIENCE & ENGINEERING            ");
        System.out.println("   OBJECT ORIENTED PROGRAMMING (PCC-CS-503) — PROTOTYPE IMPLEMENTATION          ");
        System.out.println("   Topic: Bookshop Automation Software (BAS)                                   ");
        System.out.println("================================================================================\n");

        // ---------------------------------------------------------------------
        // STEP 1: OBJECT CREATION (Demonstrating Inheritance & Encapsulation)
        // ---------------------------------------------------------------------
        System.out.println(">>> STEP 1: OBJECT CREATION & CLASS INITIALIZATION");

        // Subclass 1: AcademicBook extending Book extending Publication
        AcademicBook algoBook = new AcademicBook(
                101,
                "978-0262033848",
                "Introduction to Algorithms (CLRS 4th Ed)",
                "Thomas H. Cormen et al.",
                "MIT Press",
                1250.00,
                15,
                "CS-501 Design & Analysis of Algorithms",
                5
        );

        // Subclass 2: FictionBook extending Book extending Publication
        FictionBook gatsbyBook = new FictionBook(
                102,
                "978-0743273565",
                "The Great Gatsby",
                "F. Scott Fitzgerald",
                "Scribner Classics",
                350.00,
                20,
                "Classic Literature",
                true
        );

        // Subclass 3: CustomerUser extending User
        CustomerUser customer = new CustomerUser(
                1,
                "shiladitya",
                "pass123",
                "Shiladitya Saha",
                "shiladitya@example.com",
                "+91 98303 55667",
                250 // 250 loyalty points -> Silver Reader tier
        );

        // Subclass 4: ShopkeeperUser extending User
        ShopkeeperUser shopkeeper = new ShopkeeperUser(
                2,
                "shougata",
                "pass123",
                "Shougata Sikder",
                "shougata@bookshop.com",
                "+91 98302 33445",
                "POS-COUNTER-01"
        );

        System.out.println(" • Created AcademicBook: " + algoBook);
        System.out.println(" • Created FictionBook:  " + gatsbyBook);
        System.out.println(" • Created Customer:     " + customer + " -> " + customer.getRoleDescription());
        System.out.println(" • Created Shopkeeper:   " + shopkeeper + " -> " + shopkeeper.getRoleDescription());
        System.out.println();

        // ---------------------------------------------------------------------
        // STEP 2: POLYMORPHIC DISCOUNT CALCULATION
        // ---------------------------------------------------------------------
        System.out.println(">>> STEP 2: POLYMORPHISM IN ACTION — DYNAMIC DISCOUNTING");
        List<Publication> selectedItems = new ArrayList<>();
        selectedItems.add(algoBook);
        selectedItems.add(gatsbyBook);

        double totalOriginal = 0.0;
        double totalDiscounted = 0.0;

        for (Publication p : selectedItems) {
            double orig = p.getPrice();
            // Polymorphic call: calculateDiscountedPrice() resolved dynamically at runtime!
            double disc = p.calculateDiscountedPrice();
            double savings = orig - disc;

            System.out.printf(" • Item: %-42s | Type: %-25s%n", p.getTitle(), p.getItemType());
            System.out.printf("   Original Price: ₹%7.2f | After Dynamic Discount: ₹%7.2f (Saved ₹%.2f)%n", orig, disc, savings);

            totalOriginal += orig;
            totalDiscounted += disc;
        }

        System.out.printf(" Total Original Price : ₹%.2f%n", totalOriginal);
        System.out.printf(" Total Payable Amount  : ₹%.2f (Total Savings: ₹%.2f)%n%n", totalDiscounted, totalOriginal - totalDiscounted);

        // ---------------------------------------------------------------------
        // STEP 3: OBJECT INTERACTIONS — SHOPKEEPER BILLING & ATOMIC STOCK DEDUCTION
        // ---------------------------------------------------------------------
        System.out.println(">>> STEP 3: OBJECT INTERACTION — TRANSACTION & STOCK UPDATE");
        System.out.println(" Shopkeeper [" + shopkeeper.getFullName() + "] is processing the counter sale for Customer [" + customer.getFullName() + "]...");

        int algoQty = 2;
        int gatsbyQty = 1;

        System.out.println(" Stock before sale: " + algoBook.getTitle() + " = " + algoBook.getStockQuantity() + " units");
        System.out.println(" Stock before sale: " + gatsbyBook.getTitle() + " = " + gatsbyBook.getStockQuantity() + " units");

        // Decrement stock (encapsulation prevents negative stock)
        algoBook.setStockQuantity(algoBook.getStockQuantity() - algoQty);
        gatsbyBook.setStockQuantity(gatsbyBook.getStockQuantity() - gatsbyQty);

        System.out.println(" [STOCK UPDATED] -> " + algoBook.getTitle() + " remaining: " + algoBook.getStockQuantity() + " units");
        System.out.println(" [STOCK UPDATED] -> " + gatsbyBook.getTitle() + " remaining: " + gatsbyBook.getStockQuantity() + " units");
        System.out.println();

        // ---------------------------------------------------------------------
        // STEP 4: POLYMORPHIC PAYMENT PROCESSING (ABSTRACTION & POLYMORPHISM)
        // ---------------------------------------------------------------------
        System.out.println(">>> STEP 4: POLYMORPHIC PAYMENT PROCESSING VIA INTERFACE");
        double orderGrandTotal = (algoBook.calculateDiscountedPrice() * algoQty) + (gatsbyBook.calculateDiscountedPrice() * gatsbyQty);

        // Customer chooses to pay via UPI
        PaymentProcessor payment = PaymentFactory.getProcessor("UPI", orderGrandTotal, "shiladitya@oksbi");
        System.out.println(" Selected Payment Strategy: " + payment.getPaymentMethodName());

        boolean paymentSuccess = payment.processPayment(orderGrandTotal, "UPI-REF-987654");
        double processingFee = payment.calculateProcessingFee(orderGrandTotal);

        System.out.println(" Payment Status          : " + (paymentSuccess ? "SUCCESSFUL [APPROVED]" : "FAILED"));
        System.out.println(" Gateway Processing Fee  : ₹" + String.format("%.2f", processingFee));
        System.out.println(" Transaction Verification: " + payment.generatePaymentReceiptSummary(orderGrandTotal));
        System.out.println();

        // Reward customer with loyalty points
        customer.addLoyaltyPoints((int) (orderGrandTotal / 10));
        System.out.println(" Customer Loyalty Updated: " + customer.getRoleDescription());
        System.out.println();

        // ---------------------------------------------------------------------
        // STEP 5: SAMPLE PROGRAM OUTPUT — GENERATED OFFICIAL BILL
        // ---------------------------------------------------------------------
        System.out.println(">>> STEP 5: PROTOTYPE GENERATED CUSTOMER BILL / INVOICE");
        System.out.println("================================================================================");
        System.out.println("                     HERITAGE BOOKSTORE                             ");
        System.out.println("                  Bookshop Automation Software (BAS v2.0)                       ");
        System.out.println("                   Kolkata, West Bengal                                       ");
        System.out.println("================================================================================");
        System.out.println(" Invoice No : INV-PROTO-202611-001               Date: 2026-11-24 20:30:00      ");
        System.out.println(" Customer   : " + customer.getFullName() + " (" + customer.getMembershipTier() + ")");
        System.out.println(" Cashier    : " + shopkeeper.getFullName() + " (" + shopkeeper.getPosTerminalId() + ")");
        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("%-4s %-38s %-6s %-12s %-12s%n", "SL", "ITEM DESCRIPTION", "QTY", "RATE (₹)", "TOTAL (₹)");
        System.out.println("--------------------------------------------------------------------------------");

        double line1Total = algoBook.calculateDiscountedPrice() * algoQty;
        System.out.printf("%-4d %-38s %-6d %-12.2f %-12.2f%n",
                1, algoBook.getTitle(), algoQty, algoBook.calculateDiscountedPrice(), line1Total);
        System.out.printf("     [Academic Disc 15%% Applied | Course: %s]%n", algoBook.getSubjectCourseCode());

        double line2Total = gatsbyBook.calculateDiscountedPrice() * gatsbyQty;
        System.out.printf("%-4d %-38s %-6d %-12.2f %-12.2f%n",
                2, gatsbyBook.getTitle(), gatsbyQty, gatsbyBook.calculateDiscountedPrice(), line2Total);
        System.out.printf("     [Literary Fiction Disc 5%% Applied]%n");

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("%-50s ₹%12.2f%n", "SUBTOTAL (After Polymorphic Discounts):", orderGrandTotal);
        System.out.printf("%-50s ₹%12.2f%n", "TAX / GST (0% Books Exempt):", 0.00);
        System.out.printf("%-50s ₹%12.2f%n", "PAYMENT SURCHARGE:", processingFee);
        System.out.println("================================================================================");
        System.out.printf("%-50s ₹%12.2f%n", "NET AMOUNT PAID:", orderGrandTotal + processingFee);
        System.out.println("================================================================================");
        System.out.println(" PAYMENT MODE : " + payment.generatePaymentReceiptSummary(orderGrandTotal));
        System.out.println(" LOYALTY PTS  : Earned " + ((int)(orderGrandTotal / 10)) + " Points | Balance: " + customer.getLoyaltyPoints());
        System.out.println(" STATUS       : TRANSACTION COMPLETED & STOCK DEDUCTED AUTOMATICALLY");
        System.out.println("================================================================================");
        System.out.println("               Thank you for visiting Heritage Bookstore!                    ");
        System.out.println("================================================================================\n");

        System.out.println(">> PROTOTYPE EXECUTION COMPLETED SUCCESSFULLY (CO1-CO5 Satisfied) <<");
    }
}
