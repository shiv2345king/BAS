package com.bas.ui.components;

import com.bas.config.AppColors;
import com.bas.dao.BookDAO;
import com.bas.model.Book;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Visual book browser: category chips, live search and a responsive grid of cover cards.
 */
public class DiscoverPanel extends JPanel {

    private static final int CARD_W = 206, CARD_H = 366, GAP = 18;

    private final BookDAO bookDAO = new BookDAO();
    private final Consumer<Book> onAdd;
    private final JTextField search = new JTextField() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(AppColors.sans(400, 14f));
                g2.setColor(new Color(166, 152, 138));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("Search title, author, ISBN…", getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }
    };
    private final ChipBar chips = new ChipBar();
    private final GridHolder holder = new GridHolder();
    private final JLabel count = new JLabel(" ");
    private List<Book> all = new ArrayList<>();
    private String category = "All";

    public DiscoverPanel(Consumer<Book> onAdd) {
        super(new BorderLayout(0, 14));
        this.onAdd = onAdd;
        setOpaque(false);

        search.setFont(AppColors.FONT_BODY);
        search.setPreferredSize(new Dimension(300, 42));
        search.setToolTipText("Search by title, author, publisher or ISBN");
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { rebuild(); }
            public void removeUpdate(DocumentEvent e) { rebuild(); }
            public void changedUpdate(DocumentEvent e) { rebuild(); }
        });

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        JPanel row1 = new JPanel(new BorderLayout(16, 0));
        row1.setOpaque(false);
        search.setPreferredSize(new Dimension(360, 44));
        row1.add(search, BorderLayout.WEST);
        count.setFont(AppColors.FONT_SMALL_BOLD);
        count.setForeground(AppColors.TEXT_MUTED);
        row1.add(count, BorderLayout.EAST);
        top.add(row1, BorderLayout.NORTH);
        top.add(chips, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(holder);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(30);
        add(sp, BorderLayout.CENTER);

        reload();
    }

    /** Reloads the catalogue from the database. */
    public void reload() {
        all = bookDAO.getAllBooks();
        Set<String> cats = new LinkedHashSet<>();
        cats.add("All");
        for (Book b : all) if (b.getCategory() != null) cats.add(b.getCategory());
        chips.setItems(new ArrayList<>(cats));
        rebuild();
    }

    private void rebuild() {
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        List<Book> shown = new ArrayList<>();
        for (Book b : all) {
            boolean catOk = category.equals("All") || category.equalsIgnoreCase(b.getCategory());
            String hay = (b.getTitle() + " " + b.getAuthor() + " " + b.getPublisher() + " " + b.getIsbn()).toLowerCase(Locale.ROOT);
            if (catOk && (q.isEmpty() || hay.contains(q))) shown.add(b);
        }
        holder.setBooks(shown);
        count.setText(shown.size() + (shown.size() == 1 ? " title" : " titles"));
    }

    // ------------------------------------------------------------------------------------------

    private class GridHolder extends JPanel implements Scrollable {
        private final List<BookCard> cards = new ArrayList<>();
        private int cols = 4;

        GridHolder() {
            super(null);
            setOpaque(false);
            addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    relayout();
                }
            });
        }

        void setBooks(List<Book> books) {
            removeAll();
            cards.clear();
            int i = 0;
            for (Book b : books) {
                BookCard c = new BookCard(b, i++);
                cards.add(c);
                add(c);
            }
            relayout();
            repaint();
        }

        void relayout() {
            int w = Math.max(CARD_W, getParent() != null ? getParent().getWidth() : getWidth());
            cols = Math.max(1, (w + GAP) / (CARD_W + GAP));
            int extra = Math.max(0, w - (cols * CARD_W + (cols - 1) * GAP));
            int x0 = extra / 2;
            for (int i = 0; i < cards.size(); i++) {
                int r = i / cols, c = i % cols;
                cards.get(i).setBounds(x0 + c * (CARD_W + GAP), 6 + r * (CARD_H + GAP), CARD_W, CARD_H);
            }
            int rows = (cards.size() + cols - 1) / cols;
            setPreferredSize(new Dimension(w, rows * (CARD_H + GAP) + 12));
            revalidate();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            if (!cards.isEmpty()) return;
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            int cx = getWidth() / 2, cy = 140;
            g.setColor(ImageFactory.withAlpha(AppColors.BEIGE_ACCENT, 36));
            g.fill(new Ellipse2D.Float(cx - 44, cy - 44, 88, 88));
            Icons.paint((Graphics2D) g.create(), "search", cx - 20, cy - 20, 40, AppColors.BEIGE_ACCENT_HOVER);
            g.setFont(AppColors.serif(java.awt.Font.BOLD, 26f));
            g.setColor(AppColors.TEXT_DARK);
            String t = "No books match your search";
            g.drawString(t, cx - g.getFontMetrics().stringWidth(t) / 2, cy + 80);
            g.setFont(AppColors.FONT_BODY);
            g.setColor(AppColors.TEXT_MUTED);
            String s = "Try a different keyword or pick another category.";
            g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, cy + 106);
            g.dispose();
        }

        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 30; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 200; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    // ------------------------------------------------------------------------------------------

    private class BookCard extends JComponent {
        private final Book book;
        private final BufferedImage cover;
        private boolean hover, plusHover;
        private float t = 0f, enter = 0f;
        private final Timer anim;

        BookCard(Book b, int index) {
            this.book = b;
            this.cover = ImageFactory.bookCover(b.getTitle(), b.getAuthor(), b.getCategory(), 132, 188);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            final long start = System.nanoTime() + index * 35_000_000L;
            anim = new Timer(14, e -> {
                long now = System.nanoTime();
                if (now > start) enter = Math.min(1f, (now - start) / 380e6f);
                t += hover ? 0.2f : -0.2f;
                t = Math.max(0f, Math.min(1f, t));
                repaint();
                if (enter >= 1f && (hover ? t >= 1f : t <= 0f)) ((Timer) e.getSource()).stop();
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    anim.start();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    plusHover = false;
                    anim.start();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (plusRect().contains(e.getPoint())) onAdd.accept(book);
                }
            });
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    boolean p = plusRect().contains(e.getPoint());
                    if (p != plusHover) {
                        plusHover = p;
                        repaint();
                    }
                }
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            anim.start();
        }

        @Override
        public void removeNotify() {
            anim.stop();
            super.removeNotify();
        }

        private Rectangle plusRect() {
            return new Rectangle(getWidth() - 58, getHeight() - 14 - 58, 42, 42);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            int w = getWidth(), h = getHeight();
            float e = 1f - (1f - enter) * (1f - enter);
            g.setComposite(java.awt.AlphaComposite.SrcOver.derive(Math.max(0f, e)));
            int lift = Math.round(t * 5) - Math.round((1f - e) * -14);
            g.translate(0, 5 - lift);
            int ch = h - 14;

            g.setColor(new Color(60, 40, 20, (int) (16 + 26 * t)));
            g.fill(new RoundRectangle2D.Float(5, 8 + t * 4, w - 10, ch, 24, 24));
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Float(0, 0, w - 1, ch, 22, 22));
            g.setStroke(new BasicStroke(hover ? 1.8f : 1.2f));
            g.setColor(hover ? AppColors.BEIGE_ACCENT : AppColors.BEIGE_BORDER);
            g.draw(new RoundRectangle2D.Float(0, 0, w - 1, ch, 22, 22));

            // cover stage
            g.setPaint(new GradientPaint(0, 0, new Color(248, 240, 226), 0, 220, new Color(240, 228, 208)));
            g.fill(new RoundRectangle2D.Float(8, 8, w - 17, 226, 16, 16));
            float sc = 1f + 0.05f * t;
            int cw = Math.round(cover.getWidth() * sc), chh = Math.round(cover.getHeight() * sc);
            g.drawImage(cover, (w - cw) / 2, 20 + (190 - chh) / 2, cw, chh, null);

            // stock chip
            int stock = book.getStockQuantity();
            String chip = stock <= 0 ? "Sold out" : (stock <= 15 ? "Only " + stock + " left" : stock + " in stock");
            Color cc = stock <= 0 ? AppColors.DANGER_TERRACOTTA : (stock <= 15 ? AppColors.WARNING_AMBER : AppColors.SUCCESS_SAGE);
            g.setFont(AppColors.sans(600, 10.5f));
            FontMetrics fm = g.getFontMetrics();
            int pw = fm.stringWidth(chip) + 18;
            g.setColor(new Color(255, 255, 255, 235));
            g.fill(new RoundRectangle2D.Float(16, 16, pw, 22, 22, 22));
            g.setColor(cc);
            g.drawString(chip, 25, 31);

            // text
            g.setFont(AppColors.sans(600, 13.5f));
            g.setColor(AppColors.TEXT_DARK);
            fm = g.getFontMetrics();
            List<String> lines = wrap(book.getTitle(), fm, w - 32, 2);
            int ty = 262;
            for (String line : lines) {
                g.drawString(line, 16, ty);
                ty += 17;
            }
            g.setFont(AppColors.sans(400, 12f));
            g.setColor(AppColors.TEXT_MUTED);
            String au = book.getAuthor();
            fm = g.getFontMetrics();
            while (au.length() > 3 && fm.stringWidth(au) > w - 32) au = au.substring(0, au.length() - 1);
            g.drawString(au, 16, 262 + 17 * 2 + 6);

            g.setFont(AppColors.sans(700, 19f));
            g.setColor(AppColors.BEIGE_PRIMARY);
            g.drawString(String.format(Locale.US, "\u20B9 %,.0f", book.getPrice()), 16, ch - 18);

            // plus button
            Rectangle p = plusRect();
            boolean enabled = stock > 0;
            g.setPaint(enabled ? new GradientPaint(p.x, p.y, plusHover ? AppColors.BEIGE_ACCENT_HOVER : AppColors.BEIGE_ACCENT, p.x, p.y + p.height, AppColors.BEIGE_PRIMARY)
                    : new GradientPaint(0, 0, new Color(210, 200, 188), 0, 1, new Color(210, 200, 188)));
            g.fill(new Ellipse2D.Float(p.x, p.y - (plusHover ? 1 : 0), p.width, p.height));
            Icons.paint((Graphics2D) g.create(), "cart", p.x + 11, p.y + 10, 20, Color.WHITE);
            g.dispose();
        }

        private List<String> wrap(String text, FontMetrics fm, int maxW, int maxLines) {
            List<String> out = new ArrayList<>();
            StringBuilder cur = new StringBuilder();
            for (String word : text.split("\\s+")) {
                String trial = cur.length() == 0 ? word : cur + " " + word;
                if (fm.stringWidth(trial) <= maxW || cur.length() == 0) cur = new StringBuilder(trial);
                else {
                    out.add(cur.toString());
                    cur = new StringBuilder(word);
                }
            }
            if (cur.length() > 0) out.add(cur.toString());
            if (out.size() > maxLines) {
                out = new ArrayList<>(out.subList(0, maxLines));
                String last = out.get(maxLines - 1);
                while (last.length() > 3 && fm.stringWidth(last + "...") > maxW) last = last.substring(0, last.length() - 1);
                out.set(maxLines - 1, last + "...");
            }
            for (int i = 0; i < out.size(); i++) {
                String s = out.get(i);
                while (s.length() > 3 && fm.stringWidth(s) > maxW) s = s.substring(0, s.length() - 1);
                out.set(i, s);
            }
            return out;
        }
    }

    // ------------------------------------------------------------------------------------------

    private class ChipBar extends JComponent {
        private List<String> items = new ArrayList<>();
        private int hover = -1;
        private final List<Rectangle> rects = new ArrayList<>();

        ChipBar() {
            setPreferredSize(new Dimension(300, 84));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = hit(e);
                    if (idx != hover) {
                        hover = idx;
                        repaint();
                    }
                }
            });
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hover = -1;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    int idx = hit(e);
                    if (idx >= 0) {
                        category = items.get(idx);
                        rebuild();
                        repaint();
                    }
                }
            });
        }

        void setItems(List<String> list) {
            items = list;
            repaint();
        }

        private int hit(MouseEvent e) {
            for (int i = 0; i < rects.size(); i++) if (rects.get(i).contains(e.getPoint())) return i;
            return -1;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            g.setFont(AppColors.sans(600, 12.5f));
            FontMetrics fm = g.getFontMetrics();
            rects.clear();
            int x = 0, y = 4, h = 34;
            for (int i = 0; i < items.size(); i++) {
                String s = items.get(i);
                int w = fm.stringWidth(s) + 28;
                if (x + w > getWidth()) {
                    x = 0;
                    y += h + 8;
                }
                if (y + h > getHeight()) {
                    rects.add(new Rectangle(-100, -100, 0, 0));
                    continue;
                }
                Rectangle r = new Rectangle(x, y, w, h);
                rects.add(r);
                boolean sel = s.equals(category);
                g.setColor(sel ? AppColors.BEIGE_PRIMARY : (i == hover ? AppColors.BEIGE_SURFACE : Color.WHITE));
                g.fill(new RoundRectangle2D.Float(r.x, r.y, r.width, r.height, h, h));
                g.setStroke(new BasicStroke(1.2f));
                g.setColor(sel ? AppColors.BEIGE_PRIMARY : AppColors.BEIGE_BORDER);
                g.draw(new RoundRectangle2D.Float(r.x + .5f, r.y + .5f, r.width - 1, r.height - 1, h, h));
                g.setColor(sel ? Color.WHITE : AppColors.TEXT_DARK);
                g.drawString(s, r.x + 14, r.y + (h + fm.getAscent() - fm.getDescent()) / 2);
                x += w + 8;
            }
            g.dispose();
        }
    }
}
