package com.twomuchdrama.ui;

import com.twomuchdrama.Main;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

public abstract class AuthFrame extends JFrame {
    private final JPanel brandPanel;

    protected AuthFrame(String title) {
        super(title + " · " + Main.APP_NAME);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(createAppIcon());
        setMinimumSize(new Dimension(760, 640));
        setSize(1080, 720);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(UITheme.BACKGROUND);
        setContentPane(root);

        brandPanel = new BrandPanel();
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = 0.48;
        root.add(brandPanel, c);

        JPanel formHolder = new JPanel(new GridBagLayout());
        formHolder.setBackground(UITheme.BACKGROUND);
        formHolder.setBorder(UITheme.padding(24));
        RoundedPanel card = new RoundedPanel(new BorderLayout(), UITheme.CHARCOAL, 26);
        card.setBorderColor(UITheme.BORDER);
        card.setBorder(UITheme.padding(34, 38, 30, 38));
        card.add(buildForm(), BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(430, card.getPreferredSize().height));
        formHolder.add(card);
        c.weightx = 0.52;
        root.add(formHolder, c);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                brandPanel.setVisible(getWidth() > 900);
            }
        });
    }

    protected abstract JComponent buildForm();

    protected static JLabel fieldLabel(String text) {
        JLabel l = UITheme.label(text, UITheme.FONT_TINY, UITheme.TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(UITheme.padding(12, 2, 6, 0));
        return l;
    }

    protected static <T extends JComponent> T full(T comp) {
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, comp.getPreferredSize().height));
        return comp;
    }

    protected static JLabel errorLabel() {
        JLabel l = UITheme.label(" ", UITheme.FONT_SMALL, UITheme.DANGER);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(UITheme.padding(10, 2, 0, 0));
        return l;
    }

    protected static JPanel linkRow(String prompt, String linkText, Runnable action) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(UITheme.label(prompt + " ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        JLabel link = UITheme.label(linkText, UITheme.font(Font.BOLD, 12f), UITheme.DUSTY_PINK);
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { action.run(); }
            @Override public void mouseEntered(MouseEvent e) { link.setForeground(UITheme.OFF_WHITE); }
            @Override public void mouseExited(MouseEvent e) { link.setForeground(UITheme.DUSTY_PINK); }
        });
        row.add(link);
        row.add(Box.createHorizontalGlue());
        return row;
    }

    public static Image createAppIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = UITheme.smooth(img.getGraphics());
        g2.setPaint(new GradientPaint(0, 0, UITheme.WINE_BRIGHT, 64, 64, UITheme.BURGUNDY));
        g2.fillRoundRect(0, 0, 64, 64, 18, 18);
        g2.setColor(UITheme.OFF_WHITE);
        g2.setFont(new Font(Font.SERIF, Font.BOLD | Font.ITALIC, 30));
        g2.drawString("TM", 9, 42);
        g2.setColor(UITheme.DUSTY_PINK);
        g2.fillOval(46, 12, 8, 8);
        g2.dispose();
        return img;
    }

    private static final class BrandPanel extends JPanel {
        BrandPanel() {
            setLayout(new BorderLayout());
            setBorder(UITheme.padding(56, 56, 48, 48));
            setPreferredSize(new Dimension(460, 600));

            JPanel top = new JPanel();
            top.setOpaque(false);
            top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
            JLabel logo = UITheme.label("TwoMuchDrama", UITheme.FONT_LOGO.deriveFont(38f), UITheme.OFF_WHITE);
            top.add(logo);
            top.add(Box.createVerticalStrut(10));
            top.add(UITheme.label(Main.TAGLINE, UITheme.font(Font.ITALIC, 17f), UITheme.DUSTY_PINK));
            add(top, BorderLayout.NORTH);

            JPanel bullets = new JPanel();
            bullets.setOpaque(false);
            bullets.setLayout(new BoxLayout(bullets, BoxLayout.Y_AXIS));
            String[][] features = {
                    {"▶", "Track every K-Drama episode by episode"},
                    {"★", "Rate and review your favourite K-Movies"},
                    {"♥", "Build your personal collection of favourites"},
                    {"?", "Can't decide? Let us pick what to watch next"},
            };
            for (String[] f : features) {
                JPanel row = new JPanel(new BorderLayout(14, 0));
                row.setOpaque(false);
                row.setBorder(UITheme.padding(8, 0, 8, 0));
                JLabel icon = UITheme.label(f[0], UITheme.font(Font.BOLD, 16f), UITheme.OFF_WHITE);
                icon.setPreferredSize(new Dimension(24, 24));
                row.add(icon, BorderLayout.WEST);
                row.add(UITheme.label(f[1], UITheme.FONT_BODY, new Color(0xF0DCE1)), BorderLayout.CENTER);
                bullets.add(row);
            }
            add(bullets, BorderLayout.SOUTH);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = UITheme.smooth(g);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x2A0E17), w, h, UITheme.WINE));
            g2.fillRect(0, 0, w, h);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f));
            g2.setColor(UITheme.DUSTY_PINK);
            g2.fillOval(w - 260, h / 2 - 220, 420, 420);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.10f));
            g2.fillOval(-160, h - 260, 360, 360);

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f));
            g2.rotate(Math.toRadians(-14), w / 2.0, h / 2.0);
            int stripY = h / 2 - 50;
            g2.setColor(UITheme.BLACK);
            g2.fillRect(-100, stripY, w + 200, 100);
            g2.setColor(UITheme.OFF_WHITE);
            for (int x = -100; x < w + 100; x += 28) {
                g2.fillRoundRect(x, stripY + 8, 14, 10, 3, 3);
                g2.fillRoundRect(x, stripY + 82, 14, 10, 3, 3);
            }
            g2.setStroke(new BasicStroke(2f));
            for (int x = -100; x < w + 100; x += 120) {
                g2.drawRect(x + 8, stripY + 26, 100, 48);
            }
            g2.dispose();
        }
    }

    protected static JComponent divider() {
        JPanel p = new JPanel();
        p.setBackground(UITheme.BORDER);
        p.setBorder(BorderFactory.createEmptyBorder());
        p.setPreferredSize(new Dimension(1, 1));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }
}
