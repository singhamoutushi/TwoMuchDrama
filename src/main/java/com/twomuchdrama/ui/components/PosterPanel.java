package com.twomuchdrama.ui.components;

import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.util.PosterResolver;
import com.twomuchdrama.util.PosterStore;
import com.twomuchdrama.util.UITheme;

import javax.swing.JComponent;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class PosterPanel extends JComponent {
    private static final Color[][] PALETTES = {
            {new Color(0x5C1A2B), new Color(0xB03A57)},
            {new Color(0x2A1720), new Color(0x8E2A43)},
            {new Color(0x3B1E35), new Color(0xC2738A)},
            {new Color(0x1E1418), new Color(0x6B3446)},
            {new Color(0x41202A), new Color(0xD9A5B3)},
            {new Color(0x2B1B2E), new Color(0x7A3B5C)},
            {new Color(0x4A1626), new Color(0xE0897A)},
            {new Color(0x1F1A24), new Color(0x5E4B6E)},
    };

    private Entertainment content;
    private int radius = 16;
    private boolean showText = true;
    private java.awt.Component repaintTarget;

    public PosterPanel(Entertainment content, int width, int height) {
        this.content = content;
        setPreferredSize(new Dimension(width, height));
        setMinimumSize(new Dimension(width / 2, height / 2));
        setOpaque(false);
    }

    public void setContent(Entertainment content) {
        this.content = content;
        repaint();
    }

    public void setRadius(int radius) {
        this.radius = radius;
    }

    public void setShowText(boolean showText) {
        this.showText = showText;
    }

    public void setRepaintTarget(java.awt.Component target) {
        this.repaintTarget = target;
    }

    private BufferedImage currentImage() {
        if (content == null) return null;
        BufferedImage local = PosterStore.load(content.getPosterPath());
        if (local != null) return local;
        String url = content.getPosterUrl() != null ? content.getPosterUrl() : PosterResolver.linkFor(content);
        if (url == null) return null;
        java.awt.Component target = repaintTarget != null ? repaintTarget : this;
        return PosterStore.request(url, target::repaint);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UITheme.smooth(g);
        int w = getWidth(), h = getHeight();
        Shape clip = new RoundRectangle2D.Float(0, 0, w, h, radius, radius);
        g2.setClip(clip);

        BufferedImage img = currentImage();
        if (img != null) {
            double scale = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
            int iw = (int) (img.getWidth() * scale), ih = (int) (img.getHeight() * scale);
            g2.drawImage(img, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
            paintVignette(g2, w, h);
        } else {
            paintPlaceholder(g2, w, h);
        }

        if (content != null && w >= 70) {
            paintBadge(g2, content.getContentType());
        }
        g2.setClip(null);
        g2.setColor(new Color(255, 255, 255, 25));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, radius, radius));
        g2.dispose();
    }

    private void paintPlaceholder(Graphics2D g2, int w, int h) {
        String title = content == null ? "?" : content.getTitle();
        Color[] pal = PALETTES[Math.abs(title.hashCode()) % PALETTES.length];
        g2.setPaint(new GradientPaint(0, 0, pal[0], w, h, pal[1]));
        g2.fillRect(0, 0, w, h);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(Math.max(1f, w / 60f)));
        g2.drawOval(-w / 3, h / 3, w, w);
        g2.drawOval(w / 2, -w / 4, w * 2 / 3, w * 2 / 3);
        g2.setComposite(AlphaComposite.SrcOver);
        paintVignette(g2, w, h);

        if (!showText || content == null) return;

        String initial = title.substring(0, 1).toUpperCase();
        Font big = UITheme.fit(UITheme.FONT_HERO.deriveFont(Font.BOLD, Math.max(18f, w * 0.42f)), initial);
        g2.setFont(big);
        g2.setColor(new Color(255, 255, 255, 60));
        FontMetrics bfm = g2.getFontMetrics();
        g2.drawString(initial, (w - bfm.stringWidth(initial)) / 2, (int) (h * 0.42) + bfm.getAscent() / 3);

        if (w < 80) return;

        Font tf = UITheme.fit(UITheme.font(Font.BOLD, Math.max(11f, w / 11f)), title);
        g2.setFont(tf);
        g2.setColor(UITheme.OFF_WHITE);
        FontMetrics fm = g2.getFontMetrics();
        List<String> lines = wrap(title, fm, w - 20, 3);
        int y = h - 18 - (lines.size() - 1) * fm.getHeight();
        String korean = content.getKoreanTitle();
        boolean showKorean = korean != null && !korean.isBlank() && h > 150;
        if (showKorean) y -= fm.getHeight() - 2;
        for (String line : lines) {
            g2.drawString(line, 10, y);
            y += fm.getHeight();
        }
        if (showKorean) {
            Font kf = UITheme.fit(UITheme.font(Font.PLAIN, Math.max(10f, w / 15f)), korean);
            g2.setFont(kf);
            g2.setColor(UITheme.DUSTY_PINK);
            String k = ellipsize(korean, g2.getFontMetrics(), w - 20);
            g2.drawString(k, 10, y - 2);
        }
    }

    private static void paintVignette(Graphics2D g2, int w, int h) {
        g2.setPaint(new GradientPaint(0, h * 0.5f, new Color(0, 0, 0, 0), 0, h, new Color(0, 0, 0, 160)));
        g2.fillRect(0, 0, w, h);
    }

    private void paintBadge(Graphics2D g2, ContentType type) {
        String text = type.getDisplayName().toUpperCase();
        g2.setFont(UITheme.font(Font.BOLD, 9.5f));
        FontMetrics fm = g2.getFontMetrics();
        int bw = fm.stringWidth(text) + 12, bh = 18;
        g2.setColor(new Color(13, 10, 11, 190));
        g2.fillRoundRect(8, 8, bw, bh, 9, 9);
        g2.setColor(type == ContentType.DRAMA ? UITheme.DUSTY_PINK : UITheme.GOLD);
        g2.drawString(text, 14, 8 + (bh - fm.getHeight()) / 2 + fm.getAscent());
    }

    static List<String> wrap(String text, FontMetrics fm, int width, int maxLines) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(candidate) <= width || line.length() == 0) {
                line = new StringBuilder(candidate);
            } else {
                lines.add(line.toString());
                line = new StringBuilder(word);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        if (lines.size() > maxLines) {
            List<String> cut = new ArrayList<>(lines.subList(0, maxLines));
            cut.set(maxLines - 1, ellipsize(cut.get(maxLines - 1) + "…", fm, width));
            return cut;
        }
        for (int i = 0; i < lines.size(); i++) lines.set(i, ellipsize(lines.get(i), fm, width));
        return lines;
    }

    static String ellipsize(String s, FontMetrics fm, int width) {
        if (fm.stringWidth(s) <= width) return s;
        String t = s;
        while (t.length() > 1 && fm.stringWidth(t + "…") > width) t = t.substring(0, t.length() - 1);
        return t + "…";
    }
}
