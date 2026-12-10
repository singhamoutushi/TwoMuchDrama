package com.twomuchdrama.ui;

import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.exception.ValidationException;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.EpisodeTrackable;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.service.WatchlistService;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.ModernProgressBar;
import com.twomuchdrama.ui.components.ModernTextField;
import com.twomuchdrama.ui.components.PosterPanel;
import com.twomuchdrama.ui.components.RatingSelector;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.ui.components.StatusPill;
import com.twomuchdrama.ui.components.WrapLayout;
import com.twomuchdrama.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;

public class ContentDetailsDialog extends JDialog {
    private final DashboardFrame app;
    private final WatchlistService service;
    private Entertainment content;
    private WatchlistEntry entry;

    private final JPanel leftColumn = new JPanel();
    private final BaseScrollable rightColumn = new BaseScrollable();
    private JScrollPane rightScroll;

    public ContentDetailsDialog(DashboardFrame app, Entertainment content) {
        super(app, content.getTitle(), true);
        this.app = app;
        this.service = app.getWatchlistService();
        this.content = content;

        JPanel root = new JPanel(new BorderLayout(28, 0));
        root.setBackground(UITheme.CHARCOAL);
        root.setBorder(UITheme.padding(26, 28, 22, 22));
        leftColumn.setOpaque(false);
        leftColumn.setLayout(new BoxLayout(leftColumn, BoxLayout.Y_AXIS));
        root.add(leftColumn, BorderLayout.WEST);
        rightColumn.setLayout(new BoxLayout(rightColumn, BoxLayout.Y_AXIS));
        rightColumn.setBackground(UITheme.CHARCOAL);
        rightScroll = UITheme.scroll(rightColumn);
        rightScroll.getViewport().setBackground(UITheme.CHARCOAL);
        root.add(rightScroll, BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        refresh();
        loadOnlineDetails();
        setSize(1020, 760);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(app);
    }

    private boolean loadingDetails;

    private void loadOnlineDetails() {
        if (!com.twomuchdrama.catalog.CatalogDetailsService.needsDetails(content)) return;
        loadingDetails = true;
        refresh();
        new javax.swing.SwingWorker<Entertainment, Void>() {
            @Override
            protected Entertainment doInBackground() throws Exception {
                return new com.twomuchdrama.catalog.CatalogDetailsService().ensureDetails(content);
            }

            @Override
            protected void done() {
                loadingDetails = false;
                try {
                    content = get();
                    app.markCatalogDirty();
                    app.reload();
                } catch (Exception ex) {
                }
                if (isDisplayable()) refresh();
            }
        }.execute();
    }

    private void refresh() {
        entry = app.findEntry(content.getId()).orElse(null);
        if (entry != null) content = entry.getContent();
        setTitle(content.getTitle());
        int scrollPos = rightScroll.getVerticalScrollBar().getValue();
        buildLeft();
        buildRight();
        revalidate();
        repaint();
        SwingUtilities.invokeLater(() -> rightScroll.getVerticalScrollBar().setValue(scrollPos));
    }

    private void apply(Action action) {
        try {
            action.run();
            app.reload();
            refresh();
        } catch (ValidationException ex) {
            Dialogs.error(this, "Please check", ex.getMessage());
        } catch (DataAccessException ex) {
            Dialogs.error(this, "Database error", ex.getMessage());
        }
    }

    @FunctionalInterface
    private interface Action {
        void run() throws ValidationException;
    }

    private void buildLeft() {
        leftColumn.removeAll();
        PosterPanel poster = new PosterPanel(content, 250, 360);
        poster.setRadius(20);
        poster.setAlignmentX(Component.LEFT_ALIGNMENT);
        poster.setMaximumSize(new Dimension(250, 360));
        leftColumn.add(poster);
        leftColumn.add(Box.createVerticalStrut(16));

        if (entry == null) {
            ModernButton add = wide(new ModernButton("＋  Add to Watchlist"));
            add.addActionListener(e -> apply(() -> service.addCatalogTitle(content, WatchStatus.PLAN_TO_WATCH)));
            leftColumn.add(add);
            leftColumn.add(Box.createVerticalStrut(8));
            JLabel hint = UITheme.label("<html><body style='width:230px'>Adds it as Plan to Watch. "
                    + "You can also pick a status on the right.</body></html>", UITheme.FONT_SMALL, UITheme.TEXT_DIM);
            hint.setAlignmentX(Component.LEFT_ALIGNMENT);
            leftColumn.add(hint);
        } else {
            ModernButton fav = wide(new ModernButton(entry.isFavorite() ? "♥  In Favorites" : "♡  Add to Favorites",
                    ModernButton.Style.SECONDARY));
            fav.setHighlighted(entry.isFavorite());
            fav.setAccent(UITheme.WINE_BRIGHT);
            fav.setToolTipText(entry.isFavorite() ? "Click to remove from Favorites" : "Add to your Favorites collection");
            fav.addActionListener(e -> apply(() -> service.toggleFavorite(entry)));
            leftColumn.add(fav);
            leftColumn.add(Box.createVerticalStrut(8));
            ModernButton edit = wide(new ModernButton("✎  Edit", ModernButton.Style.OUTLINE));
            edit.addActionListener(e -> {
                app.openEditDialog(entry);
                refresh();
            });
            leftColumn.add(edit);
            leftColumn.add(Box.createVerticalStrut(8));
            ModernButton delete = wide(new ModernButton("Delete from Watchlist", ModernButton.Style.DANGER));
            delete.addActionListener(e -> {
                if (app.confirmAndDelete(this, entry)) dispose();
            });
            leftColumn.add(delete);
            leftColumn.add(Box.createVerticalStrut(14));
            leftColumn.add(left(UITheme.label("Added " + entry.getFormattedDateAdded(), UITheme.FONT_SMALL, UITheme.TEXT_DIM)));
        }
        leftColumn.add(Box.createVerticalGlue());
    }

    private static ModernButton wide(ModernButton b) {
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(250, 42));
        b.setPreferredSize(new Dimension(250, 42));
        return b;
    }

