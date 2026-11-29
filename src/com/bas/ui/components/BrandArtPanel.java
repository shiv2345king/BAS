package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Random;

/**
 * Animated brand backdrop for the login screen:
 * deep espresso gradient, a breathing lamp glow, drifting golden dust motes, and a bookshelf
 * from which a random book is slowly pulled out and slid back in.
 */
public class BrandArtPanel extends JPanel {

    private static final int MOTES = 38;
    private static final int SHELF_H = 118;

    private final float[] mx = new float[MOTES];
    private final float[] my = new float[MOTES];
    private final float[] mv = new float[MOTES];
    private final float[] mr = new float[MOTES];
    private final float[] mp = new float[MOTES];
    private final Timer timer;
    private long t0 = System.nanoTime();
    private double fixedTime = -1;

    private int liftIndex = 0;
    private int lastCycle = -1;

    public BrandArtPanel() {
        setOpaque(true);
        Random rnd = new Random(42);
        for (int i = 0; i < MOTES; i++) {
            mx[i] = rnd.nextFloat();
            my[i] = rnd.nextFloat();
            mv[i] = 0.015f + rnd.nextFloat() * 0.035f;
            mr[i] = 1.2f + rnd.nextFloat() * 2.6f;
            mp[i] = rnd.nextFloat() * 6.28f;
        }
        timer = new Timer(33, e -> repaint());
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

    /** Freezes the animation at the given time (seconds) for static renders. */
    public void freezeAt(double seconds) {
        timer.stop();
        fixedTime = seconds;
        repaint();
    }

    /** Height reserved at the bottom of the panel for the bookshelf illustration. */
    public static int shelfHeight() {
        return SHELF_H;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        ImageFactory.applyQuality(g);
        int w = getWidth();
        int h = getHeight();
        double t = fixedTime >= 0 ? fixedTime : (System.nanoTime() - t0) / 1e9;

        // backdrop
        g.setPaint(new GradientPaint(0, 0, new Color(52, 34, 22), 0, h, AppColors.ESPRESSO_DARK));
        g.fillRect(0, 0, w, h);

        // lamp glow (breathing)
        float breathe = (float) (0.5 + 0.5 * Math.sin(t * 1.1));
        float radius = Math.max(w, h) * (0.55f + 0.06f * breathe);
        RadialGradientPaint glow = new RadialGradientPaint(
                new Point2D.Float(w * 0.5f, h * 0.30f), radius,
                new float[]{0f, 0.45f, 1f},
                new Color[]{new Color(214, 160, 96, (int) (95 + 40 * breathe)), new Color(150, 100, 56, 40), new Color(43, 29, 20, 0)});
        g.setPaint(glow);
        g.fillRect(0, 0, w, h);

        // dust motes
        for (int i = 0; i < MOTES; i++) {
            float y = (my[i] - (float) (t * mv[i])) % 1f;
            if (y < 0) y += 1f;
            float x = mx[i] + 0.018f * (float) Math.sin(t * 0.6 + mp[i]);
            float tw = 0.5f + 0.5f * (float) Math.sin(t * 1.7 + mp[i]);
            int a = (int) (40 + 150 * tw * Math.min(1f, y * 3f) * Math.min(1f, (1f - y) * 3f));
            g.setColor(new Color(244, 214, 160, Math.max(0, Math.min(255, a))));
            float r = mr[i];
            g.fill(new Ellipse2D.Float(x * w - r, y * (h - SHELF_H) - r, r * 2, r * 2));
        }

        // bookshelf with one book sliding out every ~5 s
        int shelfY = h - SHELF_H;
        int count = ImageFactory.shelfBookCount(w);
        double cycleT = t / 5.0;
        int cycle = (int) Math.floor(cycleT);
        if (cycle != lastCycle) {
            lastCycle = cycle;
            liftIndex = (cycle * 7 + 3) % Math.max(1, count);
        }
        double within = cycleT - cycle;
        float lift = within < 0.5 ? (float) Math.sin(within / 0.5 * Math.PI) : 0f;
        ImageFactory.paintShelf(g, 0, shelfY, w, SHELF_H, lift, liftIndex);

        // shelf shadow fade into the plank
        g.setPaint(new GradientPaint(0, shelfY - 24, new Color(43, 29, 20, 0), 0, shelfY, new Color(43, 29, 20, 70)));
        g.fillRect(0, shelfY - 24, w, 24);
        g.dispose();
    }
}
