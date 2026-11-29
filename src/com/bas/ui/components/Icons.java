package com.bas.ui.components;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Crisp vector line icons (24x24 design grid) so the UI does not depend on emoji fonts.
 */
public final class Icons {

    private Icons() {
    }

    public static Icon icon(String name, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                ImageFactory.applyQuality(g2);
                paint(g2, name, x, y, size, color);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    /** Maps the emoji used in older labels to an icon name (null if unknown). */
    public static String fromText(String text) {
        if (text == null) return null;
        String t = text.trim();
        if (t.isEmpty()) return null;
        int cp = t.codePointAt(0);
        switch (cp) {
            case 0x1F4D6: case 0x1F4D5: case 0x1F4D7: case 0x1F4D8: case 0x1F4DA: return "book";
            case 0x1F6D2: return "cart";
            case 0x1F4E6: return "box";
            case 0x1F69A: return "truck";
            case 0x1F4CA: case 0x1F4C8: return "chart";
            case 0x1F4EC: case 0x1F4E8: case 0x1F4E9: case 0x1F4EC + 1: return "inbox";
            case 0x1F9FE: case 0x1F4C3: case 0x1F4DC: return "receipt";
            case 0x2B50: case 0x1F31F: return "star";
            case 0x1F4B3: return "card";
            case 0x1F451: return "crown";
            case 0x1F6CD: return "bag";
            case 0x1F50D: return "search";
            case 0x26A0: return "alert";
            case 0x2714: case 0x2705: return "check";
            case 0x20B9: return "rupee";
            case 0x1F4B0: case 0x1F4B5: return "rupee";
            case 0x1F4AC: return "chat";
            case 0x1F3E0: return "home";
            case 0x1F465: case 0x1F464: return "user";
            case 0x1F514: return "bell";
            case 0x2795: return "plus";
            default: return null;
        }
    }

    /** True for leading symbol/emoji characters that should not be drawn as text. */
    public static boolean isSymbolStart(int cp) {
        int type = Character.getType(cp);
        return type == Character.OTHER_SYMBOL || type == Character.SURROGATE || cp >= 0x1F000
                || cp == 0x2B50 || cp == 0x2714 || cp == 0x2705 || cp == 0x26A0 || cp == 0xFE0F;
    }

    /** Removes a leading emoji (and spaces) from a label. */
    public static String stripLeadingSymbol(String text) {
        if (text == null) return "";
        int i = 0;
        boolean stripped = false;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            if (isSymbolStart(cp) || cp == ' ' || cp == 0x200D) {
                i += Character.charCount(cp);
                stripped = stripped || cp != ' ';
            } else {
                break;
            }
        }
        return stripped ? text.substring(i) : text.trim();
    }

