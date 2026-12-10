package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SidebarButton extends JButton {
    private final String symbol;
    private boolean selectedItem;
    private boolean hover;

    public SidebarButton(String symbol, String text) {
        super(text);
        this.symbol = symbol;
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setHorizontalAlignment(LEFT);
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    public void setSelectedItem(boolean selected) {
        this.selectedItem = selected;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(208, 44);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, 44);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        int w = getWidth(), h = getHeight();
        if (selectedItem) {
            g2.setPaint(new GradientPaint(0, 0, new Color(0x8E2A43), w, 0, new Color(0x5C1A2B, false)));
            g2.fillRoundRect(0, 2, w, h - 4, 14, 14);
        } else if (hover) {
            g2.setColor(UITheme.SURFACE);
            g2.fillRoundRect(0, 2, w, h - 4, 14, 14);
        }
        Color fg = selectedItem ? UITheme.OFF_WHITE : hover ? UITheme.OFF_WHITE : UITheme.TEXT_MUTED;

        g2.setFont(UITheme.fit(UITheme.font(Font.BOLD, 15f), symbol));
        FontMetrics sfm = g2.getFontMetrics();
        g2.setColor(selectedItem ? UITheme.OFF_WHITE : UITheme.DUSTY_PINK);
        int symbolX = 16 + (22 - sfm.stringWidth(symbol)) / 2;
        g2.drawString(symbol, symbolX, (h - sfm.getHeight()) / 2 + sfm.getAscent());

        g2.setFont(UITheme.font(selectedItem ? Font.BOLD : Font.PLAIN, 14f));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(fg);
        g2.drawString(getText(), 50, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
