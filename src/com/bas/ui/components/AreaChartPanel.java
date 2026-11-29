package com.bas.ui.components;

import com.bas.config.AppColors;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Smooth animated area/line chart with hover tooltip. */
public class AreaChartPanel extends AnimatedChart {

    private List<String> labels = new ArrayList<>();
    private List<Double> values = new ArrayList<>();
    private int hoverIdx = -1;
    private final String prefix;

    public AreaChartPanel(String valuePrefix) {
        this.prefix = valuePrefix == null ? "" : valuePrefix;
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (values.size() < 2) return;
                int left = 52, right = 18;
                double step = (getWidth() - left - right) / (double) (values.size() - 1);
                int idx = (int) Math.round((e.getX() - left) / step);
                idx = Math.max(0, Math.min(values.size() - 1, idx));
                if (idx != hoverIdx) {
                    hoverIdx = idx;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverIdx = -1;
                repaint();
            }
        };
        addMouseMotionListener(ma);
        addMouseListener(ma);
    }

    public void setData(List<String> labels, List<Double> values) {
        this.labels = labels;
        this.values = values;
        hoverIdx = -1;
        replay();
    }

    private static String compact(double v) {
        if (v >= 100000) return String.format(Locale.US, "%.1fL", v / 100000);
        if (v >= 1000) return String.format(Locale.US, "%.0fk", v / 1000);
        return String.format(Locale.US, "%.0f", v);
    }

    @Override
    protected void paintChart(Graphics2D g, int w, int h) {
        int left = 52, right = 18, top = 14, bottom = 34;
        int cw = w - left - right, ch = h - top - bottom;
        if (values.size() < 2 || cw <= 0 || ch <= 0) {
            g.setFont(AppColors.FONT_BODY);
            g.setColor(AppColors.TEXT_MUTED);
            g.drawString("No sales data yet", w / 2 - 50, h / 2);
            return;
        }
        double max = 0;
        for (double v : values) max = Math.max(max, v);
        double niceMax = niceCeil(max);

        // grid + y labels
        g.setFont(AppColors.FONT_SMALL);
        FontMetrics fm = g.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int y = top + ch - (int) (ch * i / 4.0);
            g.setColor(new Color(0, 0, 0, i == 0 ? 36 : 14));
            g.drawLine(left, y, left + cw, y);
            g.setColor(AppColors.TEXT_MUTED);
            String lab = compact(niceMax * i / 4.0);
            g.drawString(lab, left - 10 - fm.stringWidth(lab), y + fm.getAscent() / 2 - 1);
        }

        int n = values.size();
        double[] px = new double[n], py = new double[n];
        float e = eased();
        for (int i = 0; i < n; i++) {
            px[i] = left + cw * i / (double) (n - 1);
            double frac = niceMax == 0 ? 0 : values.get(i) / niceMax;
            py[i] = top + ch - ch * frac * e;
        }

        // x labels (thin out)
        int every = Math.max(1, (int) Math.ceil(n / 7.0));
        g.setColor(AppColors.TEXT_MUTED);
        for (int i = 0; i < n; i += every) {
            String lab = labels.get(i);
            g.drawString(lab, (float) (px[i] - fm.stringWidth(lab) / 2.0), top + ch + 22);
        }

        // smooth path (Catmull-Rom → bezier)
        Path2D line = new Path2D.Double();
        line.moveTo(px[0], py[0]);
        for (int i = 0; i < n - 1; i++) {
            double x0 = i > 0 ? px[i - 1] : px[i], y0 = i > 0 ? py[i - 1] : py[i];
            double x1 = px[i], y1 = py[i], x2 = px[i + 1], y2 = py[i + 1];
            double x3 = i + 2 < n ? px[i + 2] : x2, y3 = i + 2 < n ? py[i + 2] : y2;
            line.curveTo(x1 + (x2 - x0) / 6, y1 + (y2 - y0) / 6, x2 - (x3 - x1) / 6, y2 - (y3 - y1) / 6, x2, y2);
        }
        Path2D area = new Path2D.Double(line);
        area.lineTo(px[n - 1], top + ch);
        area.lineTo(px[0], top + ch);
        area.closePath();
        g.setPaint(new GradientPaint(0, top, new Color(197, 148, 88, 120), 0, top + ch, new Color(197, 148, 88, 8)));
        g.fill(area);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(AppColors.BEIGE_PRIMARY);
        g.draw(line);

        for (int i = 0; i < n; i++) {
            boolean hv = i == hoverIdx;
            double r = hv ? 6 : 3.4;
            Shape dot = new Ellipse2D.Double(px[i] - r, py[i] - r, r * 2, r * 2);
            g.setColor(Color.WHITE);
            g.fill(dot);
            g.setStroke(new BasicStroke(hv ? 3f : 2f));
            g.setColor(hv ? AppColors.BEIGE_ACCENT : AppColors.BEIGE_PRIMARY);
            g.draw(dot);
        }

        if (hoverIdx >= 0 && progress >= 1f) {
            g.setColor(new Color(122, 91, 66, 60));
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 4f}, 0f));
            g.drawLine((int) px[hoverIdx], top, (int) px[hoverIdx], top + ch);
            String t1 = labels.get(hoverIdx);
            String t2 = prefix + String.format(Locale.US, "%,.0f", values.get(hoverIdx));
            g.setFont(AppColors.FONT_SMALL_BOLD);
            FontMetrics f2 = g.getFontMetrics();
            int bw = Math.max(f2.stringWidth(t1), f2.stringWidth(t2)) + 22, bh = 44;
            int bx = (int) Math.min(w - bw - 4, Math.max(left, px[hoverIdx] - bw / 2.0));
            int by = (int) Math.max(2, py[hoverIdx] - bh - 14);
            g.setColor(AppColors.ESPRESSO_DARK);
            g.fill(new RoundRectangle2D.Float(bx, by, bw, bh, 12, 12));
            g.setColor(AppColors.BEIGE_GOLD);
            g.drawString(t1, bx + 11, by + 18);
            g.setColor(Color.WHITE);
            g.setFont(AppColors.sans(700, 14f));
            g.drawString(t2, bx + 11, by + 36);
        }
    }

    private static double niceCeil(double v) {
        if (v <= 0) return 1;
        double pow = Math.pow(10, Math.floor(Math.log10(v)));
        double f = v / pow;
        double nf = f <= 1 ? 1 : f <= 2 ? 2 : f <= 2.5 ? 2.5 : f <= 5 ? 5 : 10;
        return nf * pow;
    }
}
