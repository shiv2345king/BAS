package com.bas.ui;

import com.bas.config.AppColors;
import com.bas.dao.BookDAO;
import com.bas.dao.BookRequestDAO;
import com.bas.dao.FeedbackDAO;
import com.bas.dao.OrderDAO;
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
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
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
 * Customer Dashboard (Shiladitya Saha).
 * Features:
 * 1. Browse inventory & verify real-time stock (Functions 1 & 5)
 * 2. Manage Shopping Cart & Checkout (Functions 2 & 8)
 * 3. Request a Book (Function 6)
 * 4. Order History & Payment Receipts (Functions 10 & 11)
 * 5. Submit Feedback & Star Ratings (Function 12 - DFD 0.4)
 * Enhanced with upscale Warm Beige aesthetic and animated Toast notifications.
 */
public class CustomerDashboard extends JFrame {

    private final User currentUser;
    private final BookDAO bookDAO = new BookDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final BookRequestDAO bookRequestDAO = new BookRequestDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    // Catalog & Search
    private DefaultTableModel modelCatalog;
    private JTable tblCatalog;
    private JTextField txtSearch;
    private JComboBox<String> cmbCategory;
    private JSpinner spinQty;

    // Cart
    private final List<OrderItem> cartItems = new ArrayList<>();
    private DefaultTableModel modelCart;
    private JTable tblCart;
    private JLabel lblCartTotal;
    private JComboBox<String> cmbPaymentMode;

    // Requests
    private DefaultTableModel modelRequests;
    private JTable tblRequests;
    private JTextField txtReqTitle;
    private JTextField txtReqAuthor;
    private JTextField txtReqPublisher;
    private JTextField txtReqNotes;

    // Order History
    private DefaultTableModel modelOrders;
    private JTable tblOrders;

    // Feedback
    private DefaultTableModel modelFeedback;
    private JTable tblFeedback;
    private JTextField txtFbBookTitle;
    private JComboBox<Integer> cmbRating;
    private JTextArea txtFbComment;

    public CustomerDashboard(User user) {
        super("Bookshop Automation Software (BAS) — Customer Portal");
        this.currentUser = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(Math.min(1420, java.awt.Toolkit.getDefaultToolkit().getScreenSize().width - 30), Math.min(890, java.awt.Toolkit.getDefaultToolkit().getScreenSize().height - 50));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        initHeader();
        initTabs();

        refreshCatalog();
        refreshMyOrders();
        refreshMyRequests();
        refreshFeedbackList();
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppColors.ESPRESSO_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        com.bas.ui.components.BookLogo logo = new com.bas.ui.components.BookLogo(48);
        JLabel title = new JLabel("Heritage Bookstore Portal");
        title.setFont(AppColors.FONT_TITLE);
        title.setForeground(AppColors.CARD_WHITE);

        JLabel badge = new JLabel("  CUSTOMER LOUNGE  ");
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
        JLabel userInfo = new JLabel("Welcome, " + currentUser.getFullName());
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
        tabs.setRoleCaption("Customer Lounge");
        tabs.setFont(AppColors.FONT_SUBHEADER);
        tabs.setBackground(AppColors.BEIGE_SURFACE);
        tabs.setForeground(AppColors.TEXT_DARK);

        tabs.addTab(" 📖 Discover Books ", new com.bas.ui.components.DiscoverPanel(b -> addBookToCart(b, 1)));
        tabs.addTab(" 🔍 Browse Catalogue ", createCatalogPanel());
        tabs.addTab(" 🛍️ My Cart & Checkout ", createCartPanel());
        tabs.addTab(" 📬 Request a Book ", createRequestBookPanel());
        tabs.addTab(" 📜 My Orders ", createOrdersPanel());
        tabs.addTab(" ⭐ Feedback & Reviews ", createFeedbackPanel());

        JPanel tabWrapper = new JPanel(new BorderLayout());
        tabWrapper.setOpaque(false);
        tabWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        tabWrapper.add(tabs, BorderLayout.CENTER);
        add(tabWrapper, BorderLayout.CENTER);

        com.bas.ui.components.FadeIn fadeFx = com.bas.ui.components.FadeIn.install(this, tabWrapper);
        tabs.addChangeListener(e -> fadeFx.pulse());
    }

    // === TAB 1: BROWSE & SEARCH (Function 1 & 5) ===
    private JPanel createCatalogPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        searchBar.setOpaque(false);

        JLabel lblSearch = new JLabel("Search Title, Author, or ISBN:");
        lblSearch.setFont(AppColors.FONT_BODY_BOLD);
        txtSearch = new JTextField(16);
        txtSearch.setFont(AppColors.FONT_BODY);

