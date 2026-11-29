package com.bas.ui;

import com.bas.config.AppColors;
import com.bas.dao.BookDAO;
import com.bas.dao.BookRequestDAO;
import com.bas.dao.FeedbackDAO;
import com.bas.dao.OrderDAO;
import com.bas.dao.UserDAO;
import com.bas.dao.VendorOrderDAO;
import com.bas.model.Book;
import com.bas.model.BookRequest;
import com.bas.model.Feedback;
import com.bas.model.Order;
import com.bas.model.OrderItem;
import com.bas.model.User;
import com.bas.ui.components.RoundedButton;
import com.bas.ui.components.RoundedPanel;
import com.bas.ui.components.TableStyler;
import com.bas.ui.components.ToastNotification;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/**
 * Shopkeeper Dashboard (Shougata Sikder).
 * Features:
 * - POS Sales & Billing Counter (DFD 0.3)
 * - Customer Bill Generation (0.3.4)
 * - Book Inventory Management (DFD 0.2)
 * - Customer Demands / Book Requests Management
 * - Sales History (Functions 10 & 11)
 * Enhanced with upscale Warm Beige aesthetic and animated Toast notifications.
 */
public class ShopkeeperDashboard extends JFrame {

    private final User currentUser;
    private final BookDAO bookDAO = new BookDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final BookRequestDAO bookRequestDAO = new BookRequestDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();
    private final VendorOrderDAO vendorOrderDAO = new VendorOrderDAO();
    private final UserDAO userDAO = new UserDAO();

    // POS Billing Cart State
    private final List<OrderItem> currentBillItems = new ArrayList<>();
    private DefaultTableModel modelCart;
    private JTable tblCart;
    private JLabel lblGrandTotal;
    private JTextField txtCustomerName;
    private JComboBox<String> cmbPaymentMode;

    // POS Book Selection Table
    private DefaultTableModel modelPosCatalog;
    private JTable tblPosCatalog;
    private JTextField txtPosSearch;
    private JSpinner spinQuantity;

    // Inventory Tab
    private DefaultTableModel modelInventory;
    private JTable tblInventory;
    private JTextField txtInvSearch;

    // Sales History Tab
    private DefaultTableModel modelSalesHistory;
    private JTable tblSalesHistory;

    // Demands Tab
    private DefaultTableModel modelDemands;
    private JTable tblDemands;

    // Feedback Tab
    private DefaultTableModel modelFeedback;
    private JTable tblFeedback;

