package com.bas.ui;

import com.bas.config.AppColors;
import com.bas.dao.BookDAO;
import com.bas.dao.OrderDAO;
import com.bas.dao.ReportDAO;
import com.bas.model.Book;
import com.bas.model.Order;
import com.bas.model.User;
import com.bas.ui.components.AreaChartPanel;
import com.bas.ui.components.DonutChartPanel;
import com.bas.ui.components.HBarChartPanel;
import com.bas.ui.components.ImageFactory;
import com.bas.ui.components.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Owner "Overview & Insights" page: greeting banner, KPI cards and live charts.
 */
public class OwnerOverviewPanel extends JPanel {

    private final User user;
    private final BookDAO bookDAO = new BookDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    private final Banner banner = new Banner();
    private final AreaChartPanel revenueChart = new AreaChartPanel("₹ ");
    private final DonutChartPanel stockDonut = new DonutChartPanel();
    private final HBarChartPanel topSellers = new HBarChartPanel();
    private final HBarChartPanel watchlist = new HBarChartPanel();
    private final RecentList recent = new RecentList();

    public OwnerOverviewPanel(User user, JPanel statsPanel) {
        super(new BorderLayout());
        this.user = user;
        setOpaque(false);

        statsPanel.setBorder(BorderFactory.createEmptyBorder());
        statsPanel.setOpaque(false);

        JPanel content = new ScrollableColumn(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 6));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 18, 0);
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 6;
        c.weightx = 1;
        content.add(banner, c);

        c.gridy = 1;
        content.add(statsPanel, c);

        c.gridwidth = 4;
        c.gridy = 2;
        c.weightx = 4;
        c.weighty = 0;
        c.insets = new Insets(0, 0, 18, 18);
        content.add(card("Revenue Trend", "Daily completed sales — last 14 days", revenueChart, 300), c);

        c.gridx = 4;
        c.gridwidth = 2;
        c.weightx = 2;
        c.insets = new Insets(0, 0, 18, 0);
        content.add(card("Stock by Category", "Units currently on the shelves", stockDonut, 300), c);

        c.gridy = 3;
        c.gridx = 0;
        c.gridwidth = 2;
        c.weightx = 2;
        c.insets = new Insets(0, 0, 8, 18);
        content.add(card("Best Sellers", "Top titles by copies sold", topSellers, 320), c);

        c.gridx = 2;
        content.add(card("Stock Watchlist", "Lowest inventory — restock soon", watchlist, 320), c);

        c.gridx = 4;
        c.insets = new Insets(0, 0, 8, 0);
        content.add(card("Recent Sales", "Latest completed transactions", recent, 320), c);

        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(22);
        add(sp, BorderLayout.CENTER);
    }

    /** Panel that always matches the scroll pane width (no horizontal scrolling). */
    private static class ScrollableColumn extends JPanel implements javax.swing.Scrollable {
        ScrollableColumn(java.awt.LayoutManager lm) {
            super(lm);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return 120;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private JPanel card(String title, String subtitle, JComponent body, int height) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        JPanel head = new JPanel(new java.awt.GridLayout(2, 1, 0, 0));
        head.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(AppColors.FONT_HEADER);
        t.setForeground(AppColors.TEXT_DARK);
        JLabel s = new JLabel(subtitle);
        s.setFont(AppColors.FONT_SMALL);
        s.setForeground(AppColors.TEXT_MUTED);
        head.add(t);
        head.add(s);
        p.add(head, BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        p.setPreferredSize(new Dimension(300, height));
        p.setMinimumSize(new Dimension(200, height));
        return p;
    }

    /** Reloads all data and replays the chart animations. */
    public void refresh() {
        // revenue
        LinkedHashMap<String, Double> daily = reportDAO.getDailyRevenue(14);
        revenueChart.setData(new ArrayList<>(daily.keySet()), new ArrayList<>(daily.values()));

        // categories
        List<Book> books = bookDAO.getAllBooks();
        Map<String, Double> byCat = new TreeMap<>();
        for (Book b : books) byCat.merge(b.getCategory(), (double) b.getStockQuantity(), Double::sum);
        List<Map.Entry<String, Double>> cats = new ArrayList<>(byCat.entrySet());
        cats.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        List<String> cl = new ArrayList<>();
        List<Double> cv = new ArrayList<>();
        for (Map.Entry<String, Double> e : cats) {
            cl.add(e.getKey());
            cv.add(e.getValue());
        }
        stockDonut.setData(cl, cv);

        // top sellers
        List<ReportDAO.TopBookStat> top = reportDAO.getTopSellingBooks(5);
        List<String> tl = new ArrayList<>();
        List<Double> tv = new ArrayList<>();
        List<Color> tc = new ArrayList<>();
        Color[] cols = {AppColors.BEIGE_PRIMARY, AppColors.BEIGE_ACCENT, new Color(45, 122, 88), new Color(34, 56, 92), new Color(160, 70, 70)};
        for (int i = 0; i < top.size(); i++) {
            tl.add(top.get(i).getTitle());
            tv.add((double) top.get(i).getTotalQuantitySold());
            tc.add(cols[i % cols.length]);
        }
        topSellers.setValueSuffix(" sold");
        topSellers.setData(tl, tv, tc);

        // watchlist
        List<Book> sorted = new ArrayList<>(books);
        sorted.sort(Comparator.comparingInt(Book::getStockQuantity));
        List<String> wl = new ArrayList<>();
        List<Double> wv = new ArrayList<>();
        List<Color> wc = new ArrayList<>();
        for (int i = 0; i < Math.min(5, sorted.size()); i++) {
            Book b = sorted.get(i);
            wl.add(b.getTitle());
            wv.add((double) b.getStockQuantity());
            wc.add(b.getStockQuantity() <= 10 ? AppColors.DANGER_TERRACOTTA : (b.getStockQuantity() <= 20 ? AppColors.WARNING_AMBER : AppColors.SUCCESS_SAGE));
        }
        watchlist.setFixedMax(100);
        watchlist.setValueSuffix(" left");
        watchlist.setData(wl, wv, wc);

        // recent
        List<Order> orders = new ArrayList<>(orderDAO.getAllOrders());
        orders.removeIf(o -> !"COMPLETED".equalsIgnoreCase(o.getPaymentStatus()));
        orders.sort((a, b) -> String.valueOf(b.getCreatedAt()).compareTo(String.valueOf(a.getCreatedAt())));
        recent.setOrders(orders.size() > 6 ? new ArrayList<>(orders.subList(0, 6)) : orders);

        double lastDay = daily.isEmpty() ? 0 : new ArrayList<>(daily.values()).get(daily.size() - 1);
        banner.setSummary(String.format(Locale.US, "%d orders on record  ·  ₹ %,.0f taken on the latest trading day  ·  %d titles in stock",
                orderDAO.getTotalSalesCount(), lastDay, books.size()), books);
    }

    /** Stops animations and jumps to final frames (for static renders). */
    public void finishAnimations() {
        revenueChart.finish();
        stockDonut.finish();
        topSellers.finish();
        watchlist.finish();
    }

    // ------------------------------------------------------------------------------------------

    private class Banner extends JComponent {
        private String summary = " ";
        private List<Book> books = new ArrayList<>();

        Banner() {
            setPreferredSize(new Dimension(300, 140));
            setMinimumSize(new Dimension(200, 140));
        }

        void setSummary(String s, List<Book> b) {
            summary = s;
            books = b;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            int w = getWidth(), h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 24, 24);
            g.setClip(shape);
            g.setPaint(new GradientPaint(0, 0, new Color(62, 42, 28), w, h, new Color(36, 24, 17)));
            g.fill(shape);
            g.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.78f, h * 0.15f), w * 0.45f, new float[]{0f, 1f},
                    new Color[]{new Color(214, 160, 96, 110), new Color(214, 160, 96, 0)}));
            g.fillRect(0, 0, w, h);

            int hour = LocalTime.now().getHour();
            String greet = hour < 12 ? "Good morning" : (hour < 17 ? "Good afternoon" : "Good evening");
            String name = user.getFullName() == null ? "" : user.getFullName().replaceAll("\\(.*?\\)", "").trim().split("\\s+")[0];
            g.setFont(AppColors.sans(600, 12f));
            g.setColor(AppColors.BEIGE_GOLD);
            g.drawString("H E R I T A G E   B O O K S T O R E", 34, 36);
            g.setFont(AppColors.serif(Font.BOLD, 40f));
            g.setColor(Color.WHITE);
            g.drawString(greet + ", " + name, 34, 80);
            g.setFont(AppColors.sans(400, 13.5f));
            g.setColor(new Color(224, 206, 180));
            FontMetrics fm = g.getFontMetrics();
            String s = summary;
            int maxW = (int) (w * 0.62);
            while (s.length() > 4 && fm.stringWidth(s) > maxW) s = s.substring(0, s.length() - 4) + "…";
            g.drawString(s, 34, 108);

            // decorative covers
            int n = Math.min(4, books.size());
            for (int i = 0; i < n; i++) {
                Book b = books.get((i * 3) % books.size());
                Graphics2D gg = (Graphics2D) g.create();
                int cw = 84, ch = 120;
                int x = w - 40 - (n - i) * 92;
                int y = h / 2 - ch / 2 + (i % 2 == 0 ? 6 : -6);
                gg.rotate(Math.toRadians(-8 + i * 5), x + cw / 2.0, y + ch / 2.0);
                ImageFactory.paintBookCover(gg, b.getTitle(), b.getAuthor(), b.getCategory(), x, y, cw, ch);
                gg.dispose();
            }
            g.dispose();
        }
    }

    // ------------------------------------------------------------------------------------------

    private static class RecentList extends JComponent {
        private List<Order> orders = new ArrayList<>();

        void setOrders(List<Order> o) {
            orders = o;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            int w = getWidth();
            int rowH = 52;
            if (orders.isEmpty()) {
                g.setFont(AppColors.FONT_BODY);
                g.setColor(AppColors.TEXT_MUTED);
                g.drawString("No sales yet", 4, 30);
            }
            for (int i = 0; i < orders.size(); i++) {
                Order o = orders.get(i);
                int y = i * rowH + 4;
                String nm = o.getCustomerName() == null ? "Customer" : o.getCustomerName().replaceAll("\\(.*?\\)", "").trim();
                String ini = nm.isEmpty() ? "C" : nm.substring(0, 1).toUpperCase();
                g.setColor(ImageFactory.paletteFor(nm)[0]);
                g.fill(new Ellipse2D.Float(0, y + 5, 36, 36));
                g.setFont(AppColors.sans(700, 14f));
                g.setColor(Color.WHITE);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(ini, 18 - fm.stringWidth(ini) / 2f, y + 29);

                g.setFont(AppColors.sans(600, 13.5f));
                g.setColor(AppColors.TEXT_DARK);
                fm = g.getFontMetrics();
                String amount = String.format(Locale.US, "₹ %,.0f", o.getTotalAmount());
                int amW = fm.stringWidth(amount);
                String shown = nm;
                int maxName = w - 52 - amW - 14;
                while (shown.length() > 1 && fm.stringWidth(shown) > maxName) shown = shown.substring(0, shown.length() - 1);
                if (!shown.equals(nm)) shown += "…";
                g.drawString(shown, 48, y + 20);
                g.drawString(amount, w - amW - 2, y + 20);

                g.setFont(AppColors.sans(400, 11.5f));
                g.setColor(AppColors.TEXT_MUTED);
                String when = String.valueOf(o.getCreatedAt());
                if (when.length() >= 16) when = when.substring(5, 16).replace('-', '/');
                g.drawString(o.getOrderNumber() == null ? "" : trim(o.getOrderNumber(), 18), 48, y + 37);

                String mode = o.getPaymentMode() == null ? "" : o.getPaymentMode();
                g.setFont(AppColors.sans(700, 10.5f));
                fm = g.getFontMetrics();
                int cw = fm.stringWidth(mode) + 14;
                Color mc = mode.equals("UPI") ? new Color(45, 122, 88) : (mode.equals("CARD") ? new Color(34, 56, 92) : AppColors.WARNING_AMBER);
                g.setColor(ImageFactory.withAlpha(mc, 30));
                g.fill(new RoundRectangle2D.Float(w - cw - 2, y + 26, cw, 18, 18, 18));
                g.setColor(mc);
                g.drawString(mode, w - cw - 2 + 7, y + 39);
                if (i < orders.size() - 1) {
                    g.setColor(new Color(0, 0, 0, 14));
                    g.drawLine(48, y + rowH - 3, w, y + rowH - 3);
                }
            }
            g.dispose();
        }

        private static String trim(String s, int n) {
            return s.length() <= n ? s : s.substring(0, n - 1) + "…";
        }
    }
}