        JLabel lblCat = new JLabel("Category:");
        lblCat.setFont(AppColors.FONT_BODY_BOLD);
        cmbCategory = new JComboBox<>(new String[]{"All"});
        cmbCategory.setFont(AppColors.FONT_BODY);

        RoundedButton btnSearch = new RoundedButton("Search", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnSearch.setPreferredSize(new Dimension(99, 38));
        btnSearch.addActionListener(e -> filterCatalog());

        RoundedButton btnReset = new RoundedButton("Clear", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnReset.setPreferredSize(new Dimension(88, 38));
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cmbCategory.setSelectedIndex(0);
            refreshCatalog();
        });

        searchBar.add(lblSearch);
        searchBar.add(txtSearch);
        searchBar.add(lblCat);
        searchBar.add(cmbCategory);
        searchBar.add(btnSearch);
        searchBar.add(btnReset);
        panel.add(searchBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Book Title", "Author", "Publisher", "Category", "Price (₹)", "Stock Availability"};
        modelCatalog = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCatalog = new JTable(modelCatalog);
        TableStyler.styleTable(tblCatalog);
        tblCatalog.getColumnModel().getColumn(0).setPreferredWidth(35);
        tblCatalog.getColumnModel().getColumn(1).setPreferredWidth(230);
        tblCatalog.getColumnModel().getColumn(2).setPreferredWidth(140);
        tblCatalog.getColumnModel().getColumn(3).setPreferredWidth(120);
        tblCatalog.getColumnModel().getColumn(4).setPreferredWidth(110);
        tblCatalog.getColumnModel().getColumn(5).setPreferredWidth(75);
        tblCatalog.getColumnModel().getColumn(6).setPreferredWidth(120);

        JScrollPane sp = new JScrollPane(tblCatalog);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        // Book spotlight: generated cover art for the selected row
        com.bas.ui.components.BookPreviewPanel spotlight = new com.bas.ui.components.BookPreviewPanel();
        panel.add(spotlight, BorderLayout.EAST);
        tblCatalog.getSelectionModel().addListSelectionListener(ev -> {
            if (ev.getValueIsAdjusting()) return;
            int r = tblCatalog.getSelectedRow();
            if (r < 0) { spotlight.showBook(null); return; }
            spotlight.showBook(bookDAO.getBookById((int) modelCatalog.getValueAt(r, 0)));
        });

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        bottomBar.setOpaque(false);

        JLabel lblQty = new JLabel("Quantity:");
        lblQty.setFont(AppColors.FONT_BODY_BOLD);
        spinQty = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
        spinQty.setPreferredSize(new Dimension(72, 38));

        RoundedButton btnAddToCart = new RoundedButton("🛒 Add to My Cart", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnAddToCart.setPreferredSize(new Dimension(187, 43));
        btnAddToCart.addActionListener(e -> addItemToCart());

        bottomBar.add(lblQty);
        bottomBar.add(spinQty);
        bottomBar.add(btnAddToCart);
        panel.add(bottomBar, BorderLayout.SOUTH);

        return panel;
    }

    private void filterCatalog() {
        String keyword = txtSearch.getText();
        String cat = (String) cmbCategory.getSelectedItem();
        List<Book> list = bookDAO.searchBooks(keyword, cat);
        populateCatalogTable(list);
    }

    private void refreshCatalog() {
        List<String> categories = bookDAO.getDistinctCategories();
        cmbCategory.removeAllItems();
        for (String c : categories) cmbCategory.addItem(c);

        populateCatalogTable(bookDAO.getAllBooks());
    }

    private void populateCatalogTable(List<Book> books) {
        modelCatalog.setRowCount(0);
        for (Book b : books) {
            String stockLabel = b.getStockQuantity() > 0 ? "In Stock (" + b.getStockQuantity() + ")" : "OUT OF STOCK";
            modelCatalog.addRow(new Object[]{
                    b.getId(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getPublisher(),
                    b.getCategory(),
                    String.format("%.2f", b.getPrice()),
                    stockLabel
            });
        }
    }

    private void addItemToCart() {
        int row = tblCatalog.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int bookId = (int) modelCatalog.getValueAt(row, 0);
        Book b = bookDAO.getBookById(bookId);
        if (b == null) return;

        if (b.getStockQuantity() <= 0) {
            JOptionPane.showMessageDialog(this, "This title is currently Out of Stock.\nYou can request it via the 'Request a Book' tab!", "Out of Stock", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        addBookToCart(b, (Integer) spinQty.getValue());
    }

    /** Adds a book to the cart with stock checks (used by the table view and the Discover grid). */
    private void addBookToCart(Book b, int qty) {
        int bookId = b.getId();
        if (b.getStockQuantity() <= 0) {
            ToastNotification.show(this, "\"" + b.getTitle() + "\" is out of stock. Try the Request a Book tab!", ToastNotification.Type.ERROR);
            return;
        }
        int inCart = 0;
        for (OrderItem item : cartItems) {
            if (item.getBookId() == bookId) inCart += item.getQuantity();
        }

        if (inCart + qty > b.getStockQuantity()) {
            JOptionPane.showMessageDialog(this, "Cannot add " + qty + " more. Only " + b.getStockQuantity() + " units available in stock.", "Stock Limit", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean found = false;
        for (OrderItem item : cartItems) {
            if (item.getBookId() == bookId) {
                item.setQuantity(item.getQuantity() + qty);
                found = true;
                break;
            }
        }
        if (!found) {
            cartItems.add(new OrderItem(b.getId(), b.getTitle(), qty, b.getPrice()));
        }

        refreshCartTable();
        ToastNotification.show(this, "Added to cart: " + b.getTitle() + " (Qty: " + qty + ")", ToastNotification.Type.SUCCESS);
    }

    // === TAB 2: MY CART & CHECKOUT (Function 2 & 8) ===
    private JPanel createCartPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel title = new JLabel("Your Shopping Cart & Order Summary");
        title.setFont(AppColors.FONT_HEADER);
        title.setForeground(AppColors.TEXT_DARK);
        panel.add(title, BorderLayout.NORTH);

        String[] cols = {"Book Title", "Unit Price (₹)", "Quantity", "Subtotal (₹)"};
        modelCart = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCart = new JTable(modelCart);
        tblCart.putClientProperty("emptyTitle", "Your cart is empty");
        tblCart.putClientProperty("emptySub", "Browse the catalogue and add a few books you love.");
        TableStyler.styleTable(tblCart);

        JScrollPane sp = new JScrollPane(tblCart);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.setOpaque(false);

        JPanel totalBar = new JPanel(new BorderLayout());
        totalBar.setOpaque(true);
        totalBar.setBackground(AppColors.BEIGE_SURFACE);
        totalBar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblPayMode = new JLabel("Payment Method: ");
        lblPayMode.setFont(AppColors.FONT_BODY_BOLD);
        cmbPaymentMode = new JComboBox<>(new String[]{"CARD", "UPI", "CASH"});
        cmbPaymentMode.setFont(AppColors.FONT_BODY);

        JPanel payPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        payPanel.setOpaque(false);
        payPanel.add(lblPayMode);
        payPanel.add(cmbPaymentMode);

        lblCartTotal = new JLabel("Total: ₹ 0.00");
        lblCartTotal.setFont(AppColors.FONT_NUMBER.deriveFont(26f));
        lblCartTotal.setForeground(AppColors.BEIGE_PRIMARY);

        totalBar.add(payPanel, BorderLayout.WEST);
        totalBar.add(lblCartTotal, BorderLayout.EAST);
        bottom.add(totalBar, BorderLayout.NORTH);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        btnBar.setOpaque(false);

        RoundedButton btnRemove = new RoundedButton("Remove Selected", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnRemove.addActionListener(e -> {
            int row = tblCart.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an item to remove from cart.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            cartItems.remove(row);
            refreshCartTable();
            ToastNotification.show(this, "Item removed from cart.", ToastNotification.Type.INFO);
        });

        RoundedButton btnClear = new RoundedButton("Empty Cart", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnClear.addActionListener(e -> {
            cartItems.clear();
            refreshCartTable();
            ToastNotification.show(this, "Cart cleared.", ToastNotification.Type.INFO);
        });

        RoundedButton btnCheckout = new RoundedButton("💳 Checkout & Place Order", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnCheckout.setPreferredSize(new Dimension(253, 46));
        btnCheckout.addActionListener(e -> completeCustomerCheckout());

        btnBar.add(btnRemove);
        btnBar.add(btnClear);
        btnBar.add(btnCheckout);
        bottom.add(btnBar, BorderLayout.SOUTH);

        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshCartTable() {
        modelCart.setRowCount(0);
        double total = 0.0;
        for (OrderItem item : cartItems) {
            modelCart.addRow(new Object[]{
                    item.getBookTitle(),
                    String.format("%.2f", item.getUnitPrice()),
                    item.getQuantity(),
                    String.format("%.2f", item.getSubtotal())
            });
            total += item.getSubtotal();
        }
        lblCartTotal.setText(String.format("Total: ₹ %,.2f", total));
    }

    private void completeCustomerCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty! Browse the catalog to add books.", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double totalAmount = 0.0;
        for (OrderItem it : cartItems) totalAmount += it.getSubtotal();

        String paymentMode = (String) cmbPaymentMode.getSelectedItem();

        Order order = new Order();
        order.setCustomerId(currentUser.getId());
        order.setCustomerName(currentUser.getFullName());
        order.setTotalAmount(totalAmount);
        order.setPaymentMode(paymentMode);
        order.setPaymentStatus("COMPLETED");

        for (OrderItem it : cartItems) order.addItem(it);

        try {
            boolean success = orderDAO.processOrderTransaction(order);
            if (success) {
                ToastNotification.show(this, "Order placed successfully! Bill generated.", ToastNotification.Type.SUCCESS);
                BillReceiptDialog dlg = new BillReceiptDialog(this, order);
                dlg.setVisible(true);

                cartItems.clear();
                refreshCartTable();
                refreshCatalog();
                refreshMyOrders();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Order failed:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // === TAB 3: REQUEST UNAVAILABLE BOOKS (Function 6) ===
    private JPanel createRequestBookPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(14, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        RoundedPanel formPanel = new RoundedPanel(new GridBagLayout());
        formPanel.setBackgroundColor(AppColors.BEIGE_SURFACE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtReqTitle = new JTextField(18);
        txtReqAuthor = new JTextField(18);
        txtReqPublisher = new JTextField(18);
        txtReqNotes = new JTextField(18);

        addFormField(formPanel, gbc, "Book Title *:", txtReqTitle);
        addFormField(formPanel, gbc, "Author Name *:", txtReqAuthor);
        addFormField(formPanel, gbc, "Publisher (optional):", txtReqPublisher);
        addFormField(formPanel, gbc, "Notes / Requirement:", txtReqNotes);

        gbc.gridx = 1;
        RoundedButton btnSubmitReq = new RoundedButton("Submit Book Request", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnSubmitReq.setPreferredSize(new Dimension(220, 41));
        btnSubmitReq.addActionListener(e -> submitBookRequest());
        formPanel.add(btnSubmitReq, gbc);

        panel.add(formPanel, BorderLayout.NORTH);

        String[] cols = {"Request ID", "Book Title", "Author", "Publisher", "Notes", "Status", "Requested Date"};
        modelRequests = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRequests = new JTable(modelRequests);
        TableStyler.styleTable(tblRequests);

        JScrollPane sp = new JScrollPane(tblRequests);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        return panel;
    }

    private void submitBookRequest() {
        String title = txtReqTitle.getText().trim();
        String author = txtReqAuthor.getText().trim();
        String pub = txtReqPublisher.getText().trim();
        String notes = txtReqNotes.getText().trim();

        if (title.isEmpty() || author.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please provide the Book Title and Author.", "Input Missing", JOptionPane.WARNING_MESSAGE);
            return;
        }

        BookRequest req = new BookRequest(0, currentUser.getId(), currentUser.getFullName(), title, author, pub, notes, "PENDING", null);
        bookRequestDAO.createRequest(req);

        txtReqTitle.setText("");
        txtReqAuthor.setText("");
        txtReqPublisher.setText("");
        txtReqNotes.setText("");

        refreshMyRequests();
        ToastNotification.show(this, "Book request for '" + title + "' submitted to store!", ToastNotification.Type.SUCCESS);
    }

    private void refreshMyRequests() {
        modelRequests.setRowCount(0);
        List<BookRequest> list = bookRequestDAO.getRequestsByCustomer(currentUser.getId());
        for (BookRequest br : list) {
            modelRequests.addRow(new Object[]{
                    br.getId(),
                    br.getBookTitle(),
                    br.getAuthor(),
                    br.getPublisher() != null ? br.getPublisher() : "-",
                    br.getNotes() != null ? br.getNotes() : "-",
                    br.getStatus(),
                    br.getCreatedAt()
            });
        }
    }

    // === TAB 4: ORDER & PAYMENT HISTORY (Function 10 & 11) ===
    private JPanel createOrdersPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel info = new JLabel("Your Previous Purchases & Payment Receipts (Functions 10 & 11)");
        info.setFont(AppColors.FONT_SUBHEADER);
        info.setForeground(AppColors.TEXT_DARK);
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Invoice Number", "Total Amount (₹)", "Payment Mode", "Payment Status", "Date & Time"};
        modelOrders = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblOrders = new JTable(modelOrders);
        TableStyler.styleTable(tblOrders);

        JScrollPane sp = new JScrollPane(tblOrders);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        footer.setOpaque(false);

        RoundedButton btnViewReceipt = new RoundedButton("📄 View / Print Official Bill", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnViewReceipt.setPreferredSize(new Dimension(264, 43));
        btnViewReceipt.addActionListener(e -> {
            int row = tblOrders.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Select an order to view its invoice.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int orderId = (int) modelOrders.getValueAt(row, 0);
            Order o = orderDAO.getOrderById(orderId);
            if (o != null) {
                new BillReceiptDialog(this, o).setVisible(true);
            }
        });

        RoundedButton btnRefresh = new RoundedButton("Refresh", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnRefresh.addActionListener(e -> {
            refreshMyOrders();
            ToastNotification.show(this, "Order history refreshed.", ToastNotification.Type.INFO);
        });

        footer.add(btnRefresh);
        footer.add(btnViewReceipt);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshMyOrders() {
        modelOrders.setRowCount(0);
        List<Order> list = orderDAO.getOrdersByCustomer(currentUser.getId());
        for (Order o : list) {
            modelOrders.addRow(new Object[]{
                    o.getId(),
                    o.getOrderNumber(),
                    String.format("%.2f", o.getTotalAmount()),
                    o.getPaymentMode(),
                    o.getPaymentStatus(),
                    o.getCreatedAt()
            });
        }
    }

    // === TAB 5: GIVE FEEDBACK & RATINGS (Function 12 - DFD 0.4) ===
    private JPanel createFeedbackPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(14, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        RoundedPanel form = new RoundedPanel(new GridBagLayout());
        form.setBackgroundColor(AppColors.BEIGE_SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.gridx = 0;
        gbc.gridy = 0;

        txtFbBookTitle = new JTextField("General Bookshop Service", 18);
        cmbRating = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        txtFbComment = new JTextArea(3, 20);
        txtFbComment.setFont(AppColors.FONT_BODY);
        txtFbComment.setLineWrap(true);
        txtFbComment.setWrapStyleWord(true);
        JScrollPane spComment = new JScrollPane(txtFbComment);

        addFormField(form, gbc, "Book Title / Service:", txtFbBookTitle);
        addFormField(form, gbc, "Rating (1 to 5 Stars):", cmbRating);
        addFormField(form, gbc, "Your Comments / Review *:", spComment);

        gbc.gridx = 1;
        RoundedButton btnSendFeedback = new RoundedButton("Submit Rating & Feedback (0.4.1)", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnSendFeedback.setPreferredSize(new Dimension(264, 43));
        btnSendFeedback.addActionListener(e -> submitFeedback());
        form.add(btnSendFeedback, gbc);

        panel.add(form, BorderLayout.NORTH);

        String[] cols = {"ID", "Book / Service", "Stars", "Review Comments", "Date Submitted"};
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

    private void submitFeedback() {
        String book = txtFbBookTitle.getText().trim();
        int stars = (Integer) cmbRating.getSelectedItem();
        String comments = txtFbComment.getText().trim();

        if (comments.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please write a review comment.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Feedback fb = new Feedback(0, currentUser.getId(), currentUser.getFullName(), book, stars, comments, null);
            feedbackDAO.addFeedback(fb);
            txtFbComment.setText("");
            refreshFeedbackList();
            ToastNotification.show(this, "Thank you for your valuable feedback!", ToastNotification.Type.SUCCESS);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error submitting feedback: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshFeedbackList() {
        modelFeedback.setRowCount(0);
        List<Feedback> list = feedbackDAO.getFeedbackByCustomer(currentUser.getId());
        for (Feedback fb : list) {
            String starsStr = "★".repeat(Math.max(0, fb.getRating())) + "☆".repeat(Math.max(0, 5 - fb.getRating()));
            modelFeedback.addRow(new Object[]{
                    fb.getId(),
                    fb.getBookTitle(),
                    fb.getRating() + " (" + starsStr + ")",
                    fb.getComments(),
                    fb.getCreatedAt()
            });
        }
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppColors.FONT_BODY_BOLD);
        lbl.setForeground(AppColors.TEXT_DARK);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        if (comp instanceof JTextField || comp instanceof JComboBox) {
            comp.setFont(AppColors.FONT_BODY);
            comp.setPreferredSize(new Dimension(264, 38));
        }
        panel.add(comp, gbc);
        gbc.gridy++;
    }
}
