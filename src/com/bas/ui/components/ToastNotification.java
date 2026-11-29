package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * Animated Toast Notification banner that slides/fades in at the top of a JFrame
 * to provide classy real-world application feedback.
 */
public class ToastNotification {

    public enum Type {
        SUCCESS, INFO, WARNING, ERROR
    }

    public static void show(JFrame frame, String message, Type type) {
        if (frame == null) return;

        JLayeredPane layeredPane = frame.getLayeredPane();
        if (layeredPane == null) return;

        Color bg;
        Color fg;
        Color border;
        String icon;

        switch (type) {
            case SUCCESS:
                bg = AppColors.SUCCESS_BG;
                fg = AppColors.SUCCESS_SAGE;
                border = new Color(168, 219, 191);
                icon = "✔ ";
                break;
            case WARNING:
                bg = AppColors.WARNING_BG;
                fg = AppColors.WARNING_AMBER;
                border = new Color(245, 212, 163);
                icon = "⚠ ";
                break;
            case ERROR:
                bg = AppColors.DANGER_BG;
                fg = AppColors.DANGER_TERRACOTTA;
                border = new Color(245, 178, 178);
                icon = "✖ ";
                break;
            case INFO:
            default:
                bg = AppColors.BEIGE_SURFACE;
                fg = AppColors.TEXT_DARK;
                border = AppColors.BEIGE_BORDER;
                icon = "ℹ ";
                break;
        }

        RoundedPanel toastPanel = new RoundedPanel(new BorderLayout(8, 0));
        toastPanel.setBackgroundColor(bg);
        toastPanel.setBorderColor(border);
        toastPanel.setCornerRadius(12);
        toastPanel.setShowShadow(true);
        toastPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel lblMsg = new JLabel(icon + message);
        lblMsg.setFont(AppColors.FONT_BODY_BOLD);
        lblMsg.setForeground(fg);
        toastPanel.add(lblMsg, BorderLayout.CENTER);

        int toastWidth = Math.min(480, Math.max(300, message.length() * 9 + 60));
        int toastHeight = 44;
        int targetX = (frame.getWidth() - toastWidth) / 2;
        int targetY = 24;

        toastPanel.setBounds(targetX, -50, toastWidth, toastHeight);
        layeredPane.add(toastPanel, JLayeredPane.POPUP_LAYER);

        // Slide Down Animation
        Timer slideDown = new Timer(10, null);
        slideDown.addActionListener(e -> {
            int currentY = toastPanel.getY();
            if (currentY < targetY) {
                toastPanel.setLocation(targetX, currentY + 6);
            } else {
                toastPanel.setLocation(targetX, targetY);
                slideDown.stop();

                // Wait 2.8 seconds, then slide back up
                Timer dismissTimer = new Timer(2800, dismissEvent -> {
                    Timer slideUp = new Timer(10, null);
                    slideUp.addActionListener(upEvent -> {
                        int upY = toastPanel.getY();
                        if (upY > -50) {
                            toastPanel.setLocation(targetX, upY - 6);
                        } else {
                            slideUp.stop();
                            layeredPane.remove(toastPanel);
                            frame.repaint();
                        }
                    });
                    slideUp.start();
                });
                dismissTimer.setRepeats(false);
                dismissTimer.start();
            }
        });
        slideDown.start();
    }
}
