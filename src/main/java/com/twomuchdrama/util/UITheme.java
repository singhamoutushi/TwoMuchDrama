package com.twomuchdrama.util;

import com.twomuchdrama.ui.components.ModernScrollBarUI;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class UITheme {
    public static final Color BLACK = new Color(0x0D0A0B);
    public static final Color BACKGROUND = new Color(0x141012);
    public static final Color CHARCOAL = new Color(0x1C1618);
    public static final Color SURFACE = new Color(0x241C1F);
    public static final Color SURFACE_LIGHT = new Color(0x2E2428);
    public static final Color SURFACE_HOVER = new Color(0x372B30);
    public static final Color BORDER = new Color(0x3D3036);
    public static final Color BURGUNDY = new Color(0x5C1A2B);
    public static final Color WINE = new Color(0x8E2A43);
    public static final Color WINE_BRIGHT = new Color(0xB03A57);
    public static final Color DUSTY_PINK = new Color(0xD9A5B3);
    public static final Color OFF_WHITE = new Color(0xF5EEE9);
    public static final Color TEXT_MUTED = new Color(0xB3A3A9);
    public static final Color TEXT_DIM = new Color(0x7D6D73);
    public static final Color GOLD = new Color(0xF2C46D);
    public static final Color SUCCESS = new Color(0x6FCF97);
    public static final Color DANGER = new Color(0xE0566B);

    private static final String FAMILY = pickFamily("Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Ubuntu", "Noto Sans", Font.SANS_SERIF);
    private static final String DISPLAY_FAMILY = pickFamily("Georgia", "Playfair Display", "DejaVu Serif", Font.SERIF);

    public static final Font FONT_BODY = new Font(FAMILY, Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font FONT_TINY = new Font(FAMILY, Font.BOLD, 11);
    public static final Font FONT_BOLD = new Font(FAMILY, Font.BOLD, 14);
    public static final Font FONT_SUBTITLE = new Font(FAMILY, Font.BOLD, 17);
    public static final Font FONT_TITLE = new Font(FAMILY, Font.BOLD, 24);
    public static final Font FONT_HERO = new Font(DISPLAY_FAMILY, Font.BOLD, 34);
    public static final Font FONT_LOGO = new Font(DISPLAY_FAMILY, Font.BOLD | Font.ITALIC, 26);
    public static final Font FONT_STAT = new Font(FAMILY, Font.BOLD, 30);

    public static final int RADIUS = 18;

    private UITheme() {
    }

    private static String pickFamily(String... candidates) {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String c : candidates) if (available.contains(c)) return c;
        return candidates[candidates.length - 1];
    }

    public static Font font(int style, float size) {
        return FONT_BODY.deriveFont(style, size);
    }

    public static Font fit(Font font, String text) {
        if (text == null || font.canDisplayUpTo(text) == -1) return font;
        return new Font(Font.DIALOG, font.getStyle(), font.getSize());
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(fit(font, text));
        l.setForeground(color);
        return l;
    }

    public static void install() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DarkMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        put("Panel.background", BACKGROUND);
        put("OptionPane.background", CHARCOAL);
        put("OptionPane.messageForeground", OFF_WHITE);
        put("Label.foreground", OFF_WHITE);
        put("Button.background", SURFACE_LIGHT);
        put("Button.foreground", OFF_WHITE);
        put("Button.select", WINE);
        put("Button.focus", new Color(0, 0, 0, 0));
        put("TextField.background", SURFACE);
        put("TextField.foreground", OFF_WHITE);
        put("TextField.caretForeground", DUSTY_PINK);
        put("TextField.selectionBackground", WINE);
        put("TextField.selectionForeground", OFF_WHITE);
        put("PasswordField.background", SURFACE);
        put("PasswordField.foreground", OFF_WHITE);
        put("PasswordField.caretForeground", DUSTY_PINK);
        put("TextArea.background", SURFACE);
        put("TextArea.foreground", OFF_WHITE);
        put("TextArea.caretForeground", DUSTY_PINK);
        put("TextArea.selectionBackground", WINE);
        put("ComboBox.background", SURFACE);
        put("ComboBox.foreground", OFF_WHITE);
        put("ComboBox.selectionBackground", WINE);
        put("ComboBox.selectionForeground", OFF_WHITE);
        put("List.background", SURFACE);
        put("List.foreground", OFF_WHITE);
        put("List.selectionBackground", WINE);
        put("List.selectionForeground", OFF_WHITE);
        put("PopupMenu.background", SURFACE);
        put("MenuItem.background", SURFACE);
        put("MenuItem.foreground", OFF_WHITE);
        put("MenuItem.selectionBackground", WINE);
        put("MenuItem.selectionForeground", OFF_WHITE);
        put("ToolTip.background", SURFACE_LIGHT);
        put("ToolTip.foreground", OFF_WHITE);
        put("Spinner.background", SURFACE);
        put("FormattedTextField.background", SURFACE);
        put("FormattedTextField.foreground", OFF_WHITE);
        put("ScrollPane.background", BACKGROUND);
        put("Viewport.background", BACKGROUND);
        put("Table.background", CHARCOAL);
        put("Table.foreground", OFF_WHITE);
        put("CheckBox.background", CHARCOAL);
        put("CheckBox.foreground", OFF_WHITE);
        put("ProgressBar.foreground", WINE);
        put("ProgressBar.background", SURFACE_LIGHT);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(BORDER));
        UIManager.put("OptionPane.messageFont", new FontUIResource(FONT_BODY));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(FONT_BOLD));
        UIManager.put("ToolTip.font", new FontUIResource(FONT_SMALL));
    }

    private static void put(String key, Color color) {
        UIManager.put(key, new ColorUIResource(color));
    }

    private static final class DarkMetalTheme extends DefaultMetalTheme {
        private final FontUIResource control = new FontUIResource(FONT_BODY);
        private final FontUIResource small = new FontUIResource(FONT_SMALL);

        @Override public String getName() { return "TwoMuchDrama Dark"; }
        @Override protected ColorUIResource getPrimary1() { return new ColorUIResource(DUSTY_PINK); }
        @Override protected ColorUIResource getPrimary2() { return new ColorUIResource(WINE); }
        @Override protected ColorUIResource getPrimary3() { return new ColorUIResource(BURGUNDY); }
        @Override protected ColorUIResource getSecondary1() { return new ColorUIResource(BORDER); }
        @Override protected ColorUIResource getSecondary2() { return new ColorUIResource(SURFACE_HOVER); }
        @Override protected ColorUIResource getSecondary3() { return new ColorUIResource(CHARCOAL); }
        @Override protected ColorUIResource getBlack() { return new ColorUIResource(OFF_WHITE); }
        @Override protected ColorUIResource getWhite() { return new ColorUIResource(SURFACE); }
        @Override public ColorUIResource getMenuSelectedBackground() { return new ColorUIResource(WINE); }
        @Override public ColorUIResource getFocusColor() { return new ColorUIResource(WINE_BRIGHT); }
        @Override public FontUIResource getControlTextFont() { return control; }
        @Override public FontUIResource getSystemTextFont() { return control; }
        @Override public FontUIResource getUserTextFont() { return control; }
        @Override public FontUIResource getMenuTextFont() { return control; }
        @Override public FontUIResource getWindowTitleFont() { return control; }
        @Override public FontUIResource getSubTextFont() { return small; }
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        return g2;
    }

    public static GradientPaint brandGradient(int width, int height) {
        return new GradientPaint(0, 0, BURGUNDY, width, height, WINE);
    }

    public static Border padding(int all) {
        return BorderFactory.createEmptyBorder(all, all, all, all);
    }

    public static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    public static JScrollPane scroll(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setViewportBorder(null);
        sp.getViewport().setBackground(view.isOpaque() ? view.getBackground() : BACKGROUND);
        sp.setBackground(BACKGROUND);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.getHorizontalScrollBar().setUnitIncrement(18);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        return sp;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(56);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(CHARCOAL);
        table.setForeground(OFF_WHITE);
        table.setSelectionBackground(new Color(0x4A2030));
        table.setSelectionForeground(OFF_WHITE);
        table.setFont(FONT_BODY);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(false);
        table.setFocusable(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBackground(SURFACE);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, value, false, false, row, col);
                l.setText(value == null ? "" : value.toString().toUpperCase());
                l.setFont(FONT_TINY);
                l.setForeground(TEXT_MUTED);
                l.setBackground(SURFACE);
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(padding(0, 14, 0, 8));
                return l;
            }
        });
    }
}
