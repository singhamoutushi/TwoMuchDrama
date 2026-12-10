package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JProgressBar;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class ModernProgressBar extends JProgressBar {
    private Color fillStart = UITheme.WINE;
    private Color fillEnd = UITheme.DUSTY_PINK;
    private final int thickness;

    public ModernProgressBar(int thickness) {
        super(0, 100);
        this.thickness = thickness;
        setOpaque(false);
        setBorderPainted(false);
        setStringPainted(false);
    }

    public void setColors(Color start, Color end) {
        this.fillStart = start;
        this.fillEnd = end;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(super.getPreferredSize().width, thickness);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        int w = getWidth();
        int h = Math.min(getHeight(), thickness);
        int y = (getHeight() - h) / 2;
        g2.setColor(UITheme.SURFACE_HOVER);
        g2.fillRoundRect(0, y, w, h, h, h);
        double pct = (getValue() - getMinimum()) / (double) Math.max(1, getMaximum() - getMinimum());
        int fw = (int) Math.round(w * pct);
        if (fw > 0) {
            g2.setPaint(new GradientPaint(0, 0, fillStart, Math.max(1, w), 0, fillEnd));
            g2.fillRoundRect(0, y, Math.max(fw, h), h, h, h);
        }
        g2.dispose();
    }
}
