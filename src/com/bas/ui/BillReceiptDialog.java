package com.bas.ui;

import com.bas.config.AppColors;
import com.bas.model.Order;
import com.bas.model.OrderItem;
import com.bas.ui.components.Icons;
import com.bas.ui.components.ImageFactory;
import com.bas.ui.components.RoundedButton;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Printable invoice dialog (DFD 0.3.4 Generate Customer Bill): a painted paper receipt with
 * logo, itemised table, totals, PAID stamp and barcode, plus copy / print actions.
 */
public class BillReceiptDialog extends JDialog {

    private final String receiptContent;
    private final ReceiptPaper paper;

    public BillReceiptDialog(JFrame parent, Order order) {
        super(parent, "Invoice — " + order.getOrderNumber(), true);
        setSize(620, 800);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        this.receiptContent = generateReceiptText(order);
        this.paper = new ReceiptPaper(order);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppColors.ESPRESSO_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(16, 26, 16, 26));
        JLabel title = new JLabel("Invoice & Receipt");
        title.setFont(AppColors.serif(Font.BOLD, 30f));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel(order.getOrderNumber());
        sub.setFont(AppColors.sans(500, 12.5f));
        sub.setForeground(AppColors.BEIGE_GOLD);
        header.add(title, BorderLayout.CENTER);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel holder = new JPanel(new java.awt.GridBagLayout());
        holder.setBackground(new Color(236, 227, 213));
        holder.add(paper);
        JScrollPane sp = new JScrollPane(holder);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(24);
        add(sp, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        footer.setBackground(AppColors.BEIGE_CANVAS);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BEIGE_BORDER));

        RoundedButton btnCopy = new RoundedButton("Copy Text", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnCopy.addActionListener(e -> {
            StringSelection selection = new StringSelection(receiptContent);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
            JOptionPane.showMessageDialog(this, "Receipt copied to clipboard!", "Copied", JOptionPane.INFORMATION_MESSAGE);
        });
        RoundedButton btnPrint = new RoundedButton("Print Receipt", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnPrint.addActionListener(e -> printReceipt());
        RoundedButton btnClose = new RoundedButton("Close", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnClose.addActionListener(e -> dispose());
        footer.add(btnCopy);
        footer.add(btnPrint);
        footer.add(btnClose);
        add(footer, BorderLayout.SOUTH);
    }

    private void printReceipt() {
        try {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("Invoice");
            job.setPrintable((Graphics g, PageFormat pf, int page) -> {
                if (page > 0) return Printable.NO_SUCH_PAGE;
                Graphics2D g2 = (Graphics2D) g;
                g2.translate(pf.getImageableX(), pf.getImageableY());
                double sc = Math.min(pf.getImageableWidth() / paper.getWidth(), pf.getImageableHeight() / paper.getHeight());
                g2.scale(Math.min(1.0, sc), Math.min(1.0, sc));
                paper.printAll(g2);
                return Printable.PAGE_EXISTS;
            });
            if (job.printDialog()) {
                job.print();
                JOptionPane.showMessageDialog(this, "Printing completed successfully.", "Print", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Printing error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------------------------------

    /** The painted receipt sheet. */
    private static class ReceiptPaper extends JComponent {
        private static final int W = 470;
        private final Order order;
        private final int height;

        ReceiptPaper(Order order) {
            this.order = order;
            int items = order.getItems() == null ? 0 : order.getItems().size();
            this.height = 520 + items * 36 + 150;
            setPreferredSize(new Dimension(W + 40, height + 50));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            g.translate(20, 22);

            // paper with zig-zag top/bottom + shadow
            Path2D sheet = new Path2D.Double();
            int tooth = 10;
            sheet.moveTo(0, 6);
            for (int x = 0; x < W; x += tooth) {
                sheet.lineTo(x + tooth / 2.0, 0);
                sheet.lineTo(x + tooth, 6);
            }
            sheet.lineTo(W, height - 6);
            for (int x = W; x > 0; x -= tooth) {
                sheet.lineTo(x - tooth / 2.0, height);
                sheet.lineTo(x - tooth, height - 6);
            }
            sheet.closePath();
            g.setColor(new Color(60, 40, 20, 40));
            g.translate(0, 5);
            g.fill(sheet);
            g.translate(0, -5);
            g.setPaint(new GradientPaint(0, 0, new Color(255, 254, 250), 0, height, new Color(252, 248, 238)));
            g.fill(sheet);

            int pad = 34, x0 = pad, x1 = W - pad;
            int y = 40;

            // logo + name
            g.setColor(AppColors.ESPRESSO_DARK);
            g.fill(new Ellipse2D.Float(W / 2f - 26, y, 52, 52));
            Icons.paint((Graphics2D) g.create(), "book", W / 2f - 15, y + 11, 30, AppColors.BEIGE_GOLD);
            y += 86;
            centered(g, "HERITAGE BOOKSTORE", AppColors.serif(Font.BOLD, 30f), AppColors.ESPRESSO_DARK, y);
            y += 24;
            centered(g, "Bookshop Automation System  ·  Kolkata, West Bengal", AppColors.sans(400, 12f), AppColors.TEXT_MUTED, y);
            y += 20;
            dashed(g, x0, x1, y);
            y += 28;

            // meta
            String when = order.getCreatedAt() != null ? String.valueOf(order.getCreatedAt()) : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            y = meta(g, "Invoice No", order.getOrderNumber(), x0, x1, y);
            y = meta(g, "Date & Time", when, x0, x1, y);
            y = meta(g, "Customer", order.getCustomerName(), x0, x1, y);
            y = meta(g, "Payment", String.valueOf(order.getPaymentMode()), x0, x1, y);
            y += 6;
            dashed(g, x0, x1, y);
            y += 24;

            // items header
            g.setFont(AppColors.sans(600, 11f));
            g.setColor(AppColors.TEXT_MUTED);
            g.drawString("ITEM", x0, y);
            right(g, "QTY", x1 - 170, y);
            right(g, "PRICE", x1 - 90, y);
            right(g, "TOTAL", x1, y);
            y += 12;
            g.setColor(AppColors.BEIGE_BORDER);
            g.drawLine(x0, y, x1, y);
            y += 26;

            double subtotal = 0;
            List<OrderItem> items = order.getItems();
            if (items != null) {
                for (OrderItem it : items) {
                    g.setFont(AppColors.sans(500, 13.5f));
                    g.setColor(AppColors.TEXT_DARK);
                    FontMetrics fm = g.getFontMetrics();
                    String t = it.getBookTitle();
                    int max = x1 - 215 - x0;
                    while (t.length() > 3 && fm.stringWidth(t) > max) t = t.substring(0, t.length() - 1);
                    if (!t.equals(it.getBookTitle())) t += "...";
                    g.drawString(t, x0, y);
                    g.setFont(AppColors.sans(400, 13.5f));
                    right(g, String.valueOf(it.getQuantity()), x1 - 170, y);
                    right(g, String.format(Locale.US, "%,.2f", it.getUnitPrice()), x1 - 90, y);
                    g.setFont(AppColors.sans(600, 13.5f));
                    right(g, String.format(Locale.US, "%,.2f", it.getSubtotal()), x1, y);
                    subtotal += it.getSubtotal();
                    y += 36;
                }
            }
            g.setColor(AppColors.BEIGE_BORDER);
            g.drawLine(x0, y - 18, x1, y - 18);
            y += 6;

            g.setFont(AppColors.sans(400, 13.5f));
            g.setColor(AppColors.TEXT_MUTED);
            g.drawString("Subtotal", x0, y);
            right(g, String.format(Locale.US, "\u20B9 %,.2f", subtotal), x1, y);
            y += 26;
            g.drawString("GST / Tax (0%)", x0, y);
            right(g, "\u20B9 0.00", x1, y);
            y += 26;

            // grand total
            g.setColor(AppColors.ESPRESSO_DARK);
            g.fill(new RoundRectangle2D.Float(x0 - 8, y, x1 - x0 + 16, 58, 16, 16));
            g.setFont(AppColors.sans(600, 12f));
            g.setColor(AppColors.BEIGE_GOLD);
            g.drawString("TOTAL AMOUNT PAYABLE", x0 + 10, y + 34);
            g.setFont(AppColors.sans(700, 26f));
            g.setColor(Color.WHITE);
            right(g, String.format(Locale.US, "\u20B9 %,.2f", order.getTotalAmount()), x1 - 10, y + 38);
            y += 96;

            // PAID stamp (top-right, beside the logo)
            if ("COMPLETED".equalsIgnoreCase(order.getPaymentStatus())) {
                Graphics2D gs = (Graphics2D) g.create();
                gs.rotate(Math.toRadians(-14), W - 90, 78);
                gs.setColor(new Color(45, 122, 88, 190));
                gs.setStroke(new BasicStroke(3.2f));
                gs.draw(new RoundRectangle2D.Float(W - 150, 56, 120, 46, 10, 10));
                gs.setFont(AppColors.sans(700, 26f));
                FontMetrics fm = gs.getFontMetrics();
                gs.drawString("PAID", W - 90 - fm.stringWidth("PAID") / 2, 90);
                gs.dispose();
            }

            // barcode
            drawBarcode(g, order.getOrderNumber() == null ? "BAS" : order.getOrderNumber(), x0 + 40, y - 8, x1 - x0 - 80, 46);
            g.setFont(AppColors.sans(400, 10.5f));
            g.setColor(AppColors.TEXT_MUTED);
            centered(g, order.getOrderNumber() == null ? "" : order.getOrderNumber(), AppColors.sans(400, 10.5f), AppColors.TEXT_MUTED, y + 56);
            y += 86;
            centered(g, "Thank you for choosing our bookstore", AppColors.serif(Font.ITALIC, 20f), AppColors.ESPRESSO_DARK, y);
            y += 22;
            centered(g, "Books once sold are non-refundable  ·  Visit again soon", AppColors.sans(400, 11.5f), AppColors.TEXT_MUTED, y);
            g.dispose();
        }

        private int meta(Graphics2D g, String k, String v, int x0, int x1, int y) {
            g.setFont(AppColors.sans(400, 13f));
            g.setColor(AppColors.TEXT_MUTED);
            g.drawString(k, x0, y);
            g.setFont(AppColors.sans(600, 13f));
            g.setColor(AppColors.TEXT_DARK);
            right(g, v == null ? "-" : v, x1, y);
            return y + 26;
        }

        private void centered(Graphics2D g, String t, Font f, Color c, int y) {
            g.setFont(f);
            g.setColor(c);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(t, (W - fm.stringWidth(t)) / 2, y);
        }

        private void right(Graphics2D g, String t, int xr, int y) {
            FontMetrics fm = g.getFontMetrics();
            g.drawString(t, xr - fm.stringWidth(t), y);
        }

        private void dashed(Graphics2D g, int x0, int x1, int y) {
            g.setColor(new Color(180, 160, 135));
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
            g.drawLine(x0, y, x1, y);
            g.setStroke(new BasicStroke(1f));
        }

        private void drawBarcode(Graphics2D g, String data, int x, int y, int w, int h) {
            long seed = 17;
            for (char c : data.toCharArray()) seed = seed * 31 + c;
            g.setColor(AppColors.ESPRESSO_DARK);
            int cx = x;
            while (cx < x + w) {
                seed = (seed * 6364136223846793005L + 1442695040888963407L);
                int bw = 1 + (int) ((seed >>> 33) % 3);
                int gap = 1 + (int) ((seed >>> 41) % 3);
                g.fillRect(cx, y, bw, h);
                cx += bw + gap;
            }
        }
    }

    private String generateReceiptText(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("              HERITAGE BOOKSTORE                    \n");
        sb.append("          Bookshop Automation System (BAS)          \n");
        sb.append("              Kolkata, West Bengal                  \n");
        sb.append("         Phone: +91 98301 00000 | GST Reg           \n");
        sb.append("====================================================\n\n");
        sb.append(String.format("Invoice No  : %s\n", order.getOrderNumber()));
        sb.append(String.format("Date & Time : %s\n", order.getCreatedAt() != null ? order.getCreatedAt() : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())));
        sb.append(String.format("Customer    : %s\n", order.getCustomerName()));
        sb.append(String.format("Payment Mode: %s\n", order.getPaymentMode()));
        sb.append(String.format("Status      : %s\n", order.getPaymentStatus()));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-26s %4s %9s %9s\n", "Item Title", "Qty", "Price", "Total"));
        sb.append("----------------------------------------------------\n");

        double subtotalSum = 0.0;
        for (OrderItem item : order.getItems()) {
            String shortTitle = item.getBookTitle();
            if (shortTitle.length() > 25) {
                shortTitle = shortTitle.substring(0, 22) + "...";
            }
            sb.append(String.format("%-26s %4d %9.2f %9.2f\n", shortTitle, item.getQuantity(), item.getUnitPrice(), item.getSubtotal()));
            subtotalSum += item.getSubtotal();
        }

        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-41s ₹%9.2f\n", "Subtotal:", subtotalSum));
        sb.append(String.format("%-41s ₹%9.2f\n", "GST / Tax (0%):", 0.0));
        sb.append("====================================================\n");
        sb.append(String.format("%-41s ₹%9.2f\n", "TOTAL AMOUNT PAYABLE:", order.getTotalAmount()));
        sb.append("====================================================\n\n");
        sb.append("        Thank you for choosing our Bookstore!       \n");
        sb.append("         Books once sold are non-refundable.        \n");
        sb.append("                 Visit again soon!                  \n");
        return sb.toString();
    }
}
