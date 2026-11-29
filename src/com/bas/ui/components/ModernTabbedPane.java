package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Drop-in replacement for JTabbedPane that renders a modern dark sidebar navigation
 * (vector icons, sliding highlight, live clock) plus a serif page header above the content.
 */
public class ModernTabbedPane extends JPanel {

    private static final int NAV_W = 280;
    private static final int ITEM_H = 58;
    private static final int NAV_TOP = 74;

    private static class Item {
        String icon;
        String title;
        String sub;
        Component comp;
    }

    private final List<Item> items = new ArrayList<>();
    private final List<ChangeListener> listeners = new ArrayList<>();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JLabel pageTitle = new JLabel(" ");
    private final JLabel pageSub = new JLabel(" ");
    private final SideNav nav = new SideNav();
    private final JPanel topStack = new JPanel(new BorderLayout());
    private int selected = -1;
    private String roleCaption = "Management Suite";

    public ModernTabbedPane() {
        super(new BorderLayout());
        setOpaque(false);

        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(4, 32, 26, 32));

        pageTitle.setFont(AppColors.FONT_TITLE);
        pageTitle.setForeground(AppColors.TEXT_DARK);
        pageSub.setFont(AppColors.FONT_BODY);
        pageSub.setForeground(AppColors.TEXT_MUTED);

