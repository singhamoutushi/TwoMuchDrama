package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;

public final class Dialogs {
    private Dialogs() {
    }

    public static void info(Component parent, String title, String message) {
        show(parent, "i", UITheme.DUSTY_PINK, title, message, "OK", null, false);
    }

    public static void success(Component parent, String title, String message) {
        show(parent, "✓", UITheme.SUCCESS, title, message, "Great", null, false);
    }

    public static void error(Component parent, String title, String message) {
        show(parent, "!", UITheme.DANGER, title, message, "OK", null, false);
    }

    public static void error(Component parent, String message) {
        error(parent, "Something went wrong", message);
    }

    public static boolean confirm(Component parent, String title, String message, String confirmText, boolean danger) {
        return show(parent, danger ? "!" : "?", danger ? UITheme.DANGER : UITheme.DUSTY_PINK,
                title, message, confirmText, "Cancel", danger);
    }

    private static boolean show(Component parent, String symbol, Color accent, String title, String message,
                                String okText, String cancelText, boolean danger) {
        Window owner = parent == null ? null : (parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent));
        JDialog dialog = new JDialog(owner, title, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        final boolean[] result = {false};

        RoundedPanel root = new RoundedPanel(new BorderLayout(16, 12), UITheme.CHARCOAL, 22);
        root.setBorderColor(UITheme.BORDER);
        root.setBorder(UITheme.padding(24, 24, 20, 24));

        JLabel icon = new JLabel(symbol, JLabel.CENTER) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = UITheme.smooth(g);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 45));
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icon.setFont(UITheme.fit(UITheme.font(Font.BOLD, 20f), symbol));
        icon.setForeground(accent);
        icon.setPreferredSize(new java.awt.Dimension(44, 44));
        JPanel iconWrap = new JPanel(new BorderLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(icon, BorderLayout.NORTH);
        root.add(iconWrap, BorderLayout.WEST);

        JPanel text = new JPanel(new BorderLayout(0, 8));
        text.setOpaque(false);
        text.add(UITheme.label(title, UITheme.FONT_SUBTITLE, UITheme.OFF_WHITE), BorderLayout.NORTH);
        JTextArea body = new JTextArea(message);
        body.setEditable(false);
        body.setFocusable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setOpaque(false);
        body.setFont(UITheme.fit(UITheme.FONT_BODY, message));
        body.setForeground(UITheme.TEXT_MUTED);
        body.setColumns(32);
        body.setBorder(BorderFactory.createEmptyBorder());
        text.add(body, BorderLayout.CENTER);
        root.add(text, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        if (cancelText != null) {
            ModernButton cancel = new ModernButton(cancelText, ModernButton.Style.GHOST);
            cancel.addActionListener(e -> dialog.dispose());
            buttons.add(cancel);
        }
        ModernButton ok = new ModernButton(okText, danger ? ModernButton.Style.DANGER : ModernButton.Style.PRIMARY);
        ok.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });
        buttons.add(ok);
        root.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setBackground(new Color(0, 0, 0, 0));
        JRootPane rp = dialog.getRootPane();
        rp.setDefaultButton(ok);
        rp.registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return result[0];
    }
}
