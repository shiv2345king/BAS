package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/** Round gold avatar showing the user's initials. */
public class AvatarBadge extends JComponent {
    private final String initials;
    private final int size;

    public AvatarBadge(String fullName, int size) {
        this.size = size;
        StringBuilder sb = new StringBuilder();
        if (fullName != null) {
            String clean = fullName.replaceAll("\\(.*?\\)", "").trim();
            for (String part : clean.split("\\s+")) {
                if (!part.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        initials = sb.length() == 0 ? "U" : sb.toString();
        setPreferredSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        ImageFactory.applyQuality(g);
        g.setPaint(new GradientPaint(0, 0, new Color(232, 190, 130), size, size, new Color(176, 120, 60)));
        g.fill(new Ellipse2D.Float(1, 1, size - 2, size - 2));
        g.setColor(new Color(255, 255, 255, 90));
        g.setStroke(new java.awt.BasicStroke(1.5f));
        g.draw(new Ellipse2D.Float(1.5f, 1.5f, size - 3, size - 3));
        g.setFont(AppColors.sans(700, size * 0.38f));
        g.setColor(AppColors.ESPRESSO_DARK);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(initials, (size - fm.stringWidth(initials)) / 2f, (size + fm.getAscent() - fm.getDescent()) / 2f);
        g.dispose();
    }
}
