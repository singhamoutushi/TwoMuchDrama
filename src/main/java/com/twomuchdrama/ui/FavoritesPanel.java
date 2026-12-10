package com.twomuchdrama.ui;

import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.ui.components.EmptyState;
import com.twomuchdrama.ui.components.SectionHeader;
import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import java.awt.BorderLayout;
import java.util.List;
import java.util.stream.Collectors;

public class FavoritesPanel extends BasePage {
    private final ScrollablePanel body = new ScrollablePanel(null);

    public FavoritesPanel(DashboardFrame app) {
        super(app, new BorderLayout());
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(UITheme.padding(0, 32, 30, 32));
        add(UITheme.scroll(body), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        body.removeAll();
        List<WatchlistEntry> favorites = app.getWatchlist().getFavorites();
        if (favorites.isEmpty()) {
            body.add(left(new EmptyState("♥", "No favorites yet",
                    "Open any title and press \"♥ Add to Favorites\" to build your collection.",
                    "Go to My Watchlist", () -> app.navigate(DashboardFrame.WATCHLIST))));
        } else {
            List<WatchlistEntry> dramas = favorites.stream()
                    .filter(e -> e.getContent().getContentType() == ContentType.DRAMA).collect(Collectors.toList());
            List<WatchlistEntry> movies = favorites.stream()
                    .filter(e -> e.getContent().getContentType() == ContentType.MOVIE).collect(Collectors.toList());
            body.add(left(UITheme.label(favorites.size() + " favourite titles · " + dramas.size() + " K-Dramas · "
                    + movies.size() + " K-Movies", UITheme.FONT_BODY, UITheme.TEXT_MUTED)));
            if (!dramas.isEmpty()) {
                body.add(left(new SectionHeader("Favorite K-Dramas")));
                body.add(left(cardGrid(dramas, 0)));
            }
            if (!movies.isEmpty()) {
                body.add(left(new SectionHeader("Favorite K-Movies")));
                body.add(left(cardGrid(movies, 0)));
            }
        }
        body.add(Box.createVerticalGlue());
        body.revalidate();
        body.repaint();
    }
}