    public ShopkeeperDashboard(User user) {
        super("Bookshop Automation Software (BAS) — Shopkeeper Billing & POS Terminal");
        this.currentUser = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(Math.min(1420, java.awt.Toolkit.getDefaultToolkit().getScreenSize().width - 30), Math.min(890, java.awt.Toolkit.getDefaultToolkit().getScreenSize().height - 50));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        initHeader();
        initTabs();

        refreshAll();
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppColors.ESPRESSO_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        com.bas.ui.components.BookLogo logo = new com.bas.ui.components.BookLogo(48);
        JLabel title = new JLabel("Heritage Bookstore Automation");
        title.setFont(AppColors.FONT_TITLE);
        title.setForeground(AppColors.CARD_WHITE);

        JLabel badge = new JLabel("  SHOPKEEPER POS TERMINAL  ");
        badge.setFont(AppColors.FONT_SMALL_BOLD);
        badge.setOpaque(true);
        badge.setBackground(AppColors.BEIGE_ACCENT);
        badge.setForeground(AppColors.ESPRESSO_DARK);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        left.add(logo);
        left.add(title);
        left.add(badge);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        JLabel userInfo = new JLabel("Operator: " + currentUser.getFullName());
        userInfo.setFont(AppColors.FONT_BODY_BOLD);
        userInfo.setForeground(AppColors.BEIGE_SURFACE);

        RoundedButton btnLogout = new RoundedButton("Logout", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnLogout.setPreferredSize(new Dimension(105, 38));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        right.add(new com.bas.ui.components.AvatarBadge(currentUser.getFullName(), 42));
        right.add(userInfo);
        right.add(btnLogout);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        JPanel headerWrap = new JPanel(new BorderLayout());
        headerWrap.add(header, BorderLayout.CENTER);
        headerWrap.add(new com.bas.ui.components.ShimmerLine(), BorderLayout.SOUTH);
        add(headerWrap, BorderLayout.NORTH);
    }

    private void initTabs() {
        com.bas.ui.components.ModernTabbedPane tabs = new com.bas.ui.components.ModernTabbedPane();
        tabs.setRoleCaption("Shopkeeper POS Terminal");
        tabs.setFont(AppColors.FONT_SUBHEADER);
        tabs.setBackground(AppColors.BEIGE_SURFACE);
        tabs.setForeground(AppColors.TEXT_DARK);

        tabs.addTab(" 🛒 POS Billing Counter (0.3) ", createPosCounterPanel());
        tabs.addTab(" 📦 Manage Inventory (0.2) ", createInventoryPanel());
        tabs.addTab(" 📝 Customer Demands ", createDemandsPanel());
        tabs.addTab(" 📄 Sales History ", createSalesHistoryPanel());
        tabs.addTab(" ⭐ Customer Feedback (0.4) ", createFeedbackPanel());

        JPanel tabWrapper = new JPanel(new BorderLayout());
        tabWrapper.setOpaque(false);
        tabWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        tabWrapper.add(tabs, BorderLayout.CENTER);
        add(tabWrapper, BorderLayout.CENTER);

        com.bas.ui.components.FadeIn fadeFx = com.bas.ui.components.FadeIn.install(this, tabWrapper);
        tabs.addChangeListener(e -> fadeFx.pulse());
    }

    // === TAB 1: POS BILLING & SALES COUNTER (DFD 0.3) ===
    private JPanel createPosCounterPanel() {
        JPanel container = new JPanel(new GridLayout(1, 2, 16, 0));
        container.setOpaque(false);

        // LEFT: Book Catalog Browser
        RoundedPanel leftPanel = new RoundedPanel(new BorderLayout(10, 10));
        leftPanel.setBackgroundColor(AppColors.CARD_WHITE);
        leftPanel.setBorderColor(AppColors.BEIGE_BORDER);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(15, 16, 15, 16));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.setOpaque(false);
        JLabel lblSearch = new JLabel("Search Title / ISBN:");
        lblSearch.setFont(AppColors.FONT_BODY_BOLD);
        txtPosSearch = new JTextField(12);
        txtPosSearch.setFont(AppColors.FONT_BODY);

        RoundedButton btnSearch = new RoundedButton("Filter", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnSearch.setPreferredSize(new Dimension(88, 36));
        btnSearch.addActionListener(e -> filterPosCatalog());

        RoundedButton btnReset = new RoundedButton("All", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnReset.setPreferredSize(new Dimension(66, 36));
        btnReset.addActionListener(e -> {
            txtPosSearch.setText("");
            refreshPosCatalog();
        });

        searchBar.add(lblSearch);
        searchBar.add(txtPosSearch);
        searchBar.add(btnSearch);
        searchBar.add(btnReset);
        leftPanel.add(searchBar, BorderLayout.NORTH);

        String[] catalogCols = {"ID", "Book Title", "Author", "Price (₹)", "Stock"};
        modelPosCatalog = new DefaultTableModel(catalogCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPosCatalog = new JTable(modelPosCatalog);
        TableStyler.styleTable(tblPosCatalog);
        tblPosCatalog.getColumnModel().getColumn(0).setPreferredWidth(35);
        tblPosCatalog.getColumnModel().getColumn(1).setPreferredWidth(210);
        tblPosCatalog.getColumnModel().getColumn(2).setPreferredWidth(120);
        tblPosCatalog.getColumnModel().getColumn(3).setPreferredWidth(70);
        tblPosCatalog.getColumnModel().getColumn(4).setPreferredWidth(55);

        JScrollPane spCatalog = new JScrollPane(tblPosCatalog);
        TableStyler.styleScrollPane(spCatalog);
        leftPanel.add(spCatalog, BorderLayout.CENTER);

        // Add to Cart Bar
        JPanel addToCartBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        addToCartBar.setOpaque(false);
        JLabel lblQty = new JLabel("Qty:");
        lblQty.setFont(AppColors.FONT_BODY_BOLD);
        spinQuantity = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        spinQuantity.setPreferredSize(new Dimension(72, 38));

        RoundedButton btnAddToCart = new RoundedButton("+ Add to Current Bill", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnAddToCart.setPreferredSize(new Dimension(204, 41));
        btnAddToCart.addActionListener(e -> addItemToBill());

        addToCartBar.add(lblQty);
        addToCartBar.add(spinQuantity);
        addToCartBar.add(btnAddToCart);
        leftPanel.add(addToCartBar, BorderLayout.SOUTH);

        // RIGHT: Current Customer Bill / Cart
        RoundedPanel rightPanel = new RoundedPanel(new BorderLayout(10, 10));
        rightPanel.setBackgroundColor(AppColors.CARD_WHITE);
        rightPanel.setBorderColor(AppColors.BEIGE_BORDER);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(15, 16, 15, 16));

        // Bill Header Info
        JPanel billHeader = new JPanel(new GridLayout(2, 2, 8, 6));
        billHeader.setOpaque(false);

        JLabel lblCust = new JLabel("Customer Name / Phone:");
        lblCust.setFont(AppColors.FONT_BODY_BOLD);
        txtCustomerName = new JTextField("Walk-in Customer");
        txtCustomerName.setFont(AppColors.FONT_BODY);

        JLabel lblPay = new JLabel("Payment Mode:");
        lblPay.setFont(AppColors.FONT_BODY_BOLD);
        cmbPaymentMode = new JComboBox<>(new String[]{"CASH", "CARD", "UPI"});
        cmbPaymentMode.setFont(AppColors.FONT_BODY);

        billHeader.add(lblCust);
        billHeader.add(lblPay);
        billHeader.add(txtCustomerName);
        billHeader.add(cmbPaymentMode);
        rightPanel.add(billHeader, BorderLayout.NORTH);

        // Cart Table
        String[] cartCols = {"Book Title", "Qty", "Price (₹)", "Subtotal (₹)"};
        modelCart = new DefaultTableModel(cartCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCart = new JTable(modelCart);
        tblCart.putClientProperty("emptyTitle", "The bill is empty");
        tblCart.putClientProperty("emptySub", "Pick a book on the left and press \"Add to Current Bill\".");
        TableStyler.styleTable(tblCart);
        tblCart.getColumnModel().getColumn(0).setPreferredWidth(200);
        tblCart.getColumnModel().getColumn(1).setPreferredWidth(50);
        tblCart.getColumnModel().getColumn(2).setPreferredWidth(70);
        tblCart.getColumnModel().getColumn(3).setPreferredWidth(80);

        JScrollPane spCart = new JScrollPane(tblCart);
        TableStyler.styleScrollPane(spCart);
        rightPanel.add(spCart, BorderLayout.CENTER);

        // Cart Summary & Checkout
        JPanel billFooter = new JPanel(new BorderLayout(8, 8));
        billFooter.setOpaque(false);

        JPanel totalBar = new JPanel(new BorderLayout());
        totalBar.setOpaque(true);
        totalBar.setBackground(AppColors.BEIGE_SURFACE);
        totalBar.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel lblTotalTitle = new JLabel("TOTAL AMOUNT PAYABLE:");
        lblTotalTitle.setFont(AppColors.sans(700, 15f));
        lblTotalTitle.setForeground(AppColors.ESPRESSO_DARK);

        lblGrandTotal = new JLabel("₹ 0.00");
        lblGrandTotal.setFont(AppColors.FONT_NUMBER.deriveFont(26f));
        lblGrandTotal.setForeground(AppColors.BEIGE_PRIMARY);

        totalBar.add(lblTotalTitle, BorderLayout.WEST);
        totalBar.add(lblGrandTotal, BorderLayout.EAST);
        billFooter.add(totalBar, BorderLayout.NORTH);

        JPanel actionBtns = new JPanel(new GridLayout(2, 1, 0, 8));
        actionBtns.setOpaque(false);
        actionBtns.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        RoundedButton btnRemoveItem = new RoundedButton("Remove Item", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnRemoveItem.addActionListener(e -> removeItemFromBill());

        RoundedButton btnClearBill = new RoundedButton("Clear Bill", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnClearBill.addActionListener(e -> clearBill());

        RoundedButton btnGenerateBill = new RoundedButton("💳 Complete Sale & Print Bill", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnGenerateBill.setPreferredSize(new Dimension(264, 50));
        btnGenerateBill.addActionListener(e -> completeSalesTransaction());

        JPanel smallRow = new JPanel(new GridLayout(1, 2, 10, 0));
        smallRow.setOpaque(false);
        smallRow.add(btnRemoveItem);
        smallRow.add(btnClearBill);
        actionBtns.add(btnGenerateBill);
        actionBtns.add(smallRow);
        billFooter.add(actionBtns, BorderLayout.SOUTH);

        rightPanel.add(billFooter, BorderLayout.SOUTH);

        container.add(leftPanel);
        container.add(rightPanel);
        return container;
    }

    private void addItemToBill() {
        int row = tblPosCatalog.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book from the catalog first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int bookId = (int) modelPosCatalog.getValueAt(row, 0);
        String title = (String) modelPosCatalog.getValueAt(row, 1);
        double price = Double.parseDouble((String) modelPosCatalog.getValueAt(row, 3));
        int stockAvailable = (int) modelPosCatalog.getValueAt(row, 4);
        int qtyRequested = (Integer) spinQuantity.getValue();

        int alreadyInCart = 0;
        for (OrderItem item : currentBillItems) {
            if (item.getBookId() == bookId) {
                alreadyInCart += item.getQuantity();
            }
        }

        if (alreadyInCart + qtyRequested > stockAvailable) {
            JOptionPane.showMessageDialog(this, "Insufficient stock! Available: " + stockAvailable + " (Already in bill: " + alreadyInCart + ")", "Stock Alert", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean found = false;
        for (OrderItem item : currentBillItems) {
            if (item.getBookId() == bookId) {
                item.setQuantity(item.getQuantity() + qtyRequested);
                found = true;
                break;
            }
        }

        if (!found) {
            currentBillItems.add(new OrderItem(bookId, title, qtyRequested, price));
        }

        refreshCartUI();
        ToastNotification.show(this, "Added to current bill: " + title, ToastNotification.Type.SUCCESS);
    }

    private void removeItemFromBill() {
        int row = tblCart.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item in the bill to remove.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        currentBillItems.remove(row);
        refreshCartUI();
    }

    private void clearBill() {
        currentBillItems.clear();
        refreshCartUI();
    }

    private void refreshCartUI() {
        modelCart.setRowCount(0);
        double total = 0.0;
        for (OrderItem item : currentBillItems) {
            modelCart.addRow(new Object[]{
                    item.getBookTitle(),
                    item.getQuantity(),
                    String.format("%.2f", item.getUnitPrice()),
                    String.format("%.2f", item.getSubtotal())
            });
            total += item.getSubtotal();
        }
        lblGrandTotal.setText(String.format("₹ %,.2f", total));
    }

    private void completeSalesTransaction() {
        if (currentBillItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "The bill is empty! Add books to proceed.", "Empty Bill", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String customer = txtCustomerName.getText().trim();
        if (customer.isEmpty()) {
            customer = "Walk-in Customer";
        }
        String paymentMode = (String) cmbPaymentMode.getSelectedItem();

        double totalAmount = 0.0;
        for (OrderItem item : currentBillItems) {
            totalAmount += item.getSubtotal();
        }

        Order order = new Order();
        order.setCustomerName(customer);
        order.setCustomerId(0);
        order.setTotalAmount(totalAmount);
        order.setPaymentMode(paymentMode);
        order.setPaymentStatus("COMPLETED");

        for (OrderItem item : currentBillItems) {
            order.addItem(item);
        }

        try {
            boolean success = orderDAO.processOrderTransaction(order);
            if (success) {
                ToastNotification.show(this, "Sale completed! Inventory stock updated.", ToastNotification.Type.SUCCESS);
                BillReceiptDialog receiptDialog = new BillReceiptDialog(this, order);
                receiptDialog.setVisible(true);

                clearBill();
                txtCustomerName.setText("Walk-in Customer");
                refreshAll();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to complete transaction:\n" + ex.getMessage(), "Transaction Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // === TAB 2: INVENTORY RECORDS MANAGEMENT (DFD 0.2) ===
    private JPanel createInventoryPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterBar.setOpaque(false);
        JLabel lblSearch = new JLabel("Search Books:");
        lblSearch.setFont(AppColors.FONT_BODY_BOLD);
        txtInvSearch = new JTextField(18);
        txtInvSearch.setFont(AppColors.FONT_BODY);

        RoundedButton btnSearch = new RoundedButton("Search", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnSearch.setPreferredSize(new Dimension(99, 38));
        btnSearch.addActionListener(e -> {
            String keyword = txtInvSearch.getText();
            List<Book> list = bookDAO.searchBooks(keyword, "All");
            populateInventoryTable(list);
        });

        RoundedButton btnReset = new RoundedButton("Reset", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnReset.setPreferredSize(new Dimension(88, 38));
        btnReset.addActionListener(e -> {
            txtInvSearch.setText("");
            refreshInventoryTable();
        });

        filterBar.add(lblSearch);
        filterBar.add(txtInvSearch);
        filterBar.add(btnSearch);
        filterBar.add(btnReset);
        panel.add(filterBar, BorderLayout.NORTH);

        String[] cols = {"ID", "ISBN", "Title", "Author", "Publisher", "Category", "Price (₹)", "Stock Quantity", "Availability"};
        modelInventory = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblInventory = new JTable(modelInventory);
        TableStyler.styleTable(tblInventory);

        JScrollPane sp = new JScrollPane(tblInventory);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        // Buttons Bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        actionBar.setOpaque(false);

        RoundedButton btnAdd = new RoundedButton("+ Add Book Record (0.2.1)", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnAdd.setPreferredSize(new Dimension(242, 43));
        btnAdd.addActionListener(e -> showAddEditBookDialog(null));

        RoundedButton btnEdit = new RoundedButton("Update Book (0.2.2)", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnEdit.setPreferredSize(new Dimension(176, 43));
        btnEdit.addActionListener(e -> {
            int row = tblInventory.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a book to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modelInventory.getValueAt(row, 0);
            Book b = bookDAO.getBookById(id);
            if (b != null) showAddEditBookDialog(b);
        });

        RoundedButton btnDelete = new RoundedButton("Delete Book (0.2.3)", AppColors.DANGER_TERRACOTTA, new java.awt.Color(165, 42, 42), AppColors.CARD_WHITE);
        btnDelete.setPreferredSize(new Dimension(176, 43));
        btnDelete.addActionListener(e -> {
            int row = tblInventory.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a book to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modelInventory.getValueAt(row, 0);
            String title = (String) modelInventory.getValueAt(row, 2);
            int conf = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete:\n" + title + "?", "Delete Book", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                bookDAO.deleteBook(id);
                refreshAll();
                ToastNotification.show(this, "Book deleted successfully.", ToastNotification.Type.INFO);
            }
        });

        actionBar.add(btnAdd);
        actionBar.add(btnEdit);
        actionBar.add(btnDelete);
        panel.add(actionBar, BorderLayout.SOUTH);

        return panel;
    }

    // === TAB 3: CUSTOMER DEMANDS / BOOK REQUESTS ===
    private JPanel createDemandsPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel info = new JLabel("Customer Requests for Unavailable Books (Demand Tracking)");
        info.setFont(AppColors.FONT_SUBHEADER);
        info.setForeground(AppColors.TEXT_DARK);
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"ID", "Customer Name", "Requested Title", "Author", "Publisher", "Customer Notes", "Status", "Date"};
        modelDemands = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDemands = new JTable(modelDemands);
        TableStyler.styleTable(tblDemands);
        JScrollPane sp = new JScrollPane(tblDemands);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        footer.setOpaque(false);

        RoundedButton btnOrderVendor = new RoundedButton("Order from Vendor", AppColors.BEIGE_ACCENT, AppColors.BEIGE_ACCENT_HOVER, AppColors.CARD_WHITE);
        btnOrderVendor.addActionListener(e -> {
            int row = tblDemands.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a demand row first.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modelDemands.getValueAt(row, 0);
            bookRequestDAO.updateStatus(id, "ORDERED_FROM_VENDOR");
            refreshDemands();
            ToastNotification.show(this, "Demand forwarded to supplier!", ToastNotification.Type.SUCCESS);
        });

        RoundedButton btnFulfill = new RoundedButton("Mark Fulfilled", AppColors.SUCCESS_SAGE, new java.awt.Color(35, 100, 70), AppColors.CARD_WHITE);
        btnFulfill.addActionListener(e -> {
            int row = tblDemands.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select a demand row first.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modelDemands.getValueAt(row, 0);
            bookRequestDAO.updateStatus(id, "FULFILLED");
            refreshDemands();
            ToastNotification.show(this, "Demand marked as Fulfilled!", ToastNotification.Type.SUCCESS);
        });

        footer.add(btnOrderVendor);
        footer.add(btnFulfill);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    // === TAB 4: SALES & PAYMENT TRANSACTIONS ===
    private JPanel createSalesHistoryPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel info = new JLabel("Store Sales History & Completed Customer Bills");
        info.setFont(AppColors.FONT_SUBHEADER);
        info.setForeground(AppColors.TEXT_DARK);
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Invoice Number", "Customer Name", "Total (₹)", "Payment Mode", "Status", "Date & Time"};
        modelSalesHistory = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSalesHistory = new JTable(modelSalesHistory);
        TableStyler.styleTable(tblSalesHistory);
        JScrollPane sp = new JScrollPane(tblSalesHistory);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        footer.setOpaque(false);

        RoundedButton btnViewBill = new RoundedButton("📄 View / Print Selected Bill", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnViewBill.setPreferredSize(new Dimension(253, 43));
        btnViewBill.addActionListener(e -> {
            int row = tblSalesHistory.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an order to view bill.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int orderId = (int) modelSalesHistory.getValueAt(row, 0);
            Order o = orderDAO.getOrderById(orderId);
            if (o != null) {
                new BillReceiptDialog(this, o).setVisible(true);
            }
        });

        RoundedButton btnRefresh = new RoundedButton("Refresh", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnRefresh.addActionListener(e -> {
            refreshSalesHistory();
            ToastNotification.show(this, "Sales history refreshed.", ToastNotification.Type.INFO);
        });

        footer.add(btnRefresh);
        footer.add(btnViewBill);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    // === TAB 5: FEEDBACK (DFD 0.4) ===
    private JPanel createFeedbackPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel info = new JLabel("Customer Feedback & Ratings on Books & Service (DFD 0.4)");
        info.setFont(AppColors.FONT_SUBHEADER);
        info.setForeground(AppColors.TEXT_DARK);
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"ID", "Customer Name", "Book Title", "Rating", "Comments", "Date"};
        modelFeedback = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblFeedback = new JTable(modelFeedback);
        TableStyler.styleTable(tblFeedback);
        JScrollPane sp = new JScrollPane(tblFeedback);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

    // === DATA REFRESHERS ===
    public void refreshAll() {
        refreshPosCatalog();
        refreshInventoryTable();
        refreshDemands();
        refreshSalesHistory();
        refreshFeedback();
    }

    private void refreshPosCatalog() {
        modelPosCatalog.setRowCount(0);
        List<Book> books = bookDAO.getAllBooks();
        for (Book b : books) {
            modelPosCatalog.addRow(new Object[]{
                    b.getId(),
                    b.getTitle(),
                    b.getAuthor(),
                    String.format("%.2f", b.getPrice()),
                    b.getStockQuantity()
            });
        }
    }

    private void filterPosCatalog() {
        String query = txtPosSearch.getText().trim();
        List<Book> books = bookDAO.searchBooks(query, "All");
        modelPosCatalog.setRowCount(0);
        for (Book b : books) {
            modelPosCatalog.addRow(new Object[]{
                    b.getId(),
                    b.getTitle(),
                    b.getAuthor(),
                    String.format("%.2f", b.getPrice()),
                    b.getStockQuantity()
            });
        }
    }

    private void refreshInventoryTable() {
        populateInventoryTable(bookDAO.getAllBooks());
    }

    private void populateInventoryTable(List<Book> books) {
        modelInventory.setRowCount(0);
        for (Book b : books) {
            String avail = b.getStockQuantity() > 0 ? "Available (" + b.getStockQuantity() + ")" : "OUT OF STOCK";
            modelInventory.addRow(new Object[]{
                    b.getId(),
                    b.getIsbn(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getPublisher(),
                    b.getCategory(),
                    String.format("%.2f", b.getPrice()),
                    b.getStockQuantity(),
                    avail
            });
        }
    }

    private void refreshDemands() {
        modelDemands.setRowCount(0);
        List<BookRequest> list = bookRequestDAO.getAllRequests();
        for (BookRequest br : list) {
            modelDemands.addRow(new Object[]{
                    br.getId(),
                    br.getCustomerName(),
                    br.getBookTitle(),
                    br.getAuthor(),
                    br.getPublisher() != null ? br.getPublisher() : "-",
                    br.getNotes() != null ? br.getNotes() : "-",
                    br.getStatus(),
                    br.getCreatedAt()
            });
        }
    }

    private void refreshSalesHistory() {
        modelSalesHistory.setRowCount(0);
        List<Order> orders = orderDAO.getAllOrders();
        for (Order o : orders) {
            modelSalesHistory.addRow(new Object[]{
                    o.getId(),
                    o.getOrderNumber(),
                    o.getCustomerName(),
                    String.format("%.2f", o.getTotalAmount()),
                    o.getPaymentMode(),
                    o.getPaymentStatus(),
                    o.getCreatedAt()
            });
        }
    }

    private void refreshFeedback() {
        modelFeedback.setRowCount(0);
        List<Feedback> list = feedbackDAO.getAllFeedback();
        for (Feedback fb : list) {
            String stars = "★".repeat(Math.max(0, fb.getRating())) + "☆".repeat(Math.max(0, 5 - fb.getRating()));
            modelFeedback.addRow(new Object[]{
                    fb.getId(),
                    fb.getCustomerName(),
                    fb.getBookTitle(),
                    fb.getRating() + " (" + stars + ")",
                    fb.getComments(),
                    fb.getCreatedAt()
            });
        }
    }

    private void showAddEditBookDialog(Book existingBook) {
        boolean isEdit = existingBook != null;
        JDialog dlg = new JDialog(this, isEdit ? "Update Book (0.2.2)" : "Add New Book Record (0.2.1)", true);
        dlg.setSize(480, 500);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        RoundedPanel form = new RoundedPanel(new GridBagLayout());
        form.setBackgroundColor(AppColors.CARD_WHITE);
        form.setBorderColor(AppColors.BEIGE_BORDER);
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.gridx = 0;
        gbc.gridy = 0;

        JTextField txtIsbn = new JTextField(isEdit ? existingBook.getIsbn() : "", 18);
        JTextField txtTitle = new JTextField(isEdit ? existingBook.getTitle() : "", 18);
        JTextField txtAuthor = new JTextField(isEdit ? existingBook.getAuthor() : "", 18);
        JTextField txtPublisher = new JTextField(isEdit ? existingBook.getPublisher() : "", 18);
        JTextField txtCategory = new JTextField(isEdit ? existingBook.getCategory() : "Computer Science", 18);
        JTextField txtPrice = new JTextField(isEdit ? String.valueOf(existingBook.getPrice()) : "499.00", 18);
        JTextField txtStock = new JTextField(isEdit ? String.valueOf(existingBook.getStockQuantity()) : "10", 18);

        addDialogField(form, gbc, "ISBN Number *:", txtIsbn);
        addDialogField(form, gbc, "Book Title *:", txtTitle);
        addDialogField(form, gbc, "Author Name *:", txtAuthor);
        addDialogField(form, gbc, "Publisher *:", txtPublisher);
        addDialogField(form, gbc, "Category *:", txtCategory);
        addDialogField(form, gbc, "Price (₹) *:", txtPrice);
        addDialogField(form, gbc, "Stock Quantity *:", txtStock);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        centerWrap.add(form, BorderLayout.CENTER);
        dlg.add(centerWrap, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(AppColors.BEIGE_CANVAS);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BEIGE_BORDER));

        RoundedButton btnCancel = new RoundedButton("Cancel", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnCancel.addActionListener(e -> dlg.dispose());

        RoundedButton btnSave = new RoundedButton(isEdit ? "Save Changes" : "Add Book", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnSave.addActionListener(e -> {
            try {
                String isbn = txtIsbn.getText().trim();
                String title = txtTitle.getText().trim();
                String author = txtAuthor.getText().trim();
                String pub = txtPublisher.getText().trim();
                String cat = txtCategory.getText().trim();
                double price = Double.parseDouble(txtPrice.getText().trim());
                int stock = Integer.parseInt(txtStock.getText().trim());

                if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Please fill in all mandatory fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (isEdit) {
                    existingBook.setIsbn(isbn);
                    existingBook.setTitle(title);
                    existingBook.setAuthor(author);
                    existingBook.setPublisher(pub);
                    existingBook.setCategory(cat);
                    existingBook.setPrice(price);
                    existingBook.setStockQuantity(stock);
                    bookDAO.updateBook(existingBook);
                } else {
                    Book b = new Book(0, isbn, title, author, pub, cat, price, stock, null);
                    bookDAO.addBook(b);
                }

                dlg.dispose();
                refreshAll();
                ToastNotification.show(this, isEdit ? "Book record updated!" : "New book added to inventory!", ToastNotification.Type.SUCCESS);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Invalid price or stock quantity value.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        footer.add(btnCancel);
        footer.add(btnSave);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void addDialogField(JPanel panel, GridBagConstraints gbc, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppColors.FONT_BODY_BOLD);
        lbl.setForeground(AppColors.TEXT_DARK);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        if (comp instanceof JTextField) {
            ((JTextField) comp).setFont(AppColors.FONT_BODY);
            comp.setPreferredSize(new Dimension(264, 38));
        }
        panel.add(comp, gbc);
        gbc.gridy++;
    }
}