    private void buildRight() {
        rightColumn.removeAll();

        String origin = !content.isCatalogTitle() ? "Added by you"
                : Entertainment.SOURCE_TVMAZE.equals(content.getSource()) ? "Catalogue · TVMaze"
                : Entertainment.SOURCE_WIKIPEDIA.equals(content.getSource()) ? "Catalogue · Wikipedia"
                : "Catalogue title";
        if (loadingDetails) origin += " · loading details…";
        rightColumn.add(left(UITheme.label(content.getContentType().getDisplayName().toUpperCase() + "   ·   " + origin.toUpperCase(),
                UITheme.FONT_TINY, content.getContentType().name().equals("DRAMA") ? UITheme.DUSTY_PINK : UITheme.GOLD)));
        rightColumn.add(Box.createVerticalStrut(6));
        rightColumn.add(left(UITheme.label(content.getTitle(), UITheme.FONT_HERO, UITheme.OFF_WHITE)));
        if (!content.getKoreanTitle().isBlank()) {
            rightColumn.add(left(UITheme.label(content.getKoreanTitle(), UITheme.font(Font.PLAIN, 20f), UITheme.DUSTY_PINK)));
        }
        if (!content.getEnglishTitle().equalsIgnoreCase(content.getTitle())) {
            rightColumn.add(Box.createVerticalStrut(2));
            rightColumn.add(left(UITheme.label("English title: " + content.getEnglishTitle(), UITheme.FONT_BODY, UITheme.TEXT_MUTED)));
        }
        rightColumn.add(Box.createVerticalStrut(14));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chips.setOpaque(false);
        chips.add(chip(content.getGenre()));
        chips.add(chip(String.valueOf(content.getReleaseYear())));
        chips.add(chip(content.getLengthLabel()));
        if (entry != null) chips.add(new StatusPill(entry.getStatus()));
        if (entry != null && entry.getRating() != null) chips.add(chip("★ " + entry.getRatingValue() + "/10"));
        rightColumn.add(left(chips));
        rightColumn.add(Box.createVerticalStrut(16));

        rightColumn.add(left(sectionTitle("Synopsis")));
        String desc = !content.getDescription().isBlank() ? content.getDescription()
                : loadingDetails ? "Loading the synopsis…" : "No description yet.";
        rightColumn.add(left(paragraph(desc)));

        rightColumn.add(left(sectionTitle(entry == null ? "Add to your watchlist as…" : "Watching Status")));
        rightColumn.add(left(statusButtons()));

        rightColumn.add(left(sectionTitle("Episode Tracking")));
        rightColumn.add(left(episodeSection()));

        rightColumn.add(left(sectionTitle("Your Rating")));
        rightColumn.add(left(ratingSection()));

        rightColumn.add(left(sectionTitle("Your Review")));
        rightColumn.add(left(reviewSection()));
        rightColumn.add(Box.createVerticalStrut(10));
        rightColumn.add(Box.createVerticalGlue());
    }

