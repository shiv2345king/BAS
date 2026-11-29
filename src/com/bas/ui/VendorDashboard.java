package com.bas.ui;

import com.bas.config.AppColors;
import com.bas.dao.BookDAO;
import com.bas.dao.VendorOrderDAO;
import com.bas.model.Book;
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
import javax.swing.JTextArea;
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
import java.util.Date;
import java.util.List;

/**
 * Vendor Dashboard (Shivam Gupta).
 * Features:
 * - Pending Orders viewing (0.5.1 & 0.5.2)
 * - Order delivery confirmation & Invoice bill generation (0.5.3)
 * - Automatic Inventory Stock Update (0.5.4)
 * - Previous supply orders & payment history
 * Enhanced with upscale Warm Beige aesthetic and animated Toast notifications.
 */
public class VendorDashboard extends JFrame {

    private final User currentUser;
    private final VendorOrderDAO vendorOrderDAO = new VendorOrderDAO();
    private final BookDAO bookDAO = new BookDAO();

    // Stats
    private StatCard cardPending;
    private StatCard cardDelivered;
    private StatCard cardEarnings;

    // Pending Orders Tab
    private DefaultTableModel modelPending;
    private JTable tblPending;

    // Delivery & Payment History Tab
    private DefaultTableModel modelHistory;
    private JTable tblHistory;

    public VendorDashboard(User user) {
        super("Bookshop Automation Software (BAS) — Vendor Supply Portal");
        this.currentUser = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(Math.min(1420, java.awt.Toolkit.getDefaultToolkit().getScreenSize().width - 30), Math.min(890, java.awt.Toolkit.getDefaultToolkit().getScreenSize().height - 50));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        initHeader();
        initStats();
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

        JLabel badge = new JLabel("  VENDOR / SUPPLIER PORTAL  ");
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
        JLabel userInfo = new JLabel("Supplier: " + currentUser.getFullName());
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
    private JPanel statsStrip;

    private void initStats() {
        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createEmptyBorder(14, 24, 6, 24));

        cardPending = new StatCard("Pending Supplies", "0", "Awaiting Shipment", AppColors.BEIGE_ACCENT, "📦");
        cardDelivered = new StatCard("Completed Deliveries", "0", "Fulfilled Shipments", AppColors.SUCCESS_SAGE, "✔");
        cardEarnings = new StatCard("Total Supply Value", "₹ 0.00", "Billed to Bookstore", AppColors.BEIGE_PRIMARY, "₹");

        stats.add(cardPending);
        stats.add(cardDelivered);
        stats.add(cardEarnings);

        northStack.setOpaque(false);
        statsStrip = stats;
    }

    private void initTabs() {
        com.bas.ui.components.ModernTabbedPane tabs = new com.bas.ui.components.ModernTabbedPane();
        tabs.setRoleCaption("Vendor Portal");
        tabs.setTopStrip(statsStrip);
        tabs.setFont(AppColors.FONT_SUBHEADER);
        tabs.setBackground(AppColors.BEIGE_SURFACE);
        tabs.setForeground(AppColors.TEXT_DARK);

        tabs.addTab(" 📦 Pending Supply Orders (0.5.1 & 0.5.2) ", createPendingOrdersPanel());
        tabs.addTab(" 📄 Supply History (0.5.3) ", createHistoryPanel());
        tabs.addTab(" ➕ Propose a Restock ", createProposeSupplyPanel());

        JPanel tabWrapper = new JPanel(new BorderLayout());
        tabWrapper.setOpaque(false);
        tabWrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        tabWrapper.add(tabs, BorderLayout.CENTER);
        add(tabWrapper, BorderLayout.CENTER);

        com.bas.ui.components.FadeIn fadeFx = com.bas.ui.components.FadeIn.install(this, tabWrapper);
        tabs.addChangeListener(e -> fadeFx.pulse());
    }

    // === TAB 1: PENDING ORDERS (0.5.1, 0.5.2, 0.5.3, 0.5.4) ===
    private JPanel createPendingOrdersPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel info = new JLabel("Pending Purchase Orders from Bookstore (Confirm delivery to update inventory automatically)");
        info.setFont(AppColors.FONT_SUBHEADER);
        info.setForeground(AppColors.TEXT_DARK);
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Book Title", "Requested Qty", "Cost/Unit (₹)", "Total Value (₹)", "Status", "Order Date"};
        modelPending = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPending = new JTable(modelPending);
        TableStyler.styleTable(tblPending);

        JScrollPane sp = new JScrollPane(tblPending);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        footer.setOpaque(false);

