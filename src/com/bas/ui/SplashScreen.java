package com.bas.ui;

import com.bas.config.AppColors;
import com.bas.ui.components.BookLogo;
import com.bas.ui.components.BrandArtPanel;
import com.bas.ui.components.ImageFactory;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.Timer;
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
import java.awt.geom.RoundRectangle2D;

/** Animated start-up splash with a progress bar and friendly status messages. */
public class SplashScreen extends JWindow {

    private static final String[] STEPS = {
            "Warming up the reading lamp…", "Opening the ledger…", "Dusting the shelves…", "Arranging new arrivals…", "Welcome in."};

    private final Progress progress = new Progress();
    private final JLabel status = new JLabel(STEPS[0], SwingConstants.CENTER);
    private Timer timer;
    private float value = 0f;

    public SplashScreen() {
        BrandArtPanel art = new BrandArtPanel();
        art.setLayout(new GridBagLayout());
        art.setBorder(BorderFactory.createEmptyBorder(26, 40, 26 + BrandArtPanel.shelfHeight(), 40));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.insets = new Insets(0, 0, 8, 0);
        art.add(new BookLogo(96), c);

        JLabel brand = new JLabel("H E R I T A G E   B O O K S T O R E", SwingConstants.CENTER);
        brand.setFont(AppColors.sans(600, 12f));
        brand.setForeground(AppColors.BEIGE_GOLD);
        c.gridy = 1;
        art.add(brand, c);

        JLabel title = new JLabel("Bookshop Automation", SwingConstants.CENTER);
        title.setFont(AppColors.serif(Font.BOLD, 44f));
        title.setForeground(Color.WHITE);
        c.gridy = 2;
        c.insets = new Insets(2, 0, 14, 0);
        art.add(title, c);

        c.gridy = 3;
        c.insets = new Insets(0, 0, 10, 0);
        progress.setPreferredSize(new Dimension(360, 8));
        art.add(progress, c);

        status.setFont(AppColors.sans(400, 13f));
        status.setForeground(new Color(224, 206, 180));
        c.gridy = 4;
        art.add(status, c);

        setContentPane(art);
        setSize(640, 430);
        setLocationRelativeTo(null);
        try {
            setShape(new RoundRectangle2D.Float(0, 0, 640, 430, 28, 28));
        } catch (Exception ignored) {
        }
    }

    /** Starts the progress animation; {@code minMillis} is how long the bar takes to fill. */
    public void start(int minMillis) {
        final long t0 = System.nanoTime();
        timer = new Timer(16, e -> {
            double t = Math.min(1.0, (System.nanoTime() - t0) / (minMillis * 1e6));
            value = (float) (1 - Math.pow(1 - t, 2.2));
            int idx = Math.min(STEPS.length - 1, (int) (t * STEPS.length));
            status.setText(STEPS[idx]);
            progress.repaint();
        });
        timer.start();
    }

    @Override
    public void dispose() {
        if (timer != null) timer.stop();
        super.dispose();
    }

    private class Progress extends JComponent {
        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            ImageFactory.applyQuality(g);
            int w = getWidth(), h = getHeight();
            g.setColor(new Color(255, 255, 255, 30));
            g.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
            int len = Math.max(h, (int) (w * value));
            g.setPaint(new GradientPaint(0, 0, AppColors.BEIGE_ACCENT, len, 0, new Color(245, 214, 160)));
            g.fill(new RoundRectangle2D.Float(0, 0, len, h, h, h));
            g.dispose();
        }
    }
}
