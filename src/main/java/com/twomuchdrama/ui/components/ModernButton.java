package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernButton extends JButton {
    public enum Style { PRIMARY, SECONDARY, GHOST, DANGER, OUTLINE }

    private Style style;
    private boolean hover;
    private boolean pressed;
    private boolean highlighted;
    private Color accent;
    private int radius = 14;

    public ModernButton(String text) {
        this(text, Style.PRIMARY);
    }

    public ModernButton(String text, Style style) {
        super(text);
        this.style = style;
        setFont(UITheme.font(Font.BOLD, 13f));
        setForeground(UITheme.OFF_WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRolloverEnabled(true);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }

    public void setStyle(Style style) {
        this.style = style;
        repaint();
    }

    public void setHighlighted(boolean highlighted) {
        this.highlighted = highlighted;
        repaint();
    }

    public void setAccent(Color accent) {
        this.accent = accent;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(UITheme.fit(getFont(), getText()));
        int w = fm.stringWidth(getText()) + 36;
        return new Dimension(Math.max(w, 44), 40);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        int w = getWidth(), h = getHeight();
        boolean enabled = isEnabled();
        Color text = UITheme.OFF_WHITE;

        switch (style) {
            case PRIMARY -> {
                Color a = pressed ? UITheme.BURGUNDY : hover ? UITheme.WINE_BRIGHT : UITheme.WINE;
                Color b = pressed ? UITheme.WINE : hover ? new Color(0xC8506D) : UITheme.WINE_BRIGHT;
                g2.setPaint(new GradientPaint(0, 0, a, w, h, b));
                g2.fillRoundRect(0, 0, w, h, radius, radius);
            }
            case DANGER -> {
                g2.setColor(pressed ? new Color(0x9E3243) : hover ? new Color(0xC94358) : new Color(0x7A2333));
                g2.fillRoundRect(0, 0, w, h, radius, radius);
            }
            case SECONDARY -> {
                Color base = highlighted ? (accent != null ? blend(accent, UITheme.SURFACE, 0.35f) : UITheme.WINE)
                        : UITheme.SURFACE_LIGHT;
                g2.setColor(pressed ? UITheme.SURFACE : hover ? brighten(base) : base);
                g2.fillRoundRect(0, 0, w, h, radius, radius);
                if (highlighted) {
                    g2.setColor(accent != null ? accent : UITheme.DUSTY_PINK);
                    g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
                }
            }
            case OUTLINE -> {
                if (hover) {
                    g2.setColor(new Color(UITheme.WINE.getRed(), UITheme.WINE.getGreen(), UITheme.WINE.getBlue(), 70));
                    g2.fillRoundRect(0, 0, w, h, radius, radius);
                }
                g2.setColor(hover ? UITheme.DUSTY_PINK : UITheme.BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
                text = hover ? UITheme.OFF_WHITE : UITheme.DUSTY_PINK;
            }
            case GHOST -> {
                if (hover || highlighted) {
                    g2.setColor(UITheme.SURFACE_LIGHT);
                    g2.fillRoundRect(0, 0, w, h, radius, radius);
                }
                text = hover ? UITheme.OFF_WHITE : UITheme.TEXT_MUTED;
            }
        }

        Font f = UITheme.fit(getFont(), getText());
        g2.setFont(f);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(enabled ? (getForeground() != UITheme.OFF_WHITE ? getForeground() : text) : UITheme.TEXT_DIM);
        int tx = (w - fm.stringWidth(getText())) / 2;
        int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), tx, ty);

        if (!enabled) {
            g2.setColor(new Color(0, 0, 0, 90));
            g2.fillRoundRect(0, 0, w, h, radius, radius);
        }
        g2.dispose();
    }

    private static Color brighten(Color c) {
        return new Color(Math.min(255, c.getRed() + 18), Math.min(255, c.getGreen() + 14), Math.min(255, c.getBlue() + 16));
    }

    public static Color blend(Color a, Color b, float ratio) {
        float r = Math.max(0, Math.min(1, ratio));
        return new Color(
                (int) (a.getRed() * r + b.getRed() * (1 - r)),
                (int) (a.getGreen() * r + b.getGreen() * (1 - r)),
                (int) (a.getBlue() * r + b.getBlue() * (1 - r)));
    }
}
