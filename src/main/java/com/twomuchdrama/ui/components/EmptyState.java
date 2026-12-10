package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Font;

public class EmptyState extends JPanel {
    public EmptyState(String symbol, String title, String subtitle, String actionText, Runnable action) {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(UITheme.padding(40, 20, 40, 20));

        JLabel icon = UITheme.label(symbol, UITheme.font(Font.PLAIN, 44f), UITheme.WINE_BRIGHT);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(icon);
        add(Box.createVerticalStrut(10));
        JLabel t = UITheme.label(title, UITheme.FONT_SUBTITLE, UITheme.OFF_WHITE);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(t);
        add(Box.createVerticalStrut(6));
        JLabel s = UITheme.label(subtitle, UITheme.FONT_BODY, UITheme.TEXT_MUTED);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(s);
        if (actionText != null && action != null) {
            add(Box.createVerticalStrut(18));
            ModernButton b = new ModernButton(actionText);
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.addActionListener(e -> action.run());
            add(b);
        }
    }

    public EmptyState(String symbol, String title, String subtitle) {
        this(symbol, title, subtitle, null, null);
    }
}
