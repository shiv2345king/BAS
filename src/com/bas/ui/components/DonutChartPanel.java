package com.bas.ui.components;

import com.bas.config.AppColors;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Animated donut chart with a legend. */
public class DonutChartPanel extends AnimatedChart {

    private static final Color[] PALETTE = {
            new Color(122, 91, 66), new Color(197, 148, 88), new Color(45, 122, 88), new Color(34, 56, 92),
            new Color(160, 70, 70), new Color(72, 52, 92), new Color(34, 92, 96), new Color(212, 163, 115)};

    private final List<String> labels = new ArrayList<>();
    private final List<Double> values = new ArrayList<>();
    private String centerLabel = "units";

    public void setCenterLabel(String s) {
        centerLabel = s;
    }

    public void setData(List<String> labels, List<Double> values) {
        this.labels.clear();
        this.values.clear();
        this.labels.addAll(labels);
        this.values.addAll(values);
        replay();
    }

    @Override
    protected void paintChart(Graphics2D g, int w, int h) {
        double total = 0;
        for (double v : values) total += v;
        if (total <= 0) {
            g.setFont(AppColors.FONT_BODY);
            g.setColor(AppColors.TEXT_MUTED);
            g.drawString("No stock data", 10, h / 2);
            return;
        }
        int d = Math.min(h - 10, (int) (w * 0.42));
        int x = 6, y = (h - d) / 2;
        float thick = d * 0.2f;
        double start = 90;
        float e = eased();
        g.setStroke(new BasicStroke(thick, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        double drawn = 0;
        for (int i = 0; i < values.size(); i++) {
            double sweep = -360.0 * values.get(i) / total * e;
            g.setColor(PALETTE[i % PALETTE.length]);
            g.draw(new Arc2D.Double(x + thick / 2, y + thick / 2, d - thick, d - thick, start + drawn, sweep + (Math.abs(sweep) > 3 ? 1.2 : 0), Arc2D.OPEN));
            drawn += sweep;
        }
        g.setColor(AppColors.TEXT_DARK);
        g.setFont(AppColors.serif(java.awt.Font.BOLD, d * 0.2f));
        String t = String.format(Locale.US, "%,.0f", total * e);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(t, x + (d - fm.stringWidth(t)) / 2, y + d / 2 + fm.getAscent() / 3);
        g.setFont(AppColors.FONT_SMALL);
        g.setColor(AppColors.TEXT_MUTED);
        fm = g.getFontMetrics();
        g.drawString(centerLabel, x + (d - fm.stringWidth(centerLabel)) / 2, y + d / 2 + fm.getAscent() / 3 + 18);

        // legend
        int lx = x + d + 20, rowH = Math.max(16, Math.min(24, (h - 10) / Math.max(1, values.size())));
        int ly = Math.max(10, (h - rowH * values.size()) / 2);
        for (int i = 0; i < values.size(); i++) {
            int yy = ly + i * rowH;
            g.setColor(PALETTE[i % PALETTE.length]);
            g.fill(new Ellipse2D.Float(lx, yy + 4, 11, 11));
            g.setColor(AppColors.TEXT_DARK);
            g.setFont(AppColors.sans(500, 12.5f));
            fm = g.getFontMetrics();
            String lab = labels.get(i);
            int maxW = w - lx - 56;
            while (lab.length() > 1 && fm.stringWidth(lab) > maxW) lab = lab.substring(0, lab.length() - 1);
            if (!lab.equals(labels.get(i))) lab += "…";
            g.drawString(lab, lx + 18, yy + 14);
            g.setColor(AppColors.TEXT_MUTED);
            String pct = String.format(Locale.US, "%.0f%%", 100.0 * values.get(i) / total);
            g.drawString(pct, w - 6 - fm.stringWidth(pct), yy + 14);
        }
    }
}