        RoundedButton btnRefresh = new RoundedButton("Refresh", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnRefresh.addActionListener(e -> {
            refreshAll();
            ToastNotification.show(this, "Refreshed pending orders.", ToastNotification.Type.INFO);
        });

        RoundedButton btnConfirmDelivery = new RoundedButton("🚚 Confirm Delivery & Generate Invoice (0.5.3 & 0.5.4)", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnConfirmDelivery.setPreferredSize(new Dimension(385, 46));
        btnConfirmDelivery.addActionListener(e -> confirmDelivery());

        footer.add(btnRefresh);
        footer.add(btnConfirmDelivery);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private void confirmDelivery() {
        int row = tblPending.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order to confirm delivery.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int orderId = (int) modelPending.getValueAt(row, 0);
        String bookTitle = (String) modelPending.getValueAt(row, 1);
        int qty = (int) modelPending.getValueAt(row, 2);
        String defaultInv = "INV-" + new SimpleDateFormat("yyyyMMdd-HHmm").format(new Date());

        String invoiceNum = JOptionPane.showInputDialog(this,
                "Confirming delivery for:\n" + bookTitle + " (Quantity: " + qty + " units)\n\nEnter Vendor Invoice Bill Number:",
                defaultInv);

        if (invoiceNum == null || invoiceNum.trim().isEmpty()) {
            return;
        }

        try {
            boolean success = vendorOrderDAO.confirmDeliveryAndIncrementStock(orderId, invoiceNum.trim());
            if (success) {
                refreshAll();
                ToastNotification.show(this, "Delivery Confirmed! " + qty + " units added to Bookstore Inventory.", ToastNotification.Type.SUCCESS);
                JOptionPane.showMessageDialog(this,
                        "Delivery Confirmed successfully!\n"
                                + "• Invoice Generated: " + invoiceNum.trim() + "\n"
                                + "• Book: " + bookTitle + "\n"
                                + "• DFD 0.5.4: " + qty + " units have been added to the bookshop inventory!",
                        "Delivery Confirmed & Stock Updated",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to confirm delivery: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // === TAB 2: HISTORY & INVOICE GENERATION ===
    private JPanel createHistoryPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel info = new JLabel("Previous Supply Order & Payment History (Delivered Shipments)");
        info.setFont(AppColors.FONT_SUBHEADER);
        info.setForeground(AppColors.TEXT_DARK);
        panel.add(info, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Book Title", "Qty", "Cost/Unit (₹)", "Total (₹)", "Status", "Invoice No", "Delivered Date"};
        modelHistory = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHistory = new JTable(modelHistory);
        TableStyler.styleTable(tblHistory);

        JScrollPane sp = new JScrollPane(tblHistory);
        TableStyler.styleScrollPane(sp);
        panel.add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        footer.setOpaque(false);

        RoundedButton btnViewInvoice = new RoundedButton("📄 View Supplier Invoice Bill", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnViewInvoice.setPreferredSize(new Dimension(264, 43));
        btnViewInvoice.addActionListener(e -> showVendorInvoiceDialog());

        footer.add(btnViewInvoice);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private void showVendorInvoiceDialog() {
        int row = tblHistory.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a delivered supply order to view its invoice.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) modelHistory.getValueAt(row, 0);
        String book = (String) modelHistory.getValueAt(row, 1);
        int qty = (int) modelHistory.getValueAt(row, 2);
        String unitPrice = (String) modelHistory.getValueAt(row, 3);
        String total = (String) modelHistory.getValueAt(row, 4);
        String invoice = (String) modelHistory.getValueAt(row, 6);
        String delDate = (String) modelHistory.getValueAt(row, 7);

        JDialog dlg = new JDialog(this, "Supplier Invoice — " + invoice, true);
        dlg.setSize(500, 480);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        JTextArea txt = new JTextArea();
        txt.setFont(AppColors.FONT_MONO);
        txt.setEditable(false);
        txt.setBackground(AppColors.CARD_WHITE);
        txt.setForeground(AppColors.ESPRESSO_DARK);
        txt.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        StringBuilder sb = new StringBuilder();
        sb.append("===================================================\n");
        sb.append("             VENDOR SUPPLY INVOICE BILL            \n");
        sb.append("       " + currentUser.getFullName() + "       \n");
        sb.append("===================================================\n\n");
        sb.append(String.format("Invoice Number: %s\n", invoice));
        sb.append(String.format("Supply Order  : #%d\n", id));
        sb.append(String.format("Delivery Date : %s\n", delDate));
        sb.append(String.format("Delivered To  : Heritage Bookstore\n"));
        sb.append("---------------------------------------------------\n");
        sb.append(String.format("%-24s %5s %10s %10s\n", "Supplied Title", "Qty", "Cost/Unit", "Total Cost"));
        sb.append("---------------------------------------------------\n");
        String shortB = book.length() > 22 ? book.substring(0, 20) + ".." : book;
        sb.append(String.format("%-24s %5d %10s %10s\n", shortB, qty, unitPrice, total));
        sb.append("---------------------------------------------------\n");
        sb.append(String.format("%-35s ₹%10s\n", "TOTAL INVOICE AMOUNT:", total));
        sb.append("===================================================\n\n");
        sb.append("       Payment terms: Net 30 Days via Wire/Bank    \n");
        sb.append("             Thank you for your business!          \n");

        txt.setText(sb.toString());
        dlg.add(new JScrollPane(txt), BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnBar.setBackground(AppColors.BEIGE_CANVAS);
        btnBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BEIGE_BORDER));

        RoundedButton btnPrint = new RoundedButton("Print Invoice", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnPrint.addActionListener(ev -> {
            try {
                txt.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Print error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        RoundedButton btnClose = new RoundedButton("Close", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnClose.addActionListener(ev -> dlg.dispose());

        btnBar.add(btnPrint);
        btnBar.add(btnClose);
        dlg.add(btnBar, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // === TAB 3: PROPOSE RESTOCK ===
    private JPanel createProposeSupplyPanel() {
        RoundedPanel panel = new RoundedPanel(new BorderLayout(14, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel info = new JLabel("Propose New Book Supply or Restock to Bookstore");
        info.setFont(AppColors.FONT_SUBHEADER);
        info.setForeground(AppColors.TEXT_DARK);
        panel.add(info, BorderLayout.NORTH);

        RoundedPanel form = new RoundedPanel(new GridBagLayout());
        form.setBackgroundColor(AppColors.BEIGE_SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.gridx = 0;
        gbc.gridy = 0;

        List<Book> books = bookDAO.getAllBooks();
        JComboBox<Book> cmbBooks = new JComboBox<>(books.toArray(new Book[0]));
        JTextField txtQty = new JTextField("25", 18);
        JTextField txtCost = new JTextField("420.00", 18);

        addFormField(form, gbc, "Select Book Title:", cmbBooks);
        addFormField(form, gbc, "Quantity to Supply:", txtQty);
        addFormField(form, gbc, "Wholesale Price/Unit (₹):", txtCost);

        gbc.gridx = 1;
        RoundedButton btnSend = new RoundedButton("Submit Supply Proposal", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnSend.setPreferredSize(new Dimension(242, 43));
        btnSend.addActionListener(e -> {
            try {
                Book b = (Book) cmbBooks.getSelectedItem();
                int q = Integer.parseInt(txtQty.getText().trim());
                double c = Double.parseDouble(txtCost.getText().trim());
                if (b == null || q <= 0 || c <= 0) {
                    JOptionPane.showMessageDialog(this, "Please enter valid quantities and price.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                VendorOrder vo = new VendorOrder(0, currentUser.getId(), currentUser.getFullName(), b.getId(), b.getTitle(), q, c, q * c, "PENDING", "", null, null);
                vendorOrderDAO.createVendorOrder(vo);
                refreshAll();
                ToastNotification.show(this, "Supply proposal sent to Bookstore!", ToastNotification.Type.SUCCESS);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        form.add(btnSend, gbc);

        panel.add(form, BorderLayout.CENTER);
        return panel;
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppColors.FONT_BODY_BOLD);
        lbl.setForeground(AppColors.TEXT_DARK);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        if (comp instanceof JTextField || comp instanceof JComboBox) {
            comp.setFont(AppColors.FONT_BODY);
            comp.setPreferredSize(new Dimension(264, 38));
        }
        panel.add(comp, gbc);
        gbc.gridy++;
    }

    public void refreshAll() {
        modelPending.setRowCount(0);
        modelHistory.setRowCount(0);

        List<VendorOrder> orders = vendorOrderDAO.getOrdersByVendor(currentUser.getId());
        int pendingCount = 0;
        int deliveredCount = 0;
        double totalEarnings = 0.0;

        for (VendorOrder vo : orders) {
            if ("PENDING".equalsIgnoreCase(vo.getStatus())) {
                pendingCount++;
                modelPending.addRow(new Object[]{
                        vo.getId(),
                        vo.getBookTitle(),
                        vo.getQuantity(),
                        String.format("%.2f", vo.getUnitPrice()),
                        String.format("%.2f", vo.getTotalCost()),
                        vo.getStatus(),
                        vo.getCreatedAt()
                });
            } else if ("DELIVERED".equalsIgnoreCase(vo.getStatus())) {
                deliveredCount++;
                totalEarnings += vo.getTotalCost();
                modelHistory.addRow(new Object[]{
                        vo.getId(),
                        vo.getBookTitle(),
                        vo.getQuantity(),
                        String.format("%.2f", vo.getUnitPrice()),
                        String.format("%.2f", vo.getTotalCost()),
                        vo.getStatus(),
                        vo.getInvoiceNumber(),
                        vo.getDeliveredAt()
                });
            }
        }

        cardPending.setValue(String.valueOf(pendingCount));
        cardDelivered.setValue(String.valueOf(deliveredCount));
        cardEarnings.setValue(String.format("₹ %,.2f", totalEarnings));
    }
}
