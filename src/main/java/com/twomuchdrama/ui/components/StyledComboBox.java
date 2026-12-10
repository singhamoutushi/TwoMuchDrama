package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Path2D;

public class StyledComboBox<E> extends JComboBox<E> {
    public StyledComboBox(E[] items) {
        super(items);
        setUI(new UI());
        setFont(UITheme.FONT_BODY);
        setForeground(UITheme.OFF_WHITE);
        setBackground(UITheme.SURFACE);
        setOpaque(false);
        setBorder(UITheme.padding(0, 8, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMaximumRowCount(12);
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, sel, focus);
                String text = value == null ? "" : value.toString();
                l.setFont(UITheme.fit(UITheme.FONT_BODY, text));
                l.setBorder(UITheme.padding(8, 10, 8, 10));
                l.setBackground(sel ? UITheme.WINE : UITheme.SURFACE);
                l.setForeground(UITheme.OFF_WHITE);
                if (index == -1) {
                    l.setOpaque(false);
                    l.setBorder(UITheme.padding(0, 6, 0, 0));
                }
                return l;
            }
        });
    }

    @SuppressWarnings("unchecked")
    public E getSelected() {
        return (E) getSelectedItem();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 30, 42);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        g2.setColor(isEnabled() ? UITheme.SURFACE : UITheme.CHARCOAL);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.setColor(isPopupVisible() || hasFocus() ? UITheme.WINE_BRIGHT : UITheme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }

    private static final class UI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = UITheme.smooth(g);
                    int cx = getWidth() / 2 - 4, cy = getHeight() / 2;
                    Path2D p = new Path2D.Double();
                    p.moveTo(cx - 4, cy - 2);
                    p.lineTo(cx, cy + 2);
                    p.lineTo(cx + 4, cy - 2);
                    g2.setStroke(new java.awt.BasicStroke(1.8f));
                    g2.setColor(UITheme.DUSTY_PINK);
                    g2.draw(p);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
            popup.getList().setBackground(UITheme.SURFACE);
            popup.getList().setSelectionBackground(UITheme.WINE);
            JComponent scroller = (JComponent) popup.getComponent(0);
            if (scroller instanceof javax.swing.JScrollPane sp) {
                sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
                sp.setBorder(BorderFactory.createEmptyBorder());
            }
            return popup;
        }
    }
}
