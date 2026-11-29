package com.bas.ui.components;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Base for charts that "grow in" whenever they are shown or receive new data. */
public abstract class AnimatedChart extends JPanel {

    protected float progress = 0f;
    private final Timer timer;

    protected AnimatedChart() {
        setOpaque(false);
        timer = new Timer(15, e -> {
            progress = Math.min(1f, progress + 0.035f);
            repaint();
            if (progress >= 1f) ((Timer) e.getSource()).stop();
        });
    }

    protected float eased() {
        float t = progress;
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }

    public void replay() {
        progress = 0f;
        timer.restart();
    }

    /** Jump to the final frame (for static renders). */
    public void finish() {
        timer.stop();
        progress = 1f;
        repaint();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        replay();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    @Override
    protected final void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        ImageFactory.applyQuality(g);
        paintChart(g, getWidth(), getHeight());
        g.dispose();
    }

    protected abstract void paintChart(Graphics2D g, int w, int h);
}
