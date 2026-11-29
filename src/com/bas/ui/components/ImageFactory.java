package com.bas.ui.components;

import com.bas.config.AppColors;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Procedural artwork for the app. Everything is painted with Java2D so the project stays
 * self-contained (no image files to ship) and the art stays crisp at any size.
 */
public final class ImageFactory {

    private ImageFactory() {
    }

    /** Classy cover palettes: {top, bottom, foil/gold}. */
    private static final Color[][] PALETTES = {
            {new Color(122, 38, 48), new Color(74, 20, 28), new Color(232, 196, 130)},   // burgundy
            {new Color(34, 56, 92), new Color(18, 32, 58), new Color(226, 192, 128)},    // midnight navy
            {new Color(44, 84, 66), new Color(24, 52, 40), new Color(230, 200, 140)},    // forest
            {new Color(160, 108, 48), new Color(110, 70, 28), new Color(250, 232, 190)}, // ochre
            {new Color(72, 52, 92), new Color(44, 30, 64), new Color(228, 196, 150)},    // plum
            {new Color(34, 92, 96), new Color(18, 58, 62), new Color(236, 208, 150)},    // deep teal
            {new Color(92, 70, 52), new Color(56, 40, 28), new Color(232, 200, 150)},    // espresso
            {new Color(120, 58, 40), new Color(80, 34, 22), new Color(238, 206, 150)},   // terracotta
    };

    public static Color[] paletteFor(String key) {
        int h = key == null ? 0 : Math.abs(key.toLowerCase().hashCode());
        return PALETTES[h % PALETTES.length];
    }

    /** Draws a hardback book cover generated from the title / author / category. */
    public static BufferedImage bookCover(String title, String author, String category, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        applyQuality(g);
        paintBookCover(g, title, author, category, 0, 0, w, h);
        g.dispose();
        return img;
    }

    public static void paintBookCover(Graphics2D g, String title, String author, String category,
                                      int x, int y, int w, int h) {
        Color[] pal = paletteFor(category != null && !category.isEmpty() ? category + title : title);
        int arc = Math.max(6, w / 18);

        // soft drop shadow
        g.setColor(new Color(30, 18, 10, 50));
        g.fill(new RoundRectangle2D.Float(x + 4, y + 5, w - 4, h - 4, arc, arc));

        // cover body
        RoundRectangle2D body = new RoundRectangle2D.Float(x, y, w - 5, h - 5, arc, arc);
        g.setPaint(new GradientPaint(x, y, pal[0], x, y + h, pal[1]));
        g.fill(body);

        // spine hinge + highlight
        int spine = Math.max(8, w / 11);
        g.setPaint(new GradientPaint(x, 0, new Color(0, 0, 0, 70), x + spine, 0, new Color(0, 0, 0, 0)));
        g.fillRect(x, y + 1, spine, h - 7);
        g.setColor(new Color(255, 255, 255, 38));
        g.fillRect(x + spine, y + 3, 2, h - 11);

        // inner foil frame
        g.setColor(withAlpha(pal[2], 190));
        g.setStroke(new BasicStroke(1.3f));
        int m = Math.max(10, w / 12);
        g.draw(new RoundRectangle2D.Float(x + spine + m / 2f, y + m, w - 5 - spine - m * 1.5f, h - 5 - m * 2f, 4, 4));

        // ornament: little diamond between rules at the top
        int cx = x + spine + (w - 5 - spine) / 2;
        int oy = y + m + Math.max(14, h / 12);
        g.setColor(withAlpha(pal[2], 220));
        g.drawLine(cx - w / 6, oy, cx - 7, oy);
        g.drawLine(cx + 7, oy, cx + w / 6, oy);
        Path2D diamond = new Path2D.Float();
        diamond.moveTo(cx, oy - 5);
        diamond.lineTo(cx + 5, oy);
        diamond.lineTo(cx, oy + 5);
        diamond.lineTo(cx - 5, oy);
        diamond.closePath();
        g.fill(diamond);

        // title (wrapped, serif)
        int textW = w - 5 - spine - m * 2 - 6;
        float titleSize = Math.max(11f, w / 8.2f);
        Font tf = AppColors.serif(Font.BOLD, Math.round(titleSize * 1.12f));
        g.setFont(tf);
        FontMetrics fm = g.getFontMetrics();
        List<String> lines = wrap(title == null ? "Untitled" : title, fm, textW, 5);
        int lineH = fm.getHeight();
        int ty = y + h / 2 - (lines.size() * lineH) / 2 + fm.getAscent() - 6;
        g.setColor(new Color(252, 246, 234));
        for (String line : lines) {
            g.drawString(line, cx - fm.stringWidth(line) / 2, ty);
            ty += lineH;
        }

        // author
        if (author != null && !author.isEmpty()) {
            Font af = AppColors.serif(Font.ITALIC, Math.max(11, Math.round(w / 11f)));
            g.setFont(af);
            FontMetrics afm = g.getFontMetrics();
            String a = ellipsize(author, afm, textW);
            g.setColor(withAlpha(pal[2], 235));
            g.drawString(a, cx - afm.stringWidth(a) / 2, y + h - m - 16);
        }

        // gloss
        g.setPaint(new GradientPaint(x, y, new Color(255, 255, 255, 46), x + w, y + h / 2f, new Color(255, 255, 255, 0)));
        g.fill(body);
    }

