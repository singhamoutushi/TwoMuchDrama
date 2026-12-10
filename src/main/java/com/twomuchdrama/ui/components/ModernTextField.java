package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.JTextField;
import javax.swing.text.JTextComponent;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class ModernTextField extends JTextField {
    private String placeholder;

    public ModernTextField(String placeholder) {
        this.placeholder = placeholder;
        setup(this);
    }

    public ModernTextField(String placeholder, int columns) {
        this(placeholder);
        setColumns(columns);
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    static void setup(JTextComponent c) {
        c.setOpaque(false);
        c.setFont(UITheme.FONT_BODY);
        c.setForeground(UITheme.OFF_WHITE);
        c.setCaretColor(UITheme.DUSTY_PINK);
        c.setSelectionColor(UITheme.WINE);
        c.setSelectedTextColor(UITheme.OFF_WHITE);
        c.setBorder(UITheme.padding(10, 14, 10, 14));
        c.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.repaint(); }
            @Override public void focusLost(FocusEvent e) { c.repaint(); }
        });
        if (!(c instanceof javax.swing.JPasswordField)) {
            c.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                private void refit() {
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        java.awt.Font f = UITheme.fit(UITheme.FONT_BODY, c.getText());
                        if (!f.equals(c.getFont())) c.setFont(f);
                    });
                }
                @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { refit(); }
                @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { refit(); }
                @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { }
            });
        }
    }

    static void paintBackground(JTextComponent c, Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        g2.setColor(c.isEnabled() && c.isEditable() ? UITheme.SURFACE : UITheme.CHARCOAL);
        g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 14, 14);
        g2.dispose();
    }

    static void paintOverlay(JTextComponent c, Graphics g, String placeholder) {
        Graphics2D g2 = UITheme.smooth(g);
        g2.setColor(c.hasFocus() ? UITheme.WINE_BRIGHT : UITheme.BORDER);
        g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 14, 14);
        if (placeholder != null && c.getDocument().getLength() == 0) {
            g2.setFont(UITheme.fit(c.getFont(), placeholder));
            g2.setColor(UITheme.TEXT_DIM);
            int y = (c.getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(placeholder, c.getInsets().left, y);
        }
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        paintBackground(this, g);
        super.paintComponent(g);
        paintOverlay(this, g, placeholder);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 42));
    }
}
