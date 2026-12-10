package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.function.IntConsumer;

public class RatingSelector extends JComponent {
    private static final int STAR = 20;
    private static final int GAP = 4;

    private int value;
    private int hoverValue;
    private IntConsumer onChange;

    public RatingSelector(int initialValue) {
        this.value = initialValue;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Click a star to rate 1–10. Click the same star again to clear.");
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { hoverValue = starAt(e.getX()); repaint(); }
            @Override public void mouseExited(MouseEvent e) { hoverValue = 0; repaint(); }
            @Override public void mouseClicked(MouseEvent e) {
                if (!isEnabled()) return;
                int v = starAt(e.getX());
                if (v == 0) return;
                setValue(v == getValue() ? 0 : v);
                if (onChange != null) onChange.accept(getValue());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private int starAt(int x) {
        int i = x / (STAR + GAP) + 1;
        return (i >= 1 && i <= 10) ? i : 0;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = Math.max(0, Math.min(10, value));
        repaint();
    }

    public void setOnChange(IntConsumer onChange) {
        this.onChange = onChange;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(10 * (STAR + GAP) + 64, STAR + 8);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        int shown = hoverValue > 0 && isEnabled() ? hoverValue : value;
        int y = (getHeight() - STAR) / 2;
        for (int i = 1; i <= 10; i++) {
            int x = (i - 1) * (STAR + GAP);
            Path2D star = star(x + STAR / 2.0, y + STAR / 2.0, STAR / 2.0, STAR / 4.4);
            if (i <= shown) {
                g2.setColor(hoverValue > 0 ? UITheme.DUSTY_PINK : UITheme.GOLD);
                g2.fill(star);
            } else {
                g2.setColor(UITheme.SURFACE_HOVER);
                g2.fill(star);
            }
        }
        String label = shown == 0 ? "Not rated" : shown + " / 10";
        g2.setFont(UITheme.font(Font.BOLD, 13f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(shown == 0 ? UITheme.TEXT_DIM : UITheme.OFF_WHITE);
        g2.drawString(label, 10 * (STAR + GAP) + 6, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        if (!isEnabled()) {
            g2.setColor(new Color(0, 0, 0, 100));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.dispose();
    }

    static Path2D star(double cx, double cy, double outer, double inner) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI / 5 * i - Math.PI / 2;
            double r = i % 2 == 0 ? outer : inner;
            double px = cx + Math.cos(angle) * r, py = cy + Math.sin(angle) * r;
            if (i == 0) p.moveTo(px, py);
            else p.lineTo(px, py);
        }
        p.closePath();
        return p;
    }
}
