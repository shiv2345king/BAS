package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/**
 * Painted open-book logo with a page that turns every few seconds.
 */
public class BookLogo extends JComponent {

    private final int size;
    private float phase = 0f;           // 0..1 over the whole cycle
    private final Timer timer;

    public BookLogo(int size) {
        this.size = size;
        setOpaque(false);
        setPreferredSize(new Dimension(size, (int) (size * 0.8)));
        timer = new Timer(33, e -> {
            phase += 0.033f / 3.2f;   // ~3.2 s per loop
            if (phase >= 1f) phase -= 1f;
            repaint();
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    /** Sets a fixed animation frame (0..1) and stops the timer; used for static renders. */
    public void freeze(float p) {
        timer.stop();
        phase = p;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        ImageFactory.applyQuality(g);
        int w = getWidth();
        int h = getHeight();
        double s = Math.min(w / 1.0, h / 0.8);
        g.translate((w - s) / 2.0, (h - s * 0.8) / 2.0);
        g.scale(s / 100.0, s / 100.0);

        // cover
        Path2D cover = new Path2D.Double();
        cover.moveTo(50, 70);
        cover.curveTo(36, 62, 14, 62, 4, 66);
        cover.lineTo(4, 26);
        cover.curveTo(14, 22, 36, 22, 50, 30);
        cover.curveTo(64, 22, 86, 22, 96, 26);
        cover.lineTo(96, 66);
        cover.curveTo(86, 62, 64, 62, 50, 70);
        cover.closePath();
        g.setColor(AppColors.BEIGE_PRIMARY);
        g.fill(cover);

        Path2D left = page(false);
        Path2D right = page(true);
        g.setColor(new Color(250, 241, 224));
        g.fill(left);
        g.fill(right);
        g.setColor(ImageFactory.withAlpha(AppColors.BEIGE_ACCENT, 200));
        g.setStroke(new java.awt.BasicStroke(1.4f));
        for (int i = 0; i < 3; i++) {
            g.drawLine(14, 38 + i * 6, 42, 41 + i * 6);
            g.drawLine(58, 41 + i * 6, 86, 38 + i * 6);
        }

        // turning page: spend the first ~65 % of the cycle turning, then rest
        float t = Math.min(1f, phase / 0.65f);
        if (phase < 0.65f) {
            double eased = t * t * (3 - 2 * t);
            double sx = Math.cos(eased * Math.PI);          // +1 (right) → -1 (left)
            AffineTransform at = new AffineTransform();
            at.translate(50, 0);
            at.scale(sx, 1);
            at.translate(-50, 0);
            double lift = Math.sin(eased * Math.PI) * 5;
            at.translate(0, -lift);
            Path2D flip = new Path2D.Double(right, at);
            int shade = (int) (225 + 25 * Math.abs(sx));
            g.setColor(new Color(shade, Math.min(255, shade - 6), Math.min(255, shade - 22)));
            g.fill(flip);
            g.setColor(ImageFactory.withAlpha(AppColors.BEIGE_ACCENT, 140));
            g.draw(flip);
        }

        // gold spine line
        g.setColor(AppColors.BEIGE_ACCENT);
        g.setStroke(new java.awt.BasicStroke(1.6f));
        g.drawLine(50, 30, 50, 69);
        g.dispose();
    }

    private Path2D page(boolean right) {
        Path2D p = new Path2D.Double();
        if (right) {
            p.moveTo(50, 66);
            p.curveTo(62, 58, 80, 57, 92, 60);
            p.lineTo(92, 24);
            p.curveTo(80, 21, 62, 22, 50, 29);
        } else {
            p.moveTo(50, 66);
            p.curveTo(38, 58, 20, 57, 8, 60);
            p.lineTo(8, 24);
            p.curveTo(20, 21, 38, 22, 50, 29);
        }
        p.closePath();
        return p;
    }
}
