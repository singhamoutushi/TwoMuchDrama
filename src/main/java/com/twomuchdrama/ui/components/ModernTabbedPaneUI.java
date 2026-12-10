package com.twomuchdrama.ui.components;

import com.twomuchdrama.util.UITheme;

import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;

public class ModernTabbedPaneUI extends BasicTabbedPaneUI {
    @Override
    protected void installDefaults() {
        super.installDefaults();
        tabInsets = new Insets(10, 16, 12, 16);
        selectedTabPadInsets = new Insets(0, 0, 0, 0);
        contentBorderInsets = new Insets(12, 0, 0, 0);
        tabAreaInsets = new Insets(0, 0, 0, 0);
    }

    @Override
    protected int calculateTabHeight(int placement, int index, int fontHeight) {
        return 44;
    }

    @Override
    protected int calculateTabWidth(int placement, int index, FontMetrics metrics) {
        return super.calculateTabWidth(placement, index, metrics) + 6;
    }

    @Override
    protected void paintTabBackground(Graphics g, int placement, int index, int x, int y, int w, int h, boolean selected) {
        if (getRolloverTab() == index && !selected) {
            Graphics2D g2 = UITheme.smooth(g);
            g2.setColor(UITheme.SURFACE);
            g2.fillRoundRect(x + 2, y + 4, w - 4, h - 8, 12, 12);
            g2.dispose();
        }
    }

    @Override
    protected void paintTabBorder(Graphics g, int placement, int index, int x, int y, int w, int h, boolean selected) {
        if (selected) {
            Graphics2D g2 = UITheme.smooth(g);
            g2.setColor(UITheme.WINE_BRIGHT);
            g2.fillRoundRect(x + 10, y + h - 3, w - 20, 3, 3, 3);
            g2.dispose();
        }
    }

    @Override
    protected void paintText(Graphics g, int placement, Font font, FontMetrics metrics, int index,
                             String title, Rectangle textRect, boolean selected) {
        Graphics2D g2 = UITheme.smooth(g);
        Font f = UITheme.fit(UITheme.font(selected ? Font.BOLD : Font.PLAIN, 13.5f), title);
        g2.setFont(f);
        g2.setColor(selected ? UITheme.OFF_WHITE : UITheme.TEXT_MUTED);
        FontMetrics fm = g2.getFontMetrics();
        int x = textRect.x + (textRect.width - fm.stringWidth(title)) / 2;
        g2.drawString(title, x, textRect.y + fm.getAscent());
        g2.dispose();
    }

    @Override
    protected void paintFocusIndicator(Graphics g, int placement, Rectangle[] rects, int index,
                                       Rectangle iconRect, Rectangle textRect, boolean selected) {
    }

    @Override
    protected void paintContentBorder(Graphics g, int placement, int selectedIndex) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(UITheme.BORDER);
        int y = calculateTabAreaHeight(placement, runCount, maxTabHeight);
        g2.fillRect(0, y - 1, tabPane.getWidth(), 1);
        g2.dispose();
    }
}