        JPanel head = new JPanel(new BorderLayout(0, 2));
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(22, 32, 12, 32));
        JPanel titles = new JPanel(new java.awt.GridLayout(2, 1, 0, 0));
        titles.setOpaque(false);
        titles.add(pageTitle);
        titles.add(pageSub);
        head.add(titles, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        topStack.setOpaque(false);
        topStack.add(head, BorderLayout.NORTH);
        right.add(topStack, BorderLayout.NORTH);
        right.add(cards, BorderLayout.CENTER);

        add(nav, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
    }

    /** Optional strip (e.g. KPI cards) shown under the page title on every page. */
    public void setTopStrip(Component strip) {
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.setBorder(BorderFactory.createEmptyBorder(0, 32, 14, 32));
        holder.add(strip, BorderLayout.CENTER);
        topStack.add(holder, BorderLayout.CENTER);
        topStack.revalidate();
    }

    /** Short caption shown at the top of the sidebar (e.g. the role). */
    public void setRoleCaption(String caption) {
        this.roleCaption = caption;
        nav.repaint();
    }

    public void addTab(String title, Component comp) {
        Item it = new Item();
        String t = title == null ? "" : title.trim();
        it.icon = Icons.fromText(t);
        boolean plus = t.startsWith("+");
        String text = plus ? t.substring(1).trim() : Icons.stripLeadingSymbol(t);
        if (plus) it.icon = "plus";
        Matcher m = Pattern.compile("^(.*?)\\s*\\(([^)]*)\\)\\s*$").matcher(text);
        if (m.matches()) {
            it.title = m.group(1).trim();
            it.sub = "Process " + m.group(2).trim();
        } else {
            it.title = text;
            it.sub = null;
        }
        if (it.icon == null) it.icon = iconFromKeywords(it.title);
        it.comp = comp;
        items.add(it);
        cards.add(comp, String.valueOf(items.size() - 1));
        if (selected < 0) setSelectedIndex(0);
        nav.repaint();
    }

    private static String iconFromKeywords(String t) {
        String s = t.toLowerCase(Locale.ROOT);
        if (s.contains("feedback") || s.contains("review") || s.contains("rating")) return "star";
        if (s.contains("demand") || s.contains("request")) return "inbox";
        if (s.contains("history") || s.contains("invoice")) return "receipt";
        if (s.contains("report") || s.contains("analytic") || s.contains("sales") && !s.contains("counter")) return "chart";
        if (s.contains("vendor") || s.contains("supply") || s.contains("deliver")) return "truck";
        if (s.contains("inventory")) return "box";
        if (s.contains("pos") || s.contains("billing") || s.contains("cart") || s.contains("counter")) return "cart";
        if (s.contains("browse") || s.contains("search") || s.contains("discover")) return "search";
        if (s.contains("overview") || s.contains("dashboard")) return "dashboard";
        if (s.contains("order")) return "bag";
        return "book";
    }

    public int getSelectedIndex() {
        return selected;
    }

    public void setSelectedIndex(int index) {
        if (index < 0 || index >= items.size() || index == selected) return;
        selected = index;
        Item it = items.get(index);
        cardLayout.show(cards, String.valueOf(index));
        pageTitle.setText(it.title);
        pageSub.setText(it.sub != null ? it.sub + "  ·  " + roleCaption : roleCaption);
        nav.slideTo(index);
        ChangeEvent ev = new ChangeEvent(this);
        for (ChangeListener l : new ArrayList<>(listeners)) l.stateChanged(ev);
    }

    public void addChangeListener(ChangeListener l) {
        listeners.add(l);
    }

    /** Finishes the sliding highlight instantly (for static renders). */
    public void finishAnimation() {
        nav.snap();
    }

    // ------------------------------------------------------------------------------------------

    private class SideNav extends JComponent {
        private float pillY = NAV_TOP;
        private float target = NAV_TOP;
        private int hover = -1;
        private final Timer anim;
        private final Timer clock;

        SideNav() {
            setPreferredSize(new Dimension(NAV_W, 100));
            setCursor(Cursor.getDefaultCursor());
            anim = new Timer(14, e -> {
                float d = target - pillY;
                if (Math.abs(d) < 0.6f) {
                    pillY = target;
                    ((Timer) e.getSource()).stop();
                } else {
                    pillY += d * 0.26f;
                }
                repaint();
            });
            clock = new Timer(1000, e -> repaint());
            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = indexAt(e.getY());
                    if (idx != hover) {
                        hover = idx;
                        setCursor(Cursor.getPredefinedCursor(idx >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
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
                    int idx = indexAt(e.getY());
                    if (idx >= 0) setSelectedIndex(idx);
                }
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            clock.start();
        }

        @Override
        public void removeNotify() {
            clock.stop();
            anim.stop();
            super.removeNotify();
        }

        void slideTo(int index) {
            target = NAV_TOP + index * ITEM_H;
            anim.start();
        }

        void snap() {
            anim.stop();
            pillY = target;
            repaint();
        }

        private int indexAt(int y) {
            int idx = (y - NAV_TOP) / ITEM_H;
            if (y < NAV_TOP || idx < 0 || idx >= items.size()) return -1;
            return idx;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            int w = getWidth(), h = getHeight();
            g.setPaint(new GradientPaint(0, 0, new Color(58, 40, 27), 0, h, new Color(34, 23, 16)));
            g.fillRect(0, 0, w, h);
            g.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.2f, 0), 260f, new float[]{0f, 1f},
                    new Color[]{new Color(214, 160, 96, 60), new Color(214, 160, 96, 0)}));
            g.fillRect(0, 0, w, 260);
            g.setColor(new Color(255, 255, 255, 14));
            g.fillRect(w - 1, 0, 1, h);

            // caption
            g.setFont(AppColors.sans(600, 11f));
            g.setColor(new Color(196, 160, 112));
            drawSpaced(g, "NAVIGATION", 30, 48, 2.6f);

            // moving highlight
            if (selected >= 0) {
                g.setColor(new Color(255, 255, 255, 26));
                g.fill(new RoundRectangle2D.Float(14, pillY + 3, w - 28, ITEM_H - 6, 14, 14));
                g.setColor(AppColors.BEIGE_ACCENT);
                g.fill(new RoundRectangle2D.Float(14, pillY + 14, 4, ITEM_H - 28, 4, 4));
            }

            for (int i = 0; i < items.size(); i++) {
                Item it = items.get(i);
                int y = NAV_TOP + i * ITEM_H;
                boolean sel = i == selected;
                if (i == hover && !sel) {
                    g.setColor(new Color(255, 255, 255, 12));
                    g.fill(new RoundRectangle2D.Float(14, y + 3, w - 28, ITEM_H - 6, 14, 14));
                }
                Color ic = sel ? AppColors.BEIGE_GOLD : (i == hover ? new Color(240, 226, 206) : new Color(190, 170, 146));
                Icons.paint((Graphics2D) g.create(), it.icon, 32, y + (ITEM_H - 22) / 2f, 22, ic);

                int tx = 68;
                int maxW = w - tx - 18;
                g.setFont(sel ? AppColors.sans(600, 14.5f) : AppColors.sans(500, 14.5f));
                g.setColor(sel ? Color.WHITE : new Color(226, 210, 188));
                FontMetrics fm = g.getFontMetrics();
                String title = ellipsize(it.title, fm, maxW);
                if (it.sub == null) {
                    g.drawString(title, tx, y + ITEM_H / 2 + fm.getAscent() / 2 - 2);
                } else {
                    g.drawString(title, tx, y + 24);
                    g.setFont(AppColors.sans(400, 11.5f));
                    g.setColor(new Color(176, 150, 118));
                    g.drawString(ellipsize(it.sub, g.getFontMetrics(), maxW), tx, y + 41);
                }
            }

            // bottom clock card
            int cardH = 98, cy = h - cardH - 22;
            if (cy > NAV_TOP + items.size() * ITEM_H + 10) {
                g.setColor(new Color(255, 255, 255, 14));
                g.fill(new RoundRectangle2D.Float(18, cy, w - 36, cardH, 18, 18));
                g.setColor(new Color(255, 255, 255, 24));
                g.draw(new RoundRectangle2D.Float(18.5f, cy + .5f, w - 37, cardH - 1, 18, 18));
                LocalDateTime now = LocalDateTime.now();
                g.setFont(AppColors.serif(Font.BOLD, 34f));
                g.setColor(Color.WHITE);
                g.drawString(now.format(DateTimeFormatter.ofPattern("hh:mm")), 36, cy + 46);
                g.setFont(AppColors.sans(600, 12.5f));
                g.setColor(AppColors.BEIGE_GOLD);
                g.drawString(now.format(DateTimeFormatter.ofPattern("a", Locale.ENGLISH)) + "  ·  " + now.format(DateTimeFormatter.ofPattern("ss")) + "s", 140, cy + 44);
                g.setFont(AppColors.sans(400, 12.5f));
                g.setColor(new Color(214, 196, 170));
                g.drawString(now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)), 36, cy + 72);
                g.setFont(AppColors.sans(400, 11f));
                g.setColor(new Color(150, 128, 100));
                g.drawString("Heritage Bookstore  ·  BAS v2.0", 36, cy + cardH + 14);
            }
            g.dispose();
        }

        private void drawSpaced(Graphics2D g, String text, int x, int y, float spacing) {
            float cx = x;
            FontMetrics fm = g.getFontMetrics();
            for (char ch : text.toCharArray()) {
                g.drawString(String.valueOf(ch), cx, y);
                cx += fm.charWidth(ch) + spacing;
            }
        }

        private String ellipsize(String s, FontMetrics fm, int maxW) {
            if (fm.stringWidth(s) <= maxW) return s;
            while (s.length() > 1 && fm.stringWidth(s + "…") > maxW) s = s.substring(0, s.length() - 1);
            return s + "…";
        }
    }
}
