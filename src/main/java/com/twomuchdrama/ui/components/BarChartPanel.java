package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.LinkedHashMap;
import java.util.Map;

public class BarChartPanel extends JComponent {
    private final Map<String, Integer> values = new LinkedHashMap<>();
    private int maxBars = 8;
    private String emptyText = "No data yet";

    public BarChartPanel() {
        setOpaque(false);
    }

    public void setData(Map<String, Integer> data) {
        values.clear();
        values.putAll(data);
        revalidate();
        repaint();
    }

    public void setMaxBars(int maxBars) {
        this.maxBars = maxBars;
    }

    public void setEmptyText(String emptyText) {
        this.emptyText = emptyText;
    }

    @Override
    public Dimension getPreferredSize() {
        int rows = Math.max(1, Math.min(values.size(), maxBars));
        return new Dimension(380, rows * 34 + 10);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        if (values.isEmpty()) {
            g2.setFont(UITheme.FONT_BODY);
            g2.setColor(UITheme.TEXT_DIM);
            g2.drawString(emptyText, 4, 24);
            g2.dispose();
            return;
        }
        int max = values.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        int labelW = 130;
        int valueW = 36;
        int barMax = Math.max(40, getWidth() - labelW - valueW - 10);
        int y = 4;
        int i = 0;
        for (Map.Entry<String, Integer> e : values.entrySet()) {
            if (i++ >= maxBars) break;
            g2.setFont(UITheme.fit(UITheme.FONT_BODY, e.getKey()));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(UITheme.OFF_WHITE);
            g2.drawString(PosterPanel.ellipsize(e.getKey(), fm, labelW - 10), 0, y + 17);
            int bw = (int) Math.round(barMax * (e.getValue() / (double) max));
            g2.setColor(UITheme.SURFACE_HOVER);
            g2.fillRoundRect(labelW, y + 6, barMax, 14, 14, 14);
            g2.setPaint(new GradientPaint(labelW, 0, UITheme.WINE, labelW + barMax, 0, UITheme.DUSTY_PINK));
            g2.fillRoundRect(labelW, y + 6, Math.max(bw, 14), 14, 14, 14);
            g2.setFont(UITheme.font(Font.BOLD, 13f));
            g2.setColor(UITheme.TEXT_MUTED);
            g2.drawString(String.valueOf(e.getValue()), labelW + barMax + 10, y + 18);
            y += 34;
        }
        g2.dispose();
    }
}
