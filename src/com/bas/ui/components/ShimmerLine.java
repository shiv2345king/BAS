package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;

/** Thin gold rule with a highlight that glides across it. Used under dashboard headers. */
public class ShimmerLine extends JComponent {

    private float pos = 0f;
    private final Timer timer;

    public ShimmerLine() {
        setPreferredSize(new Dimension(100, 4));
        setOpaque(true);
        timer = new Timer(24, e -> {
            pos += 0.006f;
            if (pos > 1.4f) pos = -0.4f;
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

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        int w = getWidth();
        int h = getHeight();
        g.setColor(AppColors.BEIGE_PRIMARY);
        g.fillRect(0, 0, w, h);
        g.setPaint(new GradientPaint(0, 0, AppColors.BEIGE_PRIMARY, w / 2f, 0, AppColors.BEIGE_ACCENT, false));
        g.fillRect(0, 0, w / 2, h);
        g.setPaint(new GradientPaint(w / 2f, 0, AppColors.BEIGE_ACCENT, w, 0, AppColors.BEIGE_PRIMARY, false));
        g.fillRect(w / 2, 0, w - w / 2, h);

        int cx = (int) (pos * w);
        int half = Math.max(60, w / 9);
        g.setPaint(new GradientPaint(cx - half, 0, new Color(255, 245, 220, 0), cx, 0, new Color(255, 245, 220, 230)));
        g.fillRect(cx - half, 0, half, h);
        g.setPaint(new GradientPaint(cx, 0, new Color(255, 245, 220, 230), cx + half, 0, new Color(255, 245, 220, 0)));
        g.fillRect(cx, 0, half, h);
        g.dispose();
    }
}
