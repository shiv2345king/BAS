package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.JButton;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern classy rounded button featuring smooth animated hover transitions
 * and subtle tactile click feedback.
 */
public class RoundedButton extends JButton {

    private Color normalColor;
    private Color hoverColor;
    private Color currentColor;
    private Color textColor;
    private Color borderColor = null;
    private int cornerRadius = 12;
    private boolean isPressed = false;
    private float animationProgress = 0.0f;
    private Timer fadeTimer;

    public RoundedButton(String text) {
        this(text, AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, Color.WHITE);
    }

    public RoundedButton(String text, Color normalColor, Color hoverColor, Color textColor) {
        super(text);
        this.normalColor = normalColor;
        this.hoverColor = hoverColor;
        this.currentColor = normalColor;
        this.textColor = textColor;

        setForeground(textColor);
        applyLabel(text);
        setFont(AppColors.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(135, 38));

        initAnimation();
    }

    private String iconName;

    /** Leading emoji / "+" in labels become crisp vector icons instead of (often missing) emoji glyphs. */
    private void applyLabel(String text) {
        Color ic = textColor != null ? textColor : Color.WHITE;
        if (text != null && text.startsWith("+ ")) {
            iconName = "plus";
            super.setText(text.substring(2).trim());
            setIcon(Icons.icon(iconName, 16, ic));
        } else if (text != null && !text.isEmpty() && Icons.isSymbolStart(text.codePointAt(0))) {
            iconName = Icons.fromText(text);
            super.setText(Icons.stripLeadingSymbol(text));
            setIcon(iconName == null ? null : Icons.icon(iconName, 16, ic));
        } else {
            iconName = null;
            super.setText(text);
            setIcon(null);
        }
        setIconTextGap(8);
    }

    @Override
    public void setText(String text) {
        applyLabel(text);
    }

    /** Keeps explicitly sized buttons, but never lets them be narrower/shorter than their label needs. */
    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        FontMetrics fm = getFontMetrics(getFont());
        String text = getText() == null ? "" : getText();
        int needW = fm.stringWidth(text) + 40 + (getIcon() != null ? 26 : 0);
        int needH = fm.getHeight() + 16;
        return new Dimension(Math.max(d.width, needW), Math.max(d.height, needH));
    }

    private void initAnimation() {
        fadeTimer = new Timer(15, e -> {
            repaint();
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    animateTo(1.0f);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (isEnabled()) {
                    animateTo(0.0f);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (isEnabled()) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    private void animateTo(float target) {
        if (fadeTimer.isRunning()) {
            fadeTimer.stop();
        }

        fadeTimer = new Timer(12, e -> {
            float step = 0.12f;
            if (animationProgress < target) {
                animationProgress = Math.min(target, animationProgress + step);
            } else if (animationProgress > target) {
                animationProgress = Math.max(target, animationProgress - step);
            }

            currentColor = interpolateColor(normalColor, hoverColor, animationProgress);
            repaint();

            if (animationProgress == target) {
                ((Timer) e.getSource()).stop();
            }
        });
        fadeTimer.start();
    }

    private Color interpolateColor(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * ratio);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio);
        int a = (int) (c1.getAlpha() + (c2.getAlpha() - c1.getAlpha()) * ratio);
        return new Color(r, g, b, a);
    }

    public void setColors(Color normal, Color hover, Color text) {
        this.normalColor = normal;
        this.hoverColor = hover;
        this.currentColor = normal;
        this.textColor = text;
        setForeground(text);
        if (iconName != null) setIcon(Icons.icon(iconName, 16, text));
        repaint();
    }

    public void setBorderColor(Color border) {
        this.borderColor = border;
        repaint();
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int yOffset = isPressed ? 1 : 0;
        int width = getWidth() - 1;
        int height = getHeight() - 1;

        if (!isEnabled()) {
            g2.setColor(AppColors.BEIGE_BORDER);
        } else {
            g2.setColor(currentColor);
        }

        g2.fillRoundRect(0, yOffset, width, height, cornerRadius, cornerRadius);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, yOffset, width, height, cornerRadius, cornerRadius);
        }

        g2.dispose();

        // Paint text slightly offset if pressed
        Graphics gText = g.create();
        if (isPressed) {
            gText.translate(0, 1);
        }
        super.paintComponent(gText);
        gText.dispose();
    }
}
