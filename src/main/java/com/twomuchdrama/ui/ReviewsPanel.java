package com.twomuchdrama.ui;

import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.EmptyState;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.PosterPanel;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.ui.components.SectionHeader;
import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ReviewsPanel extends BasePage {
    private final ScrollablePanel reviewsColumn = new ScrollablePanel(null);
    private final ScrollablePanel ratingsColumn = new ScrollablePanel(null);
    private final JLabel summary = UITheme.label(" ", UITheme.FONT_BODY, UITheme.TEXT_MUTED);

    public ReviewsPanel(DashboardFrame app) {
        super(app, new BorderLayout(20, 10));
        setBorder(UITheme.padding(4, 32, 24, 32));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(summary, BorderLayout.WEST);
        ModernButton write = new ModernButton("✎  Write a Review");
        write.addActionListener(e -> {
            if (app.getWatchlist().isEmpty()) {
                Dialogs.info(this, "Add a title first", "You can review any title that is in your watchlist.");
            } else {
                new ReviewEditorDialog(app, null).setVisible(true);
            }
        });
        top.add(write, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        reviewsColumn.setLayout(new BoxLayout(reviewsColumn, BoxLayout.Y_AXIS));
        add(UITheme.scroll(reviewsColumn), BorderLayout.CENTER);

        ratingsColumn.setLayout(new BoxLayout(ratingsColumn, BoxLayout.Y_AXIS));
        ratingsColumn.setBackground(UITheme.CHARCOAL);
        RoundedPanel ratingsCard = new RoundedPanel(new BorderLayout(), UITheme.CHARCOAL, 20);
        ratingsCard.setBorder(UITheme.padding(4, 18, 14, 10));
        ratingsCard.add(UITheme.scroll(ratingsColumn), BorderLayout.CENTER);
        ratingsCard.setPreferredSize(new Dimension(340, 0));
        add(ratingsCard, BorderLayout.EAST);
    }

    @Override
    public void refreshData() {
        List<WatchlistEntry> reviewed = app.getWatchlist().getReviewed();
        List<WatchlistEntry> rated = app.getWatchlist().getRated();
        double avg = rated.stream().mapToInt(WatchlistEntry::getRatingValue).average().orElse(0);
        summary.setText(reviewed.size() + " reviews  ·  " + rated.size() + " rated titles"
                + (rated.isEmpty() ? "" : String.format("  ·  average %.1f / 10", avg)));

        reviewsColumn.removeAll();
        reviewsColumn.add(left(new SectionHeader("My Reviews")));
        if (reviewed.isEmpty()) {
            reviewsColumn.add(left(new EmptyState("✎", "No reviews yet",
                    "Share your thoughts on a drama or movie you've watched.")));
        }
        for (WatchlistEntry e : reviewed) {
            reviewsColumn.add(left(reviewCard(e)));
            reviewsColumn.add(Box.createVerticalStrut(12));
        }
        reviewsColumn.add(Box.createVerticalGlue());

        ratingsColumn.removeAll();
        ratingsColumn.add(left(new SectionHeader("Highest Rated")));
        if (rated.isEmpty()) {
            ratingsColumn.add(left(UITheme.label("Rate titles from their details page.", UITheme.FONT_SMALL, UITheme.TEXT_DIM)));
        }
        int rank = 1;
        for (WatchlistEntry e : rated) {
            ratingsColumn.add(left(ratingRow(rank++, e)));
        }
        ratingsColumn.add(Box.createVerticalGlue());

        revalidate();
        repaint();

        javax.swing.SwingUtilities.invokeLater(() -> {
            reviewsColumn.scrollRectToVisible(new java.awt.Rectangle(0, 0, 1, 1));
            ratingsColumn.scrollRectToVisible(new java.awt.Rectangle(0, 0, 1, 1));
        });
    }

    private JPanel reviewCard(WatchlistEntry e) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(16, 0), UITheme.SURFACE, 18) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        card.setBorder(UITheme.padding(14, 14, 14, 16));

        PosterPanel poster = new PosterPanel(e.getContent(), 72, 104);
        poster.setRadius(10);
        poster.setShowText(false);
        JPanel posterWrap = new JPanel(new BorderLayout());
        posterWrap.setOpaque(false);
        posterWrap.add(poster, BorderLayout.NORTH);
        card.add(posterWrap, BorderLayout.WEST);

        JPanel text = new JPanel(new BorderLayout(0, 6));
        text.setOpaque(false);
        JPanel head = new JPanel();
        head.setOpaque(false);
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        JLabel title = UITheme.label(e.getContent().getTitle(), UITheme.FONT_SUBTITLE, UITheme.OFF_WHITE);
        title.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        title.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent ev) { app.openDetails(e); }
        });
        head.add(left(title));
        String meta = e.getContent().getContentType().getDisplayName() + " · " + e.getContent().getReleaseYear()
                + " · reviewed " + e.getReview().getFormattedDate();
        head.add(left(UITheme.label(meta, UITheme.FONT_SMALL, UITheme.TEXT_MUTED)));
        if (e.getRating() != null) {
            head.add(left(UITheme.label(e.getRating().toStars() + "   " + e.getRatingValue() + "/10",
                    UITheme.font(Font.BOLD, 13f), UITheme.GOLD)));
        }
        text.add(head, BorderLayout.NORTH);

        JTextArea body = new JTextArea(e.getReview().getText());
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setEditable(false);
        body.setFocusable(false);
        ((javax.swing.text.DefaultCaret) body.getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        body.setOpaque(false);
        body.setForeground(UITheme.OFF_WHITE);
        body.setFont(UITheme.fit(UITheme.FONT_BODY, e.getReview().getText()));
        text.add(body, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        ModernButton edit = new ModernButton("Edit", ModernButton.Style.SECONDARY);
        edit.addActionListener(ev -> new ReviewEditorDialog(app, e).setVisible(true));
        ModernButton delete = new ModernButton("Delete", ModernButton.Style.GHOST);
        delete.addActionListener(ev -> {
            if (Dialogs.confirm(this, "Delete review?", "Your review of \"" + e.getContent().getTitle()
                    + "\" will be permanently deleted. Your rating is kept.", "Delete", true)) {
                try {
                    app.getWatchlistService().deleteReview(e);
                    app.reload();
                } catch (DataAccessException ex) {
                    Dialogs.error(this, ex.getMessage());
                }
            }
        });
        actions.add(edit);
        actions.add(delete);
        text.add(actions, BorderLayout.SOUTH);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel ratingRow(int rank, WatchlistEntry e) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(UITheme.padding(7, 0, 7, 6));
        row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel num = UITheme.label(String.valueOf(rank), UITheme.font(Font.BOLD, 15f),
                rank <= 3 ? UITheme.DUSTY_PINK : UITheme.TEXT_DIM);
        num.setPreferredSize(new Dimension(24, 20));
        row.add(num, BorderLayout.WEST);
        JPanel t = new JPanel();
        t.setOpaque(false);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(left(UITheme.label(e.getContent().getTitle(), UITheme.FONT_BOLD, UITheme.OFF_WHITE)));
        t.add(left(UITheme.label(e.getContent().getContentType().getDisplayName() + " · " + e.getContent().getGenre(),
                UITheme.FONT_SMALL, UITheme.TEXT_MUTED)));
        row.add(t, BorderLayout.CENTER);
        row.add(UITheme.label("★ " + e.getRatingValue(), UITheme.font(Font.BOLD, 14f), UITheme.GOLD), BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        row.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent ev) { app.openDetails(e); }
        });
        return row;
    }
}
