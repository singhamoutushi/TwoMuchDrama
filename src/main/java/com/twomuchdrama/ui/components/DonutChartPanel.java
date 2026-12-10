package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.Map;

public class DonutChartPanel extends JComponent {
    private final Map<String, Integer> values = new LinkedHashMap<>();
    private final Map<String, Color> colors = new LinkedHashMap<>();
    private String centerLabel = "titles";

    public DonutChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(420, 230));
    }

    public void setData(Map<String, Integer> data, Map<String, Color> palette, String centerLabel) {
        values.clear();
        values.putAll(data);
        colors.clear();
        colors.putAll(palette);
        this.centerLabel = centerLabel;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        int total = values.values().stream().mapToInt(Integer::intValue).sum();
        int size = Math.min(getHeight() - 20, 190);
        int x = 10, y = (getHeight() - size) / 2;
        float stroke = size * 0.16f;

        g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        double inset = stroke / 2.0;
        if (total == 0) {
            g2.setColor(UITheme.SURFACE_HOVER);
            g2.draw(new Arc2D.Double(x + inset, y + inset, size - stroke, size - stroke, 0, 360, Arc2D.OPEN));
        } else {
            double start = 90;
            for (Map.Entry<String, Integer> e : values.entrySet()) {
                if (e.getValue() == 0) continue;
                double extent = -360.0 * e.getValue() / total;
                g2.setColor(colors.getOrDefault(e.getKey(), UITheme.DUSTY_PINK));
                g2.draw(new Arc2D.Double(x + inset, y + inset, size - stroke, size - stroke, start, extent, Arc2D.OPEN));
                start += extent;
            }
        }

        g2.setFont(UITheme.FONT_STAT);
        FontMetrics fm = g2.getFontMetrics();
        String t = String.valueOf(total);
        g2.setColor(UITheme.OFF_WHITE);
        g2.drawString(t, x + (size - fm.stringWidth(t)) / 2, y + size / 2 + fm.getAscent() / 2 - 8);
        g2.setFont(UITheme.FONT_SMALL);
        FontMetrics sm = g2.getFontMetrics();
        g2.setColor(UITheme.TEXT_MUTED);
        g2.drawString(centerLabel, x + (size - sm.stringWidth(centerLabel)) / 2, y + size / 2 + 22);

        int lx = x + size + 28;
        int ly = y + 12;
        int row = Math.max(24, (size - 12) / Math.max(1, values.size()));
        for (Map.Entry<String, Integer> e : values.entrySet()) {
            g2.setColor(colors.getOrDefault(e.getKey(), UITheme.DUSTY_PINK));
            g2.fillRoundRect(lx, ly, 12, 12, 4, 4);
            g2.setFont(UITheme.fit(UITheme.FONT_BODY, e.getKey()));
            g2.setColor(UITheme.OFF_WHITE);
            g2.drawString(e.getKey(), lx + 22, ly + 11);
            String v = e.getValue() + (total > 0 ? "  (" + Math.round(e.getValue() * 100.0 / total) + "%)" : "");
            g2.setFont(UITheme.font(Font.BOLD, 13f));
            g2.setColor(UITheme.TEXT_MUTED);
            int vx = Math.max(lx + 190, getWidth() - g2.getFontMetrics().stringWidth(v) - 10);
            g2.drawString(v, Math.min(vx, lx + 190), ly + 11);
            ly += row;
        }
        g2.dispose();
    }
}
