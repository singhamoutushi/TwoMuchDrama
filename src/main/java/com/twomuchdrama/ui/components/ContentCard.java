package com.twomuchdrama.ui.components;

import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ContentCard extends RoundedPanel {
    public static final int POSTER_W = 168;
    public static final int POSTER_H = 240;

    public ContentCard(Entertainment content, WatchlistEntry entry, Runnable onClick) {
        super(new BorderLayout(), UITheme.SURFACE, 18);
        setBorder(UITheme.padding(8, 8, 12, 8));
        setPreferredSize(new Dimension(POSTER_W + 16, POSTER_H + 104));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(content.getDisplayTitle(true));

        PosterPanel poster = new PosterPanel(content, POSTER_W, POSTER_H);
        add(poster, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(UITheme.padding(10, 4, 0, 4));

        JLabel title = UITheme.label(content.getTitle(), UITheme.FONT_BOLD, UITheme.OFF_WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setMaximumSize(new Dimension(POSTER_W, 20));
        info.add(title);

        JLabel meta = UITheme.label(content.getReleaseYear() + " · " + content.getGenre(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        meta.setMaximumSize(new Dimension(POSTER_W, 18));
        info.add(meta);
        info.add(Box.createVerticalStrut(8));

        if (entry == null) {
            JLabel add = UITheme.label("+  Add to watchlist", UITheme.FONT_TINY, UITheme.DUSTY_PINK);
            add.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(add);
        } else if (entry.isEpisodeTrackable() && entry.getStatus() == WatchStatus.WATCHING) {
            ModernProgressBar bar = new ModernProgressBar(6);
            bar.setValue(entry.getProgressPercent());
            bar.setAlignmentX(Component.LEFT_ALIGNMENT);
            bar.setMaximumSize(new Dimension(POSTER_W, 8));
            info.add(bar);
            info.add(Box.createVerticalStrut(5));
            JLabel progress = UITheme.label(entry.getProgressLabel() + "  ·  " + entry.getProgressPercent() + "%",
                    UITheme.FONT_TINY, UITheme.TEXT_MUTED);
            progress.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(progress);
        } else {
            StatusPill pill = new StatusPill(entry.getStatus(), true);
            pill.setAlignmentX(Component.LEFT_ALIGNMENT);
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.add(pill, BorderLayout.WEST);
            String extra = (entry.isFavorite() ? "♥ " : "") + (entry.getRating() != null ? "★ " + entry.getRatingValue() : "");
            if (!extra.isBlank()) row.add(UITheme.label(extra.trim(), UITheme.FONT_TINY, UITheme.GOLD), BorderLayout.EAST);
            row.setMaximumSize(new Dimension(POSTER_W, 26));
            info.add(row);
        }
        add(info, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { setBackground(UITheme.SURFACE_HOVER); setBorderColor(UITheme.WINE); }
            @Override public void mouseExited(MouseEvent e) { setBackground(UITheme.SURFACE); setBorderColor(null); }
            @Override public void mouseClicked(MouseEvent e) { if (onClick != null) onClick.run(); }
        });
    }

    public ContentCard(WatchlistEntry entry, Runnable onClick) {
        this(entry.getContent(), entry, onClick);
    }
}
