package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/**
 * Modern styling engine for JTables:
 * clean header, hairline rows, hover + selection tint, right-aligned numbers, status pills,
 * auto-fitted columns, friendly empty state and a right-click "Export to CSV".
 */
public class TableStyler {

    private static final Pattern NUMERIC = Pattern.compile("^[\\u20B9\\s]*-?[\\d,]+(\\.\\d+)?\\s*(Units|units)?$");
    private static final Pattern NUMERIC_HEADER = Pattern.compile("(?i).*(price|qty|quantity|amount|total|subtotal|cost|rating|value).*");
    private static final Color HOVER = new Color(252, 248, 240);
    private static final Color SELECTED = new Color(250, 236, 212);
    private static final Color HAIRLINE = new Color(238, 231, 220);

    public static void styleTable(JTable table) {
        table.setRowHeight(50);
        table.setFont(AppColors.FONT_BODY);
        table.setForeground(AppColors.TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(AppColors.TEXT_DARK);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        final int[] hoverRow = {-1};
        table.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                if (r != hoverRow[0]) {
                    hoverRow[0] = r;
                    table.repaint();
                }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoverRow[0] = -1;
                table.repaint();
            }
        });

        // Header
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(100, 44));
        header.setBackground(AppColors.BEIGE_SURFACE_LIGHT);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int row, int col) {
                String text = value == null ? "" : value.toString();
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, text.toUpperCase(), false, false, row, col);
                l.setFont(AppColors.sans(600, 11.5f));
                l.setForeground(AppColors.TEXT_MUTED);
                l.setBackground(AppColors.BEIGE_SURFACE_LIGHT);
                l.setOpaque(true);
                boolean num = isNumericHeader(text);
                l.setHorizontalAlignment(num ? SwingConstants.RIGHT : SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, AppColors.BEIGE_BORDER),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });

        // Body cells
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                String text = value != null ? value.toString() : "";
                Color bg = isSelected ? SELECTED : (row == hoverRow[0] ? HOVER : Color.WHITE);
                Border base = BorderFactory.createMatteBorder(0, 0, 1, 0, HAIRLINE);
                Border pad = BorderFactory.createEmptyBorder(0, 12, 0, 12);
                Border accent = (isSelected && col == 0) ? BorderFactory.createMatteBorder(0, 3, 0, 0, AppColors.BEIGE_ACCENT) : BorderFactory.createEmptyBorder(0, 0, 0, 0);

                if (isStatusValue(text)) {
                    StatusPillBadge pill = new StatusPillBadge(text, bg);
                    pill.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createCompoundBorder(accent, base), pad));
                    return pill;
                }
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, false, false, row, col);
                l.setOpaque(true);
                l.setBackground(bg);
                l.setForeground(AppColors.TEXT_DARK);
                l.setFont(isSelected ? AppColors.sans(600, 14.5f) : AppColors.FONT_BODY);
                String hn = String.valueOf(t.getColumnModel().getColumn(col).getHeaderValue());
                l.setHorizontalAlignment(isNumericHeader(hn) && NUMERIC.matcher(text.trim()).matches() ? SwingConstants.RIGHT : SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createCompoundBorder(accent, base), pad));
                return l;
            }
        });

        // auto-fit columns whenever data changes or the table is resized
        table.getModel().addTableModelListener(ev -> {
            if (ev.getType() != TableModelEvent.UPDATE || ev.getFirstRow() == TableModelEvent.HEADER_ROW) {
                SwingUtilities.invokeLater(() -> autoFit(table));
            }
        });
        table.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                autoFit(table);
            }
        });
        SwingUtilities.invokeLater(() -> autoFit(table));

        installContextMenu(table);
    }

    private static boolean isNumericHeader(String h) {
        String t = h == null ? "" : h.toLowerCase();
        return (NUMERIC_HEADER.matcher(t).matches() || t.equals("stock") || t.equals("qty")) && !t.contains("availab") && !t.contains("status");
    }

    /** Sizes every column to its content (proportionally stretched to fill the table). */
    public static void autoFit(JTable table) {
        if (table.getColumnCount() == 0) return;
        FontMetrics hfm = table.getFontMetrics(AppColors.sans(600, 11.5f));
        for (int c = 0; c < table.getColumnCount(); c++) {
            TableColumn col = table.getColumnModel().getColumn(c);
            String name = String.valueOf(col.getHeaderValue());
            int w = hfm.stringWidth(name.toUpperCase()) + 30;
            int rows = Math.min(table.getRowCount(), 40);
            for (int r = 0; r < rows; r++) {
                Component comp = table.prepareRenderer(table.getCellRenderer(r, c), r, c);
                w = Math.max(w, comp.getPreferredSize().width + 8);
            }
            if (name.trim().equalsIgnoreCase("ID")) {
                col.setMinWidth(46);
                col.setMaxWidth(56);
                col.setPreferredWidth(52);
                continue;
            }
            col.setMinWidth(70);
            col.setMaxWidth(Integer.MAX_VALUE);
            col.setPreferredWidth(Math.max(70, Math.min(w, 300)));
        }
        table.revalidate();
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(AppColors.BEIGE_BORDER, 1));
        scrollPane.setBackground(Color.WHITE);
        Component view = scrollPane.getViewport().getView();
        if (view instanceof JTable) {
            final JTable table = (JTable) view;
            JViewport vp = new JViewport() {
                @Override
                protected void paintChildren(Graphics g) {
                    super.paintChildren(g);
                    if (table.getRowCount() == 0) paintEmpty((Graphics2D) g.create(), getWidth(), getHeight(), table);
                }
            };
            vp.setBackground(Color.WHITE);
            vp.setView(table);
            scrollPane.setViewport(vp);
            scrollPane.getVerticalScrollBar().setUnitIncrement(24);
        } else {
            scrollPane.getViewport().setBackground(Color.WHITE);
        }
    }

    private static void paintEmpty(Graphics2D g, int w, int h, JTable table) {
        ImageFactory.applyQuality(g);
        int top = table.getTableHeader() != null ? 0 : 0;
        int cx = w / 2, cy = Math.max(110, h / 2 - 20);
        g.setColor(ImageFactory.withAlpha(AppColors.BEIGE_ACCENT, 36));
        g.fill(new Ellipse2D.Float(cx - 44, cy - 62 + top, 88, 88));
        Icons.paint((Graphics2D) g.create(), "book", cx - 20, cy - 38 + top, 40, AppColors.BEIGE_ACCENT_HOVER);
        g.setFont(AppColors.serif(java.awt.Font.BOLD, 24f));
        g.setColor(AppColors.TEXT_DARK);
        Object et = table.getClientProperty("emptyTitle");
        String t = et != null ? et.toString() : "Nothing here yet";
        FontMetrics fm = g.getFontMetrics();
        g.drawString(t, cx - fm.stringWidth(t) / 2, cy + 52);
        g.setFont(AppColors.FONT_BODY);
        g.setColor(AppColors.TEXT_MUTED);
        Object es = table.getClientProperty("emptySub");
        String s = es != null ? es.toString() : "Records will appear here as soon as they are available.";
        fm = g.getFontMetrics();
        g.drawString(s, cx - fm.stringWidth(s) / 2, cy + 76);
        g.dispose();
    }

    private static void installContextMenu(JTable table) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem export = new JMenuItem("Export table to CSV…", Icons.icon("download", 16, AppColors.BEIGE_PRIMARY));
        export.addActionListener(e -> exportCsv(table));
        JMenuItem copy = new JMenuItem("Copy selected row", Icons.icon("receipt", 16, AppColors.BEIGE_PRIMARY));
        copy.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r < 0) return;
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < table.getColumnCount(); c++) {
                if (c > 0) sb.append('\t');
                sb.append(table.getValueAt(r, c));
            }
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(sb.toString()), null);
        });
        menu.add(export);
        menu.add(copy);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                maybe(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                maybe(e);
            }

            private void maybe(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int r = table.rowAtPoint(e.getPoint());
                    if (r >= 0) table.setRowSelectionInterval(r, r);
                    menu.show(table, e.getX(), e.getY());
                }
            }
        });
    }

    /** Exports the visible table to a CSV file chosen by the user. */
    public static void exportCsv(JTable table) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("bookshop-export.csv"));
        if (fc.showSaveDialog(table) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(f, StandardCharsets.UTF_8)) {
            pw.print('\uFEFF');
            TableModel m = table.getModel();
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < m.getColumnCount(); c++) {
                if (c > 0) sb.append(',');
                sb.append(csv(m.getColumnName(c)));
            }
            pw.println(sb);
            for (int r = 0; r < table.getRowCount(); r++) {
                sb.setLength(0);
                for (int c = 0; c < table.getColumnCount(); c++) {
                    if (c > 0) sb.append(',');
                    sb.append(csv(String.valueOf(table.getValueAt(r, c))));
                }
                pw.println(sb);
            }
            JOptionPane.showMessageDialog(table, "Exported " + table.getRowCount() + " rows to\n" + f.getAbsolutePath(), "Export complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(table, "Could not export: " + ex.getMessage(), "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String csv(String s) {
        String v = s == null ? "" : s;
        if (v.contains(",") || v.contains("\"") || v.contains("\n")) v = "\"" + v.replace("\"", "\"\"") + "\"";
        return v;
    }

    private static boolean isStatusValue(String s) {
        if (s == null) return false;
        String val = s.trim().toUpperCase();
        return val.equals("IN STOCK") || val.startsWith("IN STOCK (") || val.startsWith("AVAILABLE")
                || val.equals("LOW STOCK") || val.startsWith("LOW STOCK (") || val.equals("OUT OF STOCK")
                || val.equals("COMPLETED") || val.equals("DELIVERED")
                || val.equals("PENDING") || val.equals("ORDERED_FROM_VENDOR")
                || val.equals("FULFILLED") || val.equals("REJECTED");
    }

    /** Pill badge renderer for status chips. */
    private static class StatusPillBadge extends JLabel {
        private final String text;
        private final Color rowBg;

        StatusPillBadge(String text, Color rowBg) {
            super("", SwingConstants.LEFT);
            this.text = text;
            this.rowBg = rowBg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            ImageFactory.applyQuality(g2);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());

            String upper = text.toUpperCase();
            Color fg, bg;
            if (upper.contains("IN STOCK") || upper.contains("AVAILABLE") || upper.contains("COMPLETED") || upper.contains("DELIVERED") || upper.contains("FULFILLED")) {
                fg = AppColors.SUCCESS_SAGE;
                bg = AppColors.SUCCESS_BG;
            } else if (upper.contains("LOW STOCK") || upper.contains("PENDING") || upper.contains("ORDERED")) {
                fg = AppColors.WARNING_AMBER;
                bg = AppColors.WARNING_BG;
            } else {
                fg = AppColors.DANGER_TERRACOTTA;
                bg = AppColors.DANGER_BG;
            }
            g2.setFont(AppColors.sans(600, 12f));
            FontMetrics fm = g2.getFontMetrics();
            String label = text.replace('_', ' ');
            int pw = fm.stringWidth(label) + 34;
            int ph = 26;
            java.awt.Insets in = getInsets();
            int x = in.left;
            int y = (getHeight() - ph) / 2;
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(x, y, pw, ph, ph, ph));
            g2.setColor(fg);
            g2.fill(new Ellipse2D.Float(x + 11, y + ph / 2f - 3, 6, 6));
            g2.drawString(label, x + 23, y + (ph + fm.getAscent() - fm.getDescent()) / 2f);
            g2.dispose();
            // draw the bottom hairline from the border
            getBorder().paintBorder(this, g, 0, 0, getWidth(), getHeight());
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(AppColors.sans(600, 12f));
            java.awt.Insets in = getInsets();
            return new Dimension(fm.stringWidth(text.replace('_', ' ')) + 34 + in.left + in.right, 50);
        }
    }
}
