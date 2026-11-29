package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * Card container panel featuring smooth anti-aliased corners,
 * optional subtle soft drop-shadow, and warm beige borders.
 */
public class RoundedPanel extends JPanel {

    private Color backgroundColor;
    private Color borderColor;
    private int cornerRadius = 14;
    private boolean showShadow = false;

    public RoundedPanel() {
        this(AppColors.CARD_WHITE, AppColors.BEIGE_BORDER, 14);
    }

    public RoundedPanel(LayoutManager layout) {
        super(layout);
        this.backgroundColor = AppColors.CARD_WHITE;
        this.borderColor = AppColors.BEIGE_BORDER;
        this.cornerRadius = 14;
        setOpaque(false);
    }

    public RoundedPanel(Color bgColor, Color borderColor, int radius) {
        this.backgroundColor = bgColor;
        this.borderColor = borderColor;
        this.cornerRadius = radius;
        setOpaque(false);
    }

    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
        repaint();
    }

    public void setBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    public void setShowShadow(boolean show) {
        this.showShadow = show;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int shadowOffset = showShadow ? 3 : 0;
        int width = getWidth() - 1 - shadowOffset;
        int height = getHeight() - 1 - shadowOffset;

        // Draw soft shadow if enabled
        if (showShadow) {
            g2.setColor(new Color(43, 29, 20, 18));
            g2.fillRoundRect(shadowOffset, shadowOffset, width, height, cornerRadius, cornerRadius);
        }

        // Fill background
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, width, height, cornerRadius, cornerRadius);

        // Draw border if set
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, width, height, cornerRadius, cornerRadius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
