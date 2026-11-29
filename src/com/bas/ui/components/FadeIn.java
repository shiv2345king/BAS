package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.AlphaComposite;
import javax.swing.SwingUtilities;

/**
 * Smooth screen transitions without touching window opacity (which fails on decorated frames).
 * A transparent glass pane paints a beige "curtain" that fades away:
 *  - once when the window opens (whole window), and
 *  - briefly whenever {@link #pulse()} is called (e.g. on tab changes, over the content region only).
 */
public final class FadeIn extends JComponent {

    private final Component region;
    private float alpha = 1f;
    private boolean wholeWindow = true;
    private Timer timer;

    private FadeIn(Component region) {
        this.region = region;
        setOpaque(false);
    }

    /** Installs the effect on the frame and plays the opening fade. Returns a handle for pulses. */
    public static FadeIn install(JFrame frame, Component contentRegion) {
        FadeIn fx = new FadeIn(contentRegion);
        frame.setGlassPane(fx);
        fx.alpha = 1f;
        fx.setVisible(true);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                fx.play(1f, true, 20, 0.05f);
            }
        });
        return fx;
    }

    /** Quick soft cross-fade over the content region. */
    public void pulse() {
        play(0.7f, false, 14, 0.12f);
    }

    private void play(float from, boolean whole, int delayMs, float step) {
        if (timer != null) timer.stop();
        alpha = from;
        wholeWindow = whole;
        setVisible(true);
        timer = new Timer(delayMs, e -> {
            alpha -= step;
            if (alpha <= 0f) {
                alpha = 0f;
                ((Timer) e.getSource()).stop();
                setVisible(false);
            }
            repaint();
        });
        timer.setInitialDelay(whole ? 60 : 0);
        timer.start();
    }

    /** The curtain never swallows mouse events. */
    @Override
    public boolean contains(int x, int y) {
        return false;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        if (alpha <= 0f) return;
        Graphics2D g = (Graphics2D) g0.create();
        float eased = alpha * alpha * (3 - 2 * alpha);
        g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, eased))));
        g.setColor(AppColors.BEIGE_CANVAS);
        Rectangle r;
        if (wholeWindow || region == null) {
            r = new Rectangle(0, 0, getWidth(), getHeight());
        } else {
            r = SwingUtilities.convertRectangle(region.getParent(), region.getBounds(), this);
        }
        g.fillRect(r.x, r.y, r.width, r.height);
        g.dispose();
    }
}
