package com.bas.ui;

import com.bas.config.AppColors;
import com.bas.dao.BookDAO;
import com.bas.dao.BookRequestDAO;
import com.bas.dao.FeedbackDAO;
import com.bas.dao.OrderDAO;
import com.bas.dao.ReportDAO;
import com.bas.dao.UserDAO;
import com.bas.dao.VendorOrderDAO;
import com.bas.model.Book;
import com.bas.model.BookRequest;
import com.bas.model.Feedback;
import com.bas.model.User;
import com.bas.model.VendorOrder;
import com.bas.ui.components.RoundedButton;
import com.bas.ui.components.RoundedPanel;
import com.bas.ui.components.StatCard;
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
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Shop Owner Dashboard (Shirshendu Podder).
 * Features: Inventory Management (DFD 0.2), Sales Reports (DFD 0.6),
 * Vendor Supplies (DFD 0.5), Customer Demands & Feedback (DFD 0.4).
 * Enhanced with upscale Warm Beige aesthetic and animated Toast notifications.
 */
public class ShopOwnerDashboard extends JFrame {

    private final User currentUser;
    private final BookDAO bookDAO = new BookDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    private final VendorOrderDAO vendorOrderDAO = new VendorOrderDAO();
    private final BookRequestDAO bookRequestDAO = new BookRequestDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();
    private final UserDAO userDAO = new UserDAO();

    // Top Stat Cards
    private StatCard cardRevenue;
    private StatCard cardTitles;
    private StatCard cardStock;
    private StatCard cardLowStock;
    private StatCard cardDemands;

    // Inventory Table & Components
    private JTable tblBooks;
    private DefaultTableModel modelBooks;
    private JTextField txtSearchBook;
    private JComboBox<String> cmbCategoryFilter;

    // Reports Table & Components
    private JTable tblReport;
    private DefaultTableModel modelReport;
    private JTextField txtStartDate;
    private JTextField txtEndDate;
    private JLabel lblReportRevenue;
    private JLabel lblReportOrders;
    private JLabel lblReportBooks;

    // Vendor Orders Table
    private JTable tblVendorOrders;
    private DefaultTableModel modelVendorOrders;

    // Demands Table
    private JTable tblDemands;
    private DefaultTableModel modelDemands;

    // Feedback Table
    private JTable tblFeedback;
    private DefaultTableModel modelFeedback;
    private JLabel lblAvgRating;

    public ShopOwnerDashboard(User user) {
        super("Bookshop Automation Software (BAS) — Shop Owner Executive Portal");
        this.currentUser = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(Math.min(1420, java.awt.Toolkit.getDefaultToolkit().getScreenSize().width - 30), Math.min(890, java.awt.Toolkit.getDefaultToolkit().getScreenSize().height - 50));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        initHeader();
        initStats();
        initTabs();

        refreshAllData();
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

        JLabel badge = new JLabel("  SHOP OWNER EXECUTIVE  ");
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
        JLabel userInfo = new JLabel("Administrator: " + currentUser.getFullName());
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
        northStack.add(headerWrap, BorderLayout.NORTH);
        add(northStack, BorderLayout.NORTH);
    }

    private final JPanel northStack = new JPanel(new BorderLayout());
    private OwnerOverviewPanel overview;
    private JPanel statsPanel;

