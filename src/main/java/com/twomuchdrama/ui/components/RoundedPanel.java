package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Paint;

public class RoundedPanel extends JPanel {
    private int radius;
    private Color borderColor;
    private Color gradientEnd;

    public RoundedPanel() {
        this(UITheme.SURFACE, UITheme.RADIUS);
    }

    public RoundedPanel(Color background, int radius) {
        this.radius = radius;
        setBackground(background);
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout, Color background, int radius) {
        this(background, radius);
        setLayout(layout);
    }

    public void setRadius(int radius) {
        this.radius = radius;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setGradientEnd(Color gradientEnd) {
        this.gradientEnd = gradientEnd;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        Paint paint = gradientEnd == null ? getBackground()
                : new java.awt.GradientPaint(0, 0, getBackground(), getWidth(), getHeight(), gradientEnd);
        g2.setPaint(paint);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