    public static void paint(Graphics2D g, String name, float x, float y, float size, Color color) {
        g.translate(x, y);
        double s = size / 24.0;
        g.scale(s, s);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (name == null ? "" : name) {
            case "home": {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 11); p.lineTo(12, 3); p.lineTo(21, 11);
                g.draw(p);
                p = new Path2D.Double();
                p.moveTo(5.5, 9.5); p.lineTo(5.5, 20); p.lineTo(18.5, 20); p.lineTo(18.5, 9.5);
                g.draw(p);
                p = new Path2D.Double();
                p.moveTo(10, 20); p.lineTo(10, 14); p.lineTo(14, 14); p.lineTo(14, 20);
                g.draw(p);
                break;
            }
            case "book": {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 6.5);
                p.curveTo(10, 4.5, 6, 4, 3, 5.2); p.lineTo(3, 19);
                p.curveTo(6, 17.8, 10, 18.4, 12, 20.2);
                p.curveTo(14, 18.4, 18, 17.8, 21, 19); p.lineTo(21, 5.2);
                p.curveTo(18, 4, 14, 4.5, 12, 6.5);
                g.draw(p);
                g.draw(new Line2D.Double(12, 6.5, 12, 20.2));
                break;
            }
            case "cart": {
                Path2D p = new Path2D.Double();
                p.moveTo(2, 3.5); p.lineTo(5, 3.5); p.lineTo(7.4, 14.5); p.lineTo(18.5, 14.5); p.lineTo(20.5, 7); p.lineTo(5.6, 7);
                g.draw(p);
                g.draw(new Ellipse2D.Double(7.7, 17.5, 3, 3));
                g.draw(new Ellipse2D.Double(15.3, 17.5, 3, 3));
                break;
            }
            case "bag": {
                Path2D p = new Path2D.Double();
                p.moveTo(5, 8); p.lineTo(19, 8); p.lineTo(20, 20.5); p.lineTo(4, 20.5); p.closePath();
                g.draw(p);
                g.draw(new Arc2D.Double(8, 3, 8, 10, 0, 180, Arc2D.OPEN));
                break;
            }
            case "box": {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 2.5); p.lineTo(21, 7); p.lineTo(21, 17); p.lineTo(12, 21.5); p.lineTo(3, 17); p.lineTo(3, 7); p.closePath();
                g.draw(p);
                p = new Path2D.Double();
                p.moveTo(3, 7); p.lineTo(12, 11.5); p.lineTo(21, 7);
                g.draw(p);
                g.draw(new Line2D.Double(12, 11.5, 12, 21.5));
                break;
            }
            case "chart": {
                g.draw(new Line2D.Double(3.5, 20.5, 20.5, 20.5));
                g.draw(new RoundRectangle2D.Double(5, 11, 3.6, 9.5, 1, 1));
                g.draw(new RoundRectangle2D.Double(10.2, 4.5, 3.6, 16, 1, 1));
                g.draw(new RoundRectangle2D.Double(15.4, 13.5, 3.6, 7, 1, 1));
                break;
            }
            case "truck": {
                g.draw(new RoundRectangle2D.Double(2, 6, 11.5, 10, 1.5, 1.5));
                Path2D p = new Path2D.Double();
                p.moveTo(13.5, 9.5); p.lineTo(18, 9.5); p.lineTo(21.5, 13); p.lineTo(21.5, 16); p.lineTo(13.5, 16);
                g.draw(p);
                g.draw(new Ellipse2D.Double(5, 15.5, 4, 4));
                g.draw(new Ellipse2D.Double(15.5, 15.5, 4, 4));
                break;
            }
            case "user": case "users": {
                g.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                g.draw(new Arc2D.Double(4.5, 14, 15, 14, 0, 180, Arc2D.OPEN));
                break;
            }
            case "star": {
                Path2D p = new Path2D.Double();
                for (int i = 0; i < 10; i++) {
                    double r = (i % 2 == 0) ? 9.5 : 4.2;
                    double a = -Math.PI / 2 + i * Math.PI / 5;
                    double px = 12 + r * Math.cos(a), py = 12.5 + r * Math.sin(a);
                    if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
                }
                p.closePath();
                g.draw(p);
                break;
            }
            case "bell": {
                Path2D p = new Path2D.Double();
                p.moveTo(5.5, 17); p.lineTo(5.5, 11); p.curveTo(5.5, 5, 18.5, 5, 18.5, 11); p.lineTo(18.5, 17); p.lineTo(20.5, 18.5); p.lineTo(3.5, 18.5); p.closePath();
                g.draw(p);
                g.draw(new Arc2D.Double(9.8, 18.5, 4.4, 4, 180, 180, Arc2D.OPEN));
                break;
            }
            case "inbox": {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 13); p.lineTo(6, 5.5); p.lineTo(18, 5.5); p.lineTo(21, 13); p.lineTo(21, 19); p.lineTo(3, 19); p.closePath();
                g.draw(p);
                p = new Path2D.Double();
                p.moveTo(3, 13); p.lineTo(8.5, 13); p.curveTo(8.5, 16.5, 15.5, 16.5, 15.5, 13); p.lineTo(21, 13);
                g.draw(p);
                break;
            }
            case "mail": {
                g.draw(new RoundRectangle2D.Double(3, 5, 18, 14, 3, 3));
                Path2D p = new Path2D.Double();
                p.moveTo(3.5, 7.5); p.lineTo(12, 13.5); p.lineTo(20.5, 7.5);
                g.draw(p);
                break;
            }
            case "receipt": {
                Path2D p = new Path2D.Double();
                p.moveTo(5, 3); p.lineTo(19, 3); p.lineTo(19, 21.5); p.lineTo(16.3, 19.8); p.lineTo(13.7, 21.5); p.lineTo(11, 19.8); p.lineTo(8.3, 21.5); p.lineTo(5, 19.8); p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(8.5, 8, 15.5, 8));
                g.draw(new Line2D.Double(8.5, 12, 15.5, 12));
                g.draw(new Line2D.Double(8.5, 16, 12.5, 16));
                break;
            }
            case "clock": {
                g.draw(new Ellipse2D.Double(3, 3, 18, 18));
                Path2D p = new Path2D.Double();
                p.moveTo(12, 7); p.lineTo(12, 12); p.lineTo(15.5, 14);
                g.draw(p);
                break;
            }
            case "logout": {
                Path2D p = new Path2D.Double();
                p.moveTo(10, 4); p.lineTo(5.5, 4); p.quadTo(4, 4, 4, 5.5); p.lineTo(4, 18.5); p.quadTo(4, 20, 5.5, 20); p.lineTo(10, 20);
                g.draw(p);
                p = new Path2D.Double();
                p.moveTo(15.5, 7.5); p.lineTo(20, 12); p.lineTo(15.5, 16.5);
                g.draw(p);
                g.draw(new Line2D.Double(20, 12, 9, 12));
                break;
            }
            case "search": {
                g.draw(new Ellipse2D.Double(4, 4, 13, 13));
                g.draw(new Line2D.Double(15, 15, 20.5, 20.5));
                break;
            }
            case "plus": {
                g.draw(new Line2D.Double(12, 5, 12, 19));
                g.draw(new Line2D.Double(5, 12, 19, 12));
                break;
            }
            case "check": {
                Path2D p = new Path2D.Double();
                p.moveTo(4.5, 12.5); p.lineTo(9.5, 17.5); p.lineTo(19.5, 6.5);
                g.draw(p);
                break;
            }
            case "alert": {
                Path2D p = new Path2D.Double();
                p.moveTo(12, 3.5); p.lineTo(21.5, 20); p.lineTo(2.5, 20); p.closePath();
                g.draw(p);
                g.draw(new Line2D.Double(12, 10, 12, 14.5));
                g.fill(new Ellipse2D.Double(11, 16.3, 2, 2));
                break;
            }
            case "rupee": {
                g.draw(new Line2D.Double(7, 5, 17, 5));
                g.draw(new Line2D.Double(7, 9.5, 17, 9.5));
                Path2D p = new Path2D.Double();
                p.moveTo(7, 5); p.curveTo(15, 4.5, 15.5, 13.5, 7.5, 13.8); p.lineTo(16, 20.5);
                g.draw(p);
                break;
            }
            case "card": {
                g.draw(new RoundRectangle2D.Double(2.5, 5, 19, 14, 3, 3));
                g.draw(new Line2D.Double(2.5, 9.5, 21.5, 9.5));
                g.draw(new Line2D.Double(6, 15, 10, 15));
                break;
            }
            case "crown": {
                Path2D p = new Path2D.Double();
                p.moveTo(3.5, 18.5); p.lineTo(2.5, 7); p.lineTo(8, 11.5); p.lineTo(12, 4.5); p.lineTo(16, 11.5); p.lineTo(21.5, 7); p.lineTo(20.5, 18.5); p.closePath();
                g.draw(p);
                break;
            }
            case "chat": {
                Path2D p = new Path2D.Double();
                p.moveTo(4, 5); p.lineTo(20, 5); p.lineTo(20, 16); p.lineTo(10.5, 16); p.lineTo(5.5, 20); p.lineTo(5.5, 16); p.lineTo(4, 16); p.closePath();
                g.draw(p);
                break;
            }
            case "lock": {
                g.draw(new RoundRectangle2D.Double(5, 10.5, 14, 10, 3, 3));
                g.draw(new Arc2D.Double(8, 3.5, 8, 10, 0, 180, Arc2D.OPEN));
                g.fill(new Ellipse2D.Double(11, 14.2, 2, 2));
                break;
            }
            case "eye": case "eyeoff": {
                Path2D p = new Path2D.Double();
                p.moveTo(2, 12); p.curveTo(6, 5, 18, 5, 22, 12); p.curveTo(18, 19, 6, 19, 2, 12);
                g.draw(p);
                g.draw(new Ellipse2D.Double(9, 9, 6, 6));
                if (name.equals("eyeoff")) g.draw(new Line2D.Double(4, 20, 20, 4));
                break;
            }
            case "dashboard": {
                g.draw(new RoundRectangle2D.Double(3.5, 3.5, 7, 9, 2, 2));
                g.draw(new RoundRectangle2D.Double(13.5, 3.5, 7, 5, 2, 2));
                g.draw(new RoundRectangle2D.Double(13.5, 11.5, 7, 9, 2, 2));
                g.draw(new RoundRectangle2D.Double(3.5, 15.5, 7, 5, 2, 2));
                break;
            }
            case "download": {
                g.draw(new Line2D.Double(12, 4, 12, 15));
                Path2D p = new Path2D.Double();
                p.moveTo(7, 11); p.lineTo(12, 16); p.lineTo(17, 11);
                g.draw(p);
                g.draw(new Line2D.Double(4.5, 20, 19.5, 20));
                break;
            }
            case "trend": {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 17); p.lineTo(9, 11); p.lineTo(13, 15); p.lineTo(21, 6.5);
                g.draw(p);
                p = new Path2D.Double();
                p.moveTo(15.5, 6.5); p.lineTo(21, 6.5); p.lineTo(21, 12);
                g.draw(p);
                break;
            }
            case "refresh": {
                g.draw(new Arc2D.Double(4, 4, 16, 16, 40, 270, Arc2D.OPEN));
                Path2D p = new Path2D.Double();
                p.moveTo(17.5, 2.5); p.lineTo(18.2, 7.2); p.lineTo(13.5, 7.5);
                g.draw(p);
                break;
            }
            case "trash": {
                g.draw(new Line2D.Double(4, 6.5, 20, 6.5));
                Path2D p = new Path2D.Double();
                p.moveTo(6.5, 6.5); p.lineTo(7.5, 20.5); p.lineTo(16.5, 20.5); p.lineTo(17.5, 6.5);
                g.draw(p);
                g.draw(new Line2D.Double(9.5, 6.5, 9.5, 3.5));
                g.draw(new Line2D.Double(9.5, 3.5, 14.5, 3.5));
                g.draw(new Line2D.Double(14.5, 3.5, 14.5, 6.5));
                break;
            }
            case "edit": {
                Path2D p = new Path2D.Double();
                p.moveTo(4, 20); p.lineTo(4.8, 15.5); p.lineTo(16.5, 3.8); p.lineTo(20.2, 7.5); p.lineTo(8.5, 19.2); p.closePath();
                g.draw(p);
                break;
            }
            default: {
                g.fill(new Ellipse2D.Double(8, 8, 8, 8));
            }
        }
        g.dispose();
    }

    // g.dispose() above is called on the translated copy created by callers.
    @SuppressWarnings("unused")
    private static Shape unused() {
        return null;
    }
}
