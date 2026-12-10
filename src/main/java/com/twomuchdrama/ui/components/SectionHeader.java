package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SectionHeader extends JPanel {
    public SectionHeader(String title, String linkText, Runnable onLink) {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(UITheme.padding(18, 0, 10, 0));
        add(UITheme.label(title, UITheme.FONT_SUBTITLE, UITheme.OFF_WHITE), BorderLayout.WEST);
        if (linkText != null && onLink != null) {
            JLabel link = UITheme.label(linkText + "  →", UITheme.FONT_SMALL, UITheme.DUSTY_PINK);
            link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            link.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { onLink.run(); }
                @Override public void mouseEntered(MouseEvent e) { link.setForeground(UITheme.OFF_WHITE); }
                @Override public void mouseExited(MouseEvent e) { link.setForeground(UITheme.DUSTY_PINK); }
            });
            add(link, BorderLayout.EAST);
        }
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
    }

    public SectionHeader(String title) {
        this(title, null, null);
    }
}
