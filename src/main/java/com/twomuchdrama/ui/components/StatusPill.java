package com.twomuchdrama.ui.components;

import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.util.UITheme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class StatusPill extends JComponent {
    private WatchStatus status;
    private boolean compact;
    private final Font font = UITheme.font(Font.BOLD, 11.5f);

    public StatusPill(WatchStatus status) {
        this.status = status;
        setOpaque(false);
    }

    public StatusPill(WatchStatus status, boolean compact) {
        this(status);
        this.compact = compact;
    }

    public void setStatus(WatchStatus status) {
        this.status = status;
        revalidate();
        repaint();
    }

    private String text() {
        if (status == null) return "";
        return compact ? status.getDisplayName() : status.getSymbol() + "  " + status.getDisplayName();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(UITheme.fit(font, text()));
        return new Dimension(fm.stringWidth(text()) + 20, 24);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (status == null) return;
        Graphics2D g2 = UITheme.smooth(g);
        Dimension pref = getPreferredSize();
        int w = Math.min(getWidth(), pref.width), h = Math.min(getHeight(), pref.height);
        int y0 = (getHeight() - h) / 2;
        Color c = status.getColor();
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 45));
        g2.fillRoundRect(0, y0, w, h, h, h);
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 120));
        g2.drawRoundRect(0, y0, w - 1, h - 1, h, h);
        g2.setFont(UITheme.fit(font, text()));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(c);
        g2.drawString(text(), 10, y0 + (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