    /** Full-bleed hero illustration used for large banners: warm sky glow + bookshelf. */
    public static BufferedImage heroShelf(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        applyQuality(g);
        paintShelf(g, 0, 0, w, h, 0f, -1);
        g.dispose();
        return img;
    }

    /**
     * Paints a row of upright books standing on a shelf plank at the bottom of the box.
     *
     * @param lift index of a book that is being gently pulled out (-1 for none)
     * @param liftAmount 0..1 how far that book is pulled out
     */
    public static void paintShelf(Graphics2D g, int x, int y, int w, int h, float liftAmount, int lift) {
        // plank
        int plankH = Math.max(10, h / 9);
        int plankY = y + h - plankH;
        g.setPaint(new GradientPaint(0, plankY, new Color(140, 98, 62), 0, plankY + plankH, new Color(84, 56, 34)));
        g.fillRect(x, plankY, w, plankH);
        g.setColor(new Color(255, 230, 190, 70));
        g.fillRect(x, plankY, w, 2);
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRect(x, plankY + plankH, w, 3);

        // books
        long seed = 7;
        int cursor = x + 6;
        int index = 0;
        int maxH = h - plankH - 8;
        while (cursor < x + w - 18) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int bw = 16 + (int) (seed % 17);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int bh = (int) (maxH * (0.62 + (seed % 38) / 100.0));
            Color[] pal = PALETTES[(int) (seed % PALETTES.length)];
            int by = plankY - bh;
            float tilt = 0f;
            if (index == lift) {
                by -= (int) (liftAmount * 14);
                tilt = liftAmount * 0.06f;
            }
            Graphics2D gg = (Graphics2D) g.create();
            gg.rotate(tilt, cursor + bw / 2.0, plankY);
            paintSpine(gg, cursor, by, bw, bh, pal);
            gg.dispose();
            cursor += bw + 2;
            index++;
        }
    }

    public static int shelfBookCount(int w) {
        long seed = 7;
        int cursor = 6;
        int count = 0;
        while (cursor < w - 18) {
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int bw = 16 + (int) (seed % 17);
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            cursor += bw + 2;
            count++;
        }
        return count;
    }

    private static void paintSpine(Graphics2D g, int x, int y, int w, int h, Color[] pal) {
        g.setPaint(new GradientPaint(x, y, pal[0], x + w, y, pal[1]));
        g.fill(new RoundRectangle2D.Float(x, y, w, h, 4, 4));
        g.setColor(new Color(255, 255, 255, 40));
        g.fillRect(x + 2, y + 3, 2, h - 6);
        g.setColor(withAlpha(pal[2], 210));
        g.fillRect(x, y + h / 7, w, 2);
        g.fillRect(x, y + h / 7 + 5, w, 1);
        g.fillRect(x, y + h - h / 6, w, 2);
        g.setColor(withAlpha(pal[2], 150));
        int cy = y + h / 2;
        g.fill(new Ellipse2D.Float(x + w / 2f - 3, cy - 3, 6, 6));
    }

    public static Color withAlpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static void applyQuality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private static List<String> wrap(String text, FontMetrics fm, int maxWidth, int maxLines) {
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String trial = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(trial) <= maxWidth || cur.length() == 0) {
                cur = new StringBuilder(trial);
            } else {
                lines.add(cur.toString());
                cur = new StringBuilder(word);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        if (lines.size() > maxLines) {
            lines = new ArrayList<>(lines.subList(0, maxLines));
            lines.set(maxLines - 1, ellipsize(lines.get(maxLines - 1) + "...", fm, maxWidth));
        }
        for (int i = 0; i < lines.size(); i++) lines.set(i, ellipsize(lines.get(i), fm, maxWidth));
        return lines;
    }

    private static String ellipsize(String s, FontMetrics fm, int maxWidth) {
        if (fm.stringWidth(s) <= maxWidth) return s;
        while (s.length() > 1 && fm.stringWidth(s + "...") > maxWidth) s = s.substring(0, s.length() - 1);
        return s + "...";
    }
}