    private JComponent statusButtons() {
        JPanel row = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        row.setOpaque(false);
        for (WatchStatus s : WatchStatus.values()) {
            ModernButton b = new ModernButton(s.getSymbol() + "  " + s.getDisplayName(), ModernButton.Style.SECONDARY);
            b.setAccent(s.getColor());
            b.setHighlighted(entry != null && entry.getStatus() == s);
            b.addActionListener(e -> {
                if (entry == null) {
                    apply(() -> service.addCatalogTitle(content, s));
                } else if (entry.getStatus() != s) {
                    apply(() -> service.changeStatus(entry, s));
                }
            });
            row.add(b);
        }
        return row;
    }

    private JComponent episodeSection() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10), UITheme.SURFACE, 18);
        card.setBorder(UITheme.padding(16, 18, 16, 18));

        if (!(content instanceof EpisodeTrackable drama)) {
            card.add(UITheme.label("Runtime " + content.getLengthLabel() + "  ·  Episode tracking is not used for K-Movies.",
                    UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.CENTER);
            return limit(card);
        }
        if (!content.isLengthKnown()) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            row.setOpaque(false);
            row.add(UITheme.label(loadingDetails ? "Loading the episode list…"
                    : "The episode count isn't available yet (no internet connection?).", UITheme.FONT_BODY, UITheme.TEXT_MUTED));
            if (!loadingDetails) {
                ModernButton retry = new ModernButton("↻  Retry", ModernButton.Style.OUTLINE);
                retry.addActionListener(e -> loadOnlineDetails());
                row.add(retry);
            }
            card.add(row, BorderLayout.CENTER);
            return limit(card);
        }
        if (entry == null) {
            card.add(UITheme.label(drama.getTotalEpisodes() + " episodes  ·  Add this drama to your watchlist to track episodes.",
                    UITheme.FONT_BODY, UITheme.TEXT_MUTED), BorderLayout.CENTER);
            return limit(card);
        }

        int watched = entry.getWatchedEpisodes();
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UITheme.label(drama.getProgressLabel(watched), UITheme.font(Font.BOLD, 22f), UITheme.OFF_WHITE), BorderLayout.WEST);
        top.add(UITheme.label(drama.getProgressPercent(watched) + "% complete  ·  " + drama.getRemainingEpisodes(watched)
                + " remaining", UITheme.FONT_BOLD, UITheme.DUSTY_PINK), BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        ModernProgressBar bar = new ModernProgressBar(10);
        bar.setValue(drama.getProgressPercent(watched));
        card.add(bar, BorderLayout.CENTER);

        JPanel controls = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        ModernButton minus = new ModernButton("−", ModernButton.Style.SECONDARY);
        minus.setPreferredSize(new Dimension(48, 40));
        minus.setToolTipText("One episode less");
        minus.setEnabled(watched > 0);
        minus.addActionListener(e -> changeEpisodes(watched - 1));
        ModernButton plus = new ModernButton("＋", ModernButton.Style.SECONDARY);
        plus.setPreferredSize(new Dimension(48, 40));
        plus.setToolTipText("Watched the next episode");
        plus.setEnabled(watched < drama.getTotalEpisodes());
        plus.addActionListener(e -> changeEpisodes(watched + 1));
        ModernTextField setField = new ModernTextField("Ep.", 4);
        setField.setText(String.valueOf(watched));
        ModernButton set = new ModernButton("Set", ModernButton.Style.OUTLINE);
        Runnable doSet = () -> {
            try {
                int v = Integer.parseInt(setField.getText().trim());
                if (v < 0 || v > drama.getTotalEpisodes()) throw new NumberFormatException();
                changeEpisodes(v);
            } catch (NumberFormatException ex) {
                Dialogs.error(this, "Invalid episode number", "Enter a number between 0 and " + drama.getTotalEpisodes() + ".");
            }
        };
        set.addActionListener(e -> doSet.run());
        setField.addActionListener(e -> doSet.run());
        ModernButton complete = new ModernButton("✓  Mark as Completed");
        complete.setEnabled(entry.canMarkCompleted());
        complete.setToolTipText(entry.getStatus() == WatchStatus.COMPLETED ? "Already completed"
                : "Available when all episodes are watched");
        complete.addActionListener(e -> apply(() -> service.changeStatus(entry, WatchStatus.COMPLETED)));
        controls.add(minus);
        controls.add(plus);
        controls.add(Box.createHorizontalStrut(10));
        controls.add(UITheme.label("Watched up to", UITheme.FONT_SMALL, UITheme.TEXT_MUTED));
        controls.add(setField);
        controls.add(set);
        controls.add(Box.createHorizontalStrut(10));
        controls.add(complete);
        card.add(controls, BorderLayout.SOUTH);
        return limit(card);
    }

    private void changeEpisodes(int value) {
        try {
            boolean finished = service.setWatchedEpisodes(entry, value);
            if (finished && Dialogs.confirm(this, "All episodes watched!",
                    "You've watched every episode of \"" + content.getTitle() + "\". Mark it as Completed?",
                    "Mark Completed", false)) {
                service.changeStatus(entry, WatchStatus.COMPLETED);
            }
            app.reload();
            refresh();
        } catch (DataAccessException ex) {
            Dialogs.error(this, "Database error", ex.getMessage());
        }
    }

    private JComponent ratingSection() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(16, 0), UITheme.SURFACE, 18);
        card.setBorder(UITheme.padding(14, 18, 14, 18));
        RatingSelector selector = new RatingSelector(entry == null ? 0 : entry.getRatingValue());
        selector.setEnabled(entry != null);
        selector.setOnChange(v -> apply(() -> {
            if (v == 0) service.removeRating(entry);
            else service.saveRating(entry, v);
        }));
        card.add(selector, BorderLayout.WEST);
        String hint = entry == null ? "Add to your watchlist to rate." : "Click a star to rate · click it again to clear";
        card.add(UITheme.label(hint, UITheme.FONT_SMALL, UITheme.TEXT_DIM), BorderLayout.EAST);
        return limit(card);
    }

    private JComponent reviewSection() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);
        JTextArea area = new JTextArea(5, 30);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(UITheme.SURFACE);
        area.setForeground(UITheme.OFF_WHITE);
        area.setCaretColor(UITheme.DUSTY_PINK);
        area.setBorder(UITheme.padding(12));
        String existing = entry != null && entry.getReview() != null ? entry.getReview().getText() : "";
        area.setText(existing);
        area.setFont(UITheme.fit(UITheme.FONT_BODY, existing));
        area.setEditable(entry != null);
        if (entry == null) area.setText("Add this title to your watchlist to write a review.");
        if (entry == null) area.setForeground(UITheme.TEXT_DIM);

        RoundedPanel areaCard = new RoundedPanel(new BorderLayout(), UITheme.SURFACE, 16);
        areaCard.setBorderColor(UITheme.BORDER);
        JScrollPane sp = UITheme.scroll(area);
        sp.getViewport().setBackground(UITheme.SURFACE);
        sp.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        sp.setOpaque(false);
        areaCard.add(sp);
        areaCard.setPreferredSize(new Dimension(400, 130));
        wrap.add(areaCard, BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        ModernButton save = new ModernButton(existing.isEmpty() ? "Save Review" : "Update Review");
        save.setEnabled(entry != null);
        save.addActionListener(e -> apply(() -> service.saveReview(entry, area.getText())));
        ModernButton delete = new ModernButton("Delete Review", ModernButton.Style.GHOST);
        delete.setEnabled(entry != null && entry.getReview() != null);
        delete.addActionListener(e -> {
            if (Dialogs.confirm(this, "Delete review?", "Your review will be permanently deleted.", "Delete", true)) {
                apply(() -> service.deleteReview(entry));
            }
        });
        buttons.add(save);
        buttons.add(delete);
        actions.add(buttons, BorderLayout.WEST);
        if (entry != null && entry.getReview() != null) {
            actions.add(UITheme.label("Last edited " + entry.getReview().getFormattedDate(), UITheme.FONT_SMALL, UITheme.TEXT_DIM),
                    BorderLayout.EAST);
        }
        wrap.add(actions, BorderLayout.SOUTH);
        return limit(wrap);
    }

    private static JComponent limit(JComponent c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    private static JLabel sectionTitle(String text) {
        JLabel l = UITheme.label(text, UITheme.FONT_SUBTITLE, UITheme.OFF_WHITE);
        l.setBorder(UITheme.padding(20, 0, 10, 0));
        return l;
    }

    private static JComponent paragraph(String text) {
        JTextArea a = new JTextArea(text);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setEditable(false);
        a.setFocusable(false);
        ((javax.swing.text.DefaultCaret) a.getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        a.setOpaque(false);
        a.setForeground(new Color(0xE6DBDF));
        a.setFont(UITheme.fit(UITheme.font(Font.PLAIN, 14.5f), text));
        a.setBorder(BorderFactory.createEmptyBorder());
        return a;
    }

    private static JComponent chip(String text) {
        JLabel l = UITheme.label(text, UITheme.font(Font.BOLD, 12f), UITheme.OFF_WHITE);
        RoundedPanel p = new RoundedPanel(new BorderLayout(), UITheme.SURFACE_LIGHT, 22);
        p.setBorder(UITheme.padding(4, 12, 4, 12));
        p.add(l);
        return p;
    }

    private static <T extends JComponent> T left(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private static final class BaseScrollable extends BasePage.ScrollablePanel {
        BaseScrollable() {
            super(null);
        }
    }
}
