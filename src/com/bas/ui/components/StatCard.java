package com.bas.ui.components;

import com.bas.config.AppColors;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.Timer;

/**
 * Modern upscale KPI card widget featuring warm beige styling and subtle hover elevation.
 */
public class StatCard extends RoundedPanel {

    private final JLabel lblTitle;
    private final JLabel lblValue;
    private final JLabel lblSubtitle;
    private final JLabel lblIconBadge;
    private double shownNumber = 0;
    private Timer countTimer;
    private static final Pattern NUMBER = Pattern.compile("\\d[\\d,]*\\.?\\d*");

    public StatCard(String title, String value, String subtitle, Color accentColor) {
        this(title, value, subtitle, accentColor, "◆");
    }

    public StatCard(String title, String value, String subtitle, Color accentColor, String iconSymbol) {
        super(AppColors.CARD_WHITE, AppColors.BEIGE_BORDER, 14);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setPreferredSize(new Dimension(250, 138));

        // Top bar: Title + Icon Badge
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(AppColors.sans(600, 11f));
        lblTitle.setForeground(AppColors.TEXT_MUTED);

        String iconName = Icons.fromText(iconSymbol);
        if (iconName == null) iconName = "dashboard";
        lblIconBadge = new JLabel(Icons.icon(iconName, 20, accentColor));
        lblIconBadge.setOpaque(true);
        lblIconBadge.setBackground(ImageFactory.withAlpha(accentColor, 34));
        lblIconBadge.setBorder(BorderFactory.createEmptyBorder(7, 7, 7, 7));

        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(lblIconBadge, BorderLayout.EAST);

        // Center: Metric Value
        lblValue = new JLabel(value);
        lblValue.setFont(AppColors.FONT_NUMBER.deriveFont(25f));
        lblValue.setForeground(AppColors.TEXT_DARK);

        // Bottom: Context Subtitle
        lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(AppColors.FONT_SMALL);
        lblSubtitle.setForeground(AppColors.TEXT_MUTED);

        add(topBar, BorderLayout.NORTH);
        add(lblValue, BorderLayout.CENTER);
        add(lblSubtitle, BorderLayout.SOUTH);

        // Subtle hover effect
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackgroundColor(AppColors.CARD_HOVER);
                setBorderColor(AppColors.BEIGE_ACCENT);
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBackgroundColor(AppColors.CARD_WHITE);
                setBorderColor(AppColors.BEIGE_BORDER);
                repaint();
            }
        });
    }

    /** Sets the headline value; any number inside it counts up smoothly from the previous value. */
    public void setValue(String value) {
        if (countTimer != null) countTimer.stop();
        Matcher m = value == null ? null : NUMBER.matcher(value);
        if (m == null || !m.find()) {
            lblValue.setText(value);
            return;
        }
        final String num = m.group();
        final String prefix = value.substring(0, m.start());
        final String suffix = value.substring(m.end());
        final double target;
        try {
            target = Double.parseDouble(num.replace(",", ""));
        } catch (NumberFormatException ex) {
            lblValue.setText(value);
            return;
        }
        final int decimals = num.contains(".") ? num.length() - num.indexOf('.') - 1 : 0;
        final String fmt = (num.contains(",") ? "%," : "%") + "." + decimals + "f";
        final double from = shownNumber;
        if (from == target) {
            lblValue.setText(value);
            return;
        }
        final long start = System.nanoTime();
        countTimer = new Timer(16, e -> {
            double t = Math.min(1.0, (System.nanoTime() - start) / 750e6);
            double eased = 1 - Math.pow(1 - t, 3);
            double v = from + (target - from) * eased;
            if (t >= 1.0) {
                shownNumber = target;
                lblValue.setText(value);
                ((Timer) e.getSource()).stop();
            } else {
                lblValue.setText(prefix + String.format(Locale.US, fmt, v) + suffix);
            }
        });
        countTimer.start();
    }

    /** Jumps straight to the final value (for static renders). */
    public void finishAnimation() {
        if (countTimer != null && countTimer.isRunning()) {
            countTimer.stop();
        }
    }

    public void setSubtitle(String subtitle) {
        lblSubtitle.setText(subtitle);
    }
}
