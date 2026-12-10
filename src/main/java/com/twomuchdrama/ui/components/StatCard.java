package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StatCard extends RoundedPanel {
    private final Color accent;
    private final JLabel valueLabel;

    public StatCard(String symbol, String value, String label, Color accent, Runnable onClick) {
        super(new BorderLayout(12, 0), UITheme.SURFACE, 18);
        this.accent = accent;
        setBorder(UITheme.padding(16, 18, 16, 16));
        setPreferredSize(new Dimension(200, 96));

        JLabel icon = new JLabel(symbol, JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = UITheme.smooth(g);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icon.setFont(UITheme.fit(UITheme.font(Font.BOLD, 18f), symbol));
        icon.setForeground(accent);
        icon.setPreferredSize(new Dimension(46, 46));
        JPanel iconWrap = new JPanel(new java.awt.GridBagLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(icon);
        add(iconWrap, BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        valueLabel = UITheme.label(value, UITheme.FONT_STAT.deriveFont(26f), UITheme.OFF_WHITE);
        text.add(valueLabel);
        text.add(UITheme.label(label, UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        add(text, BorderLayout.CENTER);

        if (onClick != null) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { setBorderColor(accent); }
                @Override public void mouseExited(MouseEvent e) { setBorderColor(null); }
                @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
            });
        }
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = UITheme.smooth(g);
        g2.setColor(accent);
        g2.fillRoundRect(0, 18, 4, getHeight() - 36, 4, 4);
        g2.dispose();
    }
}