    private void initStats() {
        statsPanel = new JPanel(new GridLayout(1, 5, 14, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(14, 24, 8, 24));

        cardRevenue = new StatCard("Total Revenue", "₹ 0.00", "Lifetime Store Sales", AppColors.BEIGE_ACCENT, "₹");
        cardTitles = new StatCard("Book Titles", "0", "Unique ISBNs Cataloged", AppColors.BEIGE_PRIMARY, "📚");
        cardStock = new StatCard("Stock Units", "0 Units", "Available on Shelves", AppColors.SUCCESS_SAGE, "📦");
        cardLowStock = new StatCard("Low Stock Alert", "0", "Stock ≤ 5 Units", AppColors.DANGER_TERRACOTTA, "⚠");
        cardDemands = new StatCard("Customer Demands", "0", "Pending Book Demands", AppColors.BEIGE_PRIMARY, "📬");

        statsPanel.add(cardRevenue);
        statsPanel.add(cardTitles);
        statsPanel.add(cardStock);
        statsPanel.add(cardLowStock);
        statsPanel.add(cardDemands);

        northStack.setOpaque(false);
    }

    private void initTabs() {
        com.bas.ui.components.ModernTabbedPane tabs = new com.bas.ui.components.ModernTabbedPane();
        tabs.setRoleCaption("Shop Owner Executive");
        tabs.setFont(AppColors.FONT_SUBHEADER);
        tabs.setBackground(AppColors.BEIGE_SURFACE);
        tabs.setForeground(AppColors.TEXT_DARK);

        overview = new OwnerOverviewPanel(currentUser, statsPanel);
        tabs.addTab(" 🏠 Overview & Insights ", overview);
        tabs.addTab(" 📦 Manage Inventory ", createInventoryPanel());
        tabs.addTab(" 📊 Sales Reports ", createReportsPanel());
        tabs.addTab(" 🚚 Vendor Supplies ", createVendorSuppliesPanel());
        tabs.addTab(" 📝 Customer Requests ", createDemandsPanel());
        tabs.addTab(" ⭐ Customer Feedback ", createFeedbackPanel());

        JPanel tabWrapper = new JPanel(new BorderLayout());
        tabWrapper.setOpaque(false);
        tabWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        tabWrapper.add(tabs, BorderLayout.CENTER);
        add(tabWrapper, BorderLayout.CENTER);

        com.bas.ui.components.FadeIn fadeFx = com.bas.ui.components.FadeIn.install(this, tabWrapper);
        tabs.addChangeListener(e -> {
            fadeFx.pulse();
            if (tabs.getSelectedIndex() == 0) overview.refresh();
        });
    }

    // === TAB 1: INVENTORY MANAGEMENT (DFD 0.2) ===
    private JPanel createInventoryPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        // Filter Bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterBar.setOpaque(false);

        JLabel lblSearch = new JLabel("Search Books:");
        lblSearch.setFont(AppColors.FONT_BODY_BOLD);
        txtSearchBook = new JTextField(16);
        txtSearchBook.setFont(AppColors.FONT_BODY);

        JLabel lblCat = new JLabel("Category:");
        lblCat.setFont(AppColors.FONT_BODY_BOLD);
        cmbCategoryFilter = new JComboBox<>(new String[]{"All"});
        cmbCategoryFilter.setFont(AppColors.FONT_BODY);

        RoundedButton btnSearch = new RoundedButton("Search", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnSearch.setPreferredSize(new Dimension(105, 38));
        btnSearch.addActionListener(e -> searchBooks());

        RoundedButton btnReset = new RoundedButton("Reset", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnReset.setPreferredSize(new Dimension(88, 38));
        btnReset.addActionListener(e -> {
            txtSearchBook.setText("");
            cmbCategoryFilter.setSelectedIndex(0);
            refreshBooksTable();
        });

        filterBar.add(lblSearch);
        filterBar.add(txtSearchBook);
        filterBar.add(lblCat);
        filterBar.add(cmbCategoryFilter);
        filterBar.add(btnSearch);
        filterBar.add(btnReset);
        panel.add(filterBar, BorderLayout.NORTH);

        // Books Table
        String[] cols = {"ID", "ISBN", "Title", "Author", "Publisher", "Category", "Price (₹)", "Stock", "Status"};
        modelBooks = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblBooks = new JTable(modelBooks);
        TableStyler.styleTable(tblBooks);
        tblBooks.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblBooks.getColumnModel().getColumn(1).setPreferredWidth(120);
        tblBooks.getColumnModel().getColumn(2).setPreferredWidth(230);
        tblBooks.getColumnModel().getColumn(3).setPreferredWidth(140);
        tblBooks.getColumnModel().getColumn(4).setPreferredWidth(110);
        tblBooks.getColumnModel().getColumn(5).setPreferredWidth(110);
        tblBooks.getColumnModel().getColumn(6).setPreferredWidth(75);
        tblBooks.getColumnModel().getColumn(7).setPreferredWidth(60);
        tblBooks.getColumnModel().getColumn(8).setPreferredWidth(100);

        JScrollPane sp = new JScrollPane(tblBooks);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        // Action Buttons Bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        actionBar.setOpaque(false);

        RoundedButton btnAdd = new RoundedButton("+ Add Book Record", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnAdd.addActionListener(e -> showAddEditBookDialog(null));

        RoundedButton btnEdit = new RoundedButton("Edit Selected", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnEdit.addActionListener(e -> {
            int row = tblBooks.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a book to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modelBooks.getValueAt(row, 0);
            Book book = bookDAO.getBookById(id);
            if (book != null) showAddEditBookDialog(book);
        });

        RoundedButton btnAdjustStock = new RoundedButton("Restock / Adjust", AppColors.BEIGE_ACCENT, AppColors.BEIGE_ACCENT_HOVER, AppColors.CARD_WHITE);
        btnAdjustStock.addActionListener(e -> {
            int row = tblBooks.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a book to adjust stock.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modelBooks.getValueAt(row, 0);
            String title = (String) modelBooks.getValueAt(row, 2);
            String input = JOptionPane.showInputDialog(this, "Enter quantity to add to stock for:\n" + title, "Quick Restock", JOptionPane.QUESTION_MESSAGE);
            if (input != null && !input.trim().isEmpty()) {
                try {
                    int delta = Integer.parseInt(input.trim());
                    bookDAO.updateStock(id, delta);
                    refreshAllData();
                    ToastNotification.show(this, "Stock adjusted for " + title, ToastNotification.Type.SUCCESS);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid number entered.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        RoundedButton btnDelete = new RoundedButton("Delete Book", AppColors.DANGER_TERRACOTTA, new java.awt.Color(165, 42, 42), AppColors.CARD_WHITE);
        btnDelete.addActionListener(e -> {
            int row = tblBooks.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a book to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modelBooks.getValueAt(row, 0);
            String title = (String) modelBooks.getValueAt(row, 2);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete:\n" + title + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                bookDAO.deleteBook(id);
                refreshAllData();
                ToastNotification.show(this, "Book deleted from inventory.", ToastNotification.Type.INFO);
            }
        });

        actionBar.add(btnAdd);
        actionBar.add(btnEdit);
        actionBar.add(btnAdjustStock);
        actionBar.add(btnDelete);
        panel.add(actionBar, BorderLayout.SOUTH);

        return panel;
    }

    // === TAB 2: SALES REPORTS & PERIOD ANALYTICS (DFD 0.6) ===
    private JPanel createReportsPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        // Date Period Selector Bar (0.6.1 Receive Report Request)
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterBar.setOpaque(false);

        JLabel lblStart = new JLabel("Start Date (YYYY-MM-DD):");
        lblStart.setFont(AppColors.FONT_BODY_BOLD);
        txtStartDate = new JTextField(10);
        txtStartDate.setFont(AppColors.FONT_BODY);

        JLabel lblEnd = new JLabel("End Date (YYYY-MM-DD):");
        lblEnd.setFont(AppColors.FONT_BODY_BOLD);
        txtEndDate = new JTextField(10);
        txtEndDate.setFont(AppColors.FONT_BODY);

        String todayStr = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        txtEndDate.setText(todayStr);

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        txtStartDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(cal.getTime()));

        RoundedButton btnGenerate = new RoundedButton("Generate Report", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnGenerate.setPreferredSize(new Dimension(154, 38));
        btnGenerate.addActionListener(e -> {
            generateSalesReport();
            ToastNotification.show(this, "Sales Report generated successfully.", ToastNotification.Type.INFO);
        });

        RoundedButton btnAllTime = new RoundedButton("All Time", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnAllTime.setPreferredSize(new Dimension(99, 38));
        btnAllTime.addActionListener(e -> {
            txtStartDate.setText("");
            txtEndDate.setText("");
            generateSalesReport();
        });

        filterBar.add(lblStart);
        filterBar.add(txtStartDate);
        filterBar.add(lblEnd);
        filterBar.add(txtEndDate);
        filterBar.add(btnGenerate);
        filterBar.add(btnAllTime);
        panel.add(filterBar, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);

        // Summary KPI Bar
        JPanel summaryBar = new JPanel(new GridLayout(1, 3, 10, 0));
        summaryBar.setOpaque(false);
        summaryBar.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));

        lblReportRevenue = new SummaryChip("Period Revenue: ₹ 0.00");
        lblReportRevenue.setFont(AppColors.FONT_SUBHEADER);
        lblReportRevenue.setForeground(AppColors.ESPRESSO_DARK);
        lblReportRevenue.setOpaque(true);
        lblReportRevenue.setBackground(AppColors.BEIGE_SURFACE);
        lblReportRevenue.setBorder(BorderFactory.createLineBorder(AppColors.BEIGE_BORDER, 1));

        lblReportOrders = new SummaryChip("Completed Orders: 0");
        lblReportOrders.setFont(AppColors.FONT_SUBHEADER);
        lblReportOrders.setForeground(AppColors.TEXT_DARK);
        lblReportOrders.setOpaque(true);
        lblReportOrders.setBackground(AppColors.BEIGE_SURFACE);
        lblReportOrders.setBorder(BorderFactory.createLineBorder(AppColors.BEIGE_BORDER, 1));

        lblReportBooks = new SummaryChip("Books Sold: 0 Units");
        lblReportBooks.setFont(AppColors.FONT_SUBHEADER);
        lblReportBooks.setForeground(AppColors.BEIGE_PRIMARY);
        lblReportBooks.setOpaque(true);
        lblReportBooks.setBackground(AppColors.BEIGE_SURFACE);
        lblReportBooks.setBorder(BorderFactory.createLineBorder(AppColors.BEIGE_BORDER, 1));

        summaryBar.add(lblReportRevenue);
        summaryBar.add(lblReportOrders);
        summaryBar.add(lblReportBooks);
        center.add(summaryBar, BorderLayout.NORTH);

        String[] cols = {"Order No", "Date & Time", "Customer", "Book Title", "Qty", "Price (₹)", "Subtotal (₹)", "Mode"};
        modelReport = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblReport = new JTable(modelReport);
        TableStyler.styleTable(tblReport);
        JScrollPane sp = new JScrollPane(tblReport);
        TableStyler.styleScrollPane(sp);
        center.add(sp, BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        footer.setOpaque(false);

        RoundedButton btnTopBooks = new RoundedButton("Top Selling Books", AppColors.BEIGE_ACCENT, AppColors.BEIGE_ACCENT_HOVER, AppColors.CARD_WHITE);
        btnTopBooks.addActionListener(e -> showTopBooksDialog());

        RoundedButton btnPrintReport = new RoundedButton("Print / Export Report", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnPrintReport.addActionListener(e -> {
            try {
                boolean complete = tblReport.print(JTable.PrintMode.FIT_WIDTH,
                        new java.text.MessageFormat("BAS Sales Report — " + txtStartDate.getText() + " to " + txtEndDate.getText()),
                        new java.text.MessageFormat("Page — {0}"));
                if (complete) {
                    ToastNotification.show(this, "Sales Report printed successfully.", ToastNotification.Type.SUCCESS);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Print error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        footer.add(btnTopBooks);
        footer.add(btnPrintReport);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    // === TAB 3: VENDOR SUPPLIES (DFD 0.5) ===
    private JPanel createVendorSuppliesPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel info = new JLabel("Supplier Orders & Automatic Stock Inflow Management (DFD 0.5)");
        info.setFont(AppColors.FONT_SUBHEADER);
        info.setForeground(AppColors.TEXT_DARK);
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"Supply ID", "Vendor Name", "Book Title", "Qty", "Cost/Unit (₹)", "Total Cost (₹)", "Status", "Invoice No", "Ordered At", "Delivered At"};
        modelVendorOrders = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblVendorOrders = new JTable(modelVendorOrders);
        TableStyler.styleTable(tblVendorOrders);
        JScrollPane sp = new JScrollPane(tblVendorOrders);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        footer.setOpaque(false);

        RoundedButton btnNewSupplyOrder = new RoundedButton("+ Order Books from Vendor", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnNewSupplyOrder.setPreferredSize(new Dimension(242, 43));
        btnNewSupplyOrder.addActionListener(e -> showCreateVendorOrderDialog());

        RoundedButton btnRefresh = new RoundedButton("Refresh", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnRefresh.addActionListener(e -> {
            refreshVendorOrders();
            ToastNotification.show(this, "Vendor orders refreshed.", ToastNotification.Type.INFO);
        });

        footer.add(btnRefresh);
        footer.add(btnNewSupplyOrder);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    // === TAB 4: CUSTOMER DEMANDS / BOOK REQUESTS ===
    private JPanel createDemandsPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel info = new JLabel("Customer Demands for Unavailable Titles (Request Management)");
        info.setFont(AppColors.FONT_SUBHEADER);
        info.setForeground(AppColors.TEXT_DARK);
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"Req ID", "Customer Name", "Requested Title", "Author", "Publisher", "Customer Notes", "Status", "Date"};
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

        RoundedButton btnFulfill = new RoundedButton("Mark Fulfilled", AppColors.SUCCESS_SAGE, new java.awt.Color(35, 100, 70), AppColors.CARD_WHITE);
        btnFulfill.addActionListener(e -> updateDemandStatus("FULFILLED"));

        RoundedButton btnOrderVendor = new RoundedButton("Forward to Vendor", AppColors.BEIGE_ACCENT, AppColors.BEIGE_ACCENT_HOVER, AppColors.CARD_WHITE);
        btnOrderVendor.addActionListener(e -> updateDemandStatus("ORDERED_FROM_VENDOR"));

        RoundedButton btnReject = new RoundedButton("Reject Demand", AppColors.DANGER_TERRACOTTA, new java.awt.Color(165, 42, 42), AppColors.CARD_WHITE);
        btnReject.addActionListener(e -> updateDemandStatus("REJECTED"));

        footer.add(btnOrderVendor);
        footer.add(btnFulfill);
        footer.add(btnReject);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    // === TAB 5: CUSTOMER FEEDBACK & RATINGS (DFD 0.4) ===
    private JPanel createFeedbackPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Customer Reviews, Ratings & Service Feedback (DFD 0.4)");
        title.setFont(AppColors.FONT_SUBHEADER);
        title.setForeground(AppColors.TEXT_DARK);

        lblAvgRating = new JLabel("Average Customer Rating: 5.0 / 5.0 ★");
        lblAvgRating.setFont(AppColors.FONT_SUBHEADER);
        lblAvgRating.setForeground(AppColors.BEIGE_ACCENT);

        top.add(title, BorderLayout.WEST);
        top.add(lblAvgRating, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Customer Name", "Book / Subject", "Rating (Stars)", "Comments / Feedback", "Submitted At"};
        modelFeedback = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblFeedback = new JTable(modelFeedback);
        TableStyler.styleTable(tblFeedback);
        tblFeedback.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblFeedback.getColumnModel().getColumn(1).setPreferredWidth(160);
        tblFeedback.getColumnModel().getColumn(2).setPreferredWidth(180);
        tblFeedback.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblFeedback.getColumnModel().getColumn(4).setPreferredWidth(350);
        tblFeedback.getColumnModel().getColumn(5).setPreferredWidth(140);

        JScrollPane sp = new JScrollPane(tblFeedback);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        footer.setOpaque(false);
        RoundedButton btnGenerateReport = new RoundedButton("Generate Feedback Report (0.4.4)", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnGenerateReport.setPreferredSize(new Dimension(286, 43));
        btnGenerateReport.addActionListener(e -> {
            try {
                boolean complete = tblFeedback.print(JTable.PrintMode.FIT_WIDTH,
                        new java.text.MessageFormat("BAS Customer Feedback & Quality Audit Report"),
                        new java.text.MessageFormat("Page — {0}"));
                if (complete) {
                    ToastNotification.show(this, "Feedback Report exported successfully.", ToastNotification.Type.SUCCESS);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Print error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        footer.add(btnGenerateReport);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    // === DATA REFRESH METHODS ===
    public void refreshAllData() {
        refreshTopStats();
        refreshCategories();
        refreshBooksTable();
        generateSalesReport();
        refreshVendorOrders();
        refreshDemands();
        refreshFeedback();
        if (overview != null) overview.refresh();
    }

    private void refreshTopStats() {
        double revenue = orderDAO.getTotalRevenue();
        int titles = bookDAO.getTotalBookTitles();
        int totalUnits = bookDAO.getTotalStockUnits();
        int lowStock = bookDAO.getLowStockCount(5);
        int pendingDemands = bookRequestDAO.getPendingCount();

        cardRevenue.setValue(String.format("₹ %,.2f", revenue));
        cardTitles.setValue(String.valueOf(titles));
        cardStock.setValue(totalUnits + " Units");
        cardLowStock.setValue(String.valueOf(lowStock));
        cardDemands.setValue(String.valueOf(pendingDemands));
    }

    private void refreshCategories() {
        List<String> categories = bookDAO.getDistinctCategories();
        cmbCategoryFilter.removeAllItems();
        for (String cat : categories) {
            cmbCategoryFilter.addItem(cat);
        }
    }

    private void refreshBooksTable() {
        modelBooks.setRowCount(0);
        List<Book> books = bookDAO.getAllBooks();
        for (Book b : books) {
            String status = b.getStockQuantity() > 5 ? "In Stock" : (b.getStockQuantity() > 0 ? "Low Stock" : "Out of Stock");
            modelBooks.addRow(new Object[]{
                    b.getId(),
                    b.getIsbn(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getPublisher(),
                    b.getCategory(),
                    String.format("%.2f", b.getPrice()),
                    b.getStockQuantity(),
                    status
            });
        }
    }

    private void searchBooks() {
        String keyword = txtSearchBook.getText();
        String cat = (String) cmbCategoryFilter.getSelectedItem();
        List<Book> results = bookDAO.searchBooks(keyword, cat);
        modelBooks.setRowCount(0);
        for (Book b : results) {
            String status = b.getStockQuantity() > 5 ? "In Stock" : (b.getStockQuantity() > 0 ? "Low Stock" : "Out of Stock");
            modelBooks.addRow(new Object[]{
                    b.getId(),
                    b.getIsbn(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getPublisher(),
                    b.getCategory(),
                    String.format("%.2f", b.getPrice()),
                    b.getStockQuantity(),
                    status
            });
        }
    }

    private void generateSalesReport() {
        String start = txtStartDate.getText();
        String end = txtEndDate.getText();
        ReportDAO.SalesReportSummary summary = reportDAO.generateSalesReport(start, end);

        modelReport.setRowCount(0);
        for (ReportDAO.SalesReportRow row : summary.getRows()) {
            modelReport.addRow(new Object[]{
                    row.getOrderNumber(),
                    row.getDate(),
                    row.getCustomerName(),
                    row.getBookTitle(),
                    row.getQuantity(),
                    String.format("%.2f", row.getUnitPrice()),
                    String.format("%.2f", row.getSubtotal()),
                    row.getPaymentMode()
            });
        }

        lblReportRevenue.setText(String.format("Period Revenue: ₹ %,.2f", summary.getTotalRevenue()));
        lblReportOrders.setText(String.format("Completed Orders: %d", summary.getTotalOrders()));
        lblReportBooks.setText(String.format("Books Sold: %d Units", summary.getTotalBooksSold()));
    }

    private void refreshVendorOrders() {
        modelVendorOrders.setRowCount(0);
        List<VendorOrder> orders = vendorOrderDAO.getAllVendorOrders();
        for (VendorOrder vo : orders) {
            modelVendorOrders.addRow(new Object[]{
                    vo.getId(),
                    vo.getVendorName(),
                    vo.getBookTitle(),
                    vo.getQuantity(),
                    String.format("%.2f", vo.getUnitPrice()),
                    String.format("%.2f", vo.getTotalCost()),
                    vo.getStatus(),
                    vo.getInvoiceNumber() != null ? vo.getInvoiceNumber() : "-",
                    vo.getCreatedAt(),
                    vo.getDeliveredAt() != null ? vo.getDeliveredAt() : "Pending"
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
        double avg = feedbackDAO.getAverageRating();
        lblAvgRating.setText(String.format("Average Customer Rating: %.1f / 5.0 ★", avg));
    }

    private void updateDemandStatus(String newStatus) {
        int row = tblDemands.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a demand request from the table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) modelDemands.getValueAt(row, 0);
        bookRequestDAO.updateStatus(id, newStatus);
        refreshDemands();
        refreshTopStats();
        ToastNotification.show(this, "Request status updated to " + newStatus, ToastNotification.Type.SUCCESS);
    }

    // === DIALOGS: ADD/EDIT BOOK & CREATE VENDOR ORDER ===
    private void showAddEditBookDialog(Book existingBook) {
        boolean isEdit = existingBook != null;
        JDialog dlg = new JDialog(this, isEdit ? "Update Book Record (0.2.2)" : "Add New Book Record (0.2.1)", true);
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
        addDialogField(form, gbc, "Initial Stock *:", txtStock);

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
                refreshAllData();
                ToastNotification.show(this, isEdit ? "Book record updated!" : "New book added to catalog!", ToastNotification.Type.SUCCESS);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Invalid price or stock quantity value.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        footer.add(btnCancel);
        footer.add(btnSave);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void showCreateVendorOrderDialog() {
        JDialog dlg = new JDialog(this, "Order Books from Vendor (DFD 0.5.1)", true);
        dlg.setSize(500, 440);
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

        List<User> vendors = userDAO.getUsersByRole("VENDOR");
        JComboBox<User> cmbVendor = new JComboBox<>(vendors.toArray(new User[0]));

        List<Book> books = bookDAO.getAllBooks();
        JComboBox<Book> cmbBooks = new JComboBox<>(books.toArray(new Book[0]));

        JTextField txtQuantity = new JTextField("20", 18);
        JTextField txtUnitPrice = new JTextField("450.00", 18);

        addDialogField(form, gbc, "Select Vendor:", cmbVendor);
        addDialogField(form, gbc, "Select Book:", cmbBooks);
        addDialogField(form, gbc, "Quantity to Supply:", txtQuantity);
        addDialogField(form, gbc, "Wholesale Price (₹):", txtUnitPrice);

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

        RoundedButton btnSubmit = new RoundedButton("Send Supply Order", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnSubmit.addActionListener(e -> {
            try {
                User selectedVendor = (User) cmbVendor.getSelectedItem();
                Book selectedBook = (Book) cmbBooks.getSelectedItem();
                int qty = Integer.parseInt(txtQuantity.getText().trim());
                double price = Double.parseDouble(txtUnitPrice.getText().trim());

                if (selectedVendor == null || selectedBook == null || qty <= 0 || price <= 0) {
                    JOptionPane.showMessageDialog(dlg, "Invalid order entries.", "Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                VendorOrder vo = new VendorOrder(
                        0,
                        selectedVendor.getId(),
                        selectedVendor.getFullName(),
                        selectedBook.getId(),
                        selectedBook.getTitle(),
                        qty,
                        price,
                        qty * price,
                        "PENDING",
                        "",
                        null,
                        null
                );

                vendorOrderDAO.createVendorOrder(vo);
                dlg.dispose();
                refreshVendorOrders();
                ToastNotification.show(this, "Purchase order sent to " + selectedVendor.getFullName(), ToastNotification.Type.SUCCESS);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error creating order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        footer.add(btnCancel);
        footer.add(btnSubmit);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void showTopBooksDialog() {
        JDialog dlg = new JDialog(this, "Top-Selling Books Ranking", true);
        dlg.setSize(540, 400);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        String[] cols = {"Rank", "Book Title", "Total Units Sold", "Total Revenue (₹)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable tbl = new JTable(model);
        TableStyler.styleTable(tbl);

        List<ReportDAO.TopBookStat> topBooks = reportDAO.getTopSellingBooks(10);
        int rank = 1;
        for (ReportDAO.TopBookStat s : topBooks) {
            model.addRow(new Object[]{
                    "#" + rank++,
                    s.getTitle(),
                    s.getTotalQuantitySold() + " units",
                    String.format("₹ %,.2f", s.getTotalRevenue())
            });
        }

        JScrollPane sp = new JScrollPane(tbl);
        TableStyler.styleScrollPane(sp);
        dlg.add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(AppColors.BEIGE_CANVAS);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BEIGE_BORDER));

        RoundedButton btnClose = new RoundedButton("Close", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnClose.addActionListener(e -> dlg.dispose());
        footer.add(btnClose);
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
        } else if (comp instanceof JComboBox) {
            comp.setFont(AppColors.FONT_BODY);
            comp.setPreferredSize(new Dimension(264, 38));
        }
        panel.add(comp, gbc);
        gbc.gridy++;
    }

    /** Rounded summary chip used on the sales report strip. */
    private static class SummaryChip extends JLabel {
        SummaryChip(String text) {
            super(text, JLabel.CENTER);
            setFont(AppColors.sans(700, 14.5f));
            setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        }

        @Override
        public boolean isOpaque() {
            return false;
        }

        @Override
        protected void paintComponent(java.awt.Graphics g0) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) g0.create();
            com.bas.ui.components.ImageFactory.applyQuality(g);
            g.setColor(AppColors.BEIGE_SURFACE_LIGHT);
            g.fill(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
            g.setColor(AppColors.BEIGE_BORDER);
            g.draw(new java.awt.geom.RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 16, 16));
            g.setColor(AppColors.BEIGE_ACCENT);
            g.fill(new java.awt.geom.RoundRectangle2D.Float(0, 10, 4, getHeight() - 20, 4, 4));
            g.dispose();
            super.paintComponent(g0);
        }
    }
}
