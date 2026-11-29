package com.bas.ui.components;

import com.bas.config.AppColors;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Animated horizontal bar list (used for top sellers and the stock watchlist). */
public class HBarChartPanel extends AnimatedChart {

    private final List<String> labels = new ArrayList<>();
    private final List<Double> values = new ArrayList<>();
    private final List<Color> colors = new ArrayList<>();
    private String valueSuffix = "";
    private double fixedMax = -1;

    public void setValueSuffix(String s) {
        this.valueSuffix = s;
    }

    public void setFixedMax(double max) {
        this.fixedMax = max;
    }

    public void setData(List<String> labels, List<Double> values, List<Color> colors) {
        this.labels.clear();
        this.values.clear();
        this.colors.clear();
        this.labels.addAll(labels);
        this.values.addAll(values);
        if (colors != null) this.colors.addAll(colors);
        replay();
    }

    @Override
    protected void paintChart(Graphics2D g, int w, int h) {
        int n = values.size();
        if (n == 0) {
            g.setFont(AppColors.FONT_BODY);
            g.setColor(AppColors.TEXT_MUTED);
            g.drawString("Nothing to show yet", 10, h / 2);
            return;
        }
        double max = fixedMax > 0 ? fixedMax : 1;
        if (fixedMax <= 0) for (double v : values) max = Math.max(max, v);
        int rowH = Math.min(52, h / n);
        int y0 = Math.max(0, (h - rowH * n) / 2);
        float e = eased();
        for (int i = 0; i < n; i++) {
            int y = y0 + i * rowH;
            g.setFont(AppColors.sans(500, 13f));
            g.setColor(AppColors.TEXT_DARK);
            FontMetrics fm = g.getFontMetrics();
            String lab = labels.get(i);
            int maxLab = w - 20;
            while (lab.length() > 1 && fm.stringWidth(lab) > maxLab) lab = lab.substring(0, lab.length() - 1);
            if (!lab.equals(labels.get(i))) lab += "…";
            g.drawString(lab, 2, y + 15);

            int barY = y + 22, barH = 11, trackW = w - 80;
            g.setColor(new Color(0, 0, 0, 16));
            g.fill(new RoundRectangle2D.Float(2, barY, trackW, barH, barH, barH));
            Color c = i < colors.size() ? colors.get(i) : AppColors.BEIGE_ACCENT;
            float len = (float) (trackW * Math.min(1.0, values.get(i) / max) * e);
            if (len > 1) {
                g.setPaint(new GradientPaint(2, 0, c.brighter(), 2 + len, 0, c));
                g.fill(new RoundRectangle2D.Float(2, barY, len, barH, barH, barH));
            }
            g.setFont(AppColors.sans(700, 13f));
            g.setColor(AppColors.TEXT_DARK);
            String val = String.format(Locale.US, "%,.0f", values.get(i) * e) + valueSuffix;
            g.drawString(val, trackW + 12, barY + 10);
        }
    }
}
