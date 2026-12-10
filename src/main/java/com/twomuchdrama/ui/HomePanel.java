package com.twomuchdrama.ui;

import com.twomuchdrama.Main;
import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.ui.components.ContentCard;
import com.twomuchdrama.ui.components.WrapLayout;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.model.Watchlist;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.ui.components.EmptyState;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.ui.components.SectionHeader;
import com.twomuchdrama.ui.components.StatCard;
import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public class HomePanel extends BasePage implements DashboardFrame.CatalogAware {
    private final ScrollablePanel body = new ScrollablePanel(null);
    private final JScrollPane scroll;

    public HomePanel(DashboardFrame app) {
        super(app, new BorderLayout());
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(UITheme.padding(6, 32, 32, 32));
        scroll = UITheme.scroll(body);
        add(scroll, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        body.removeAll();
        Watchlist wl = app.getWatchlist();
        Map<WatchStatus, Integer> counts = wl.countByStatus();

        body.add(left(heroBanner(wl, counts)));
        body.add(Box.createVerticalStrut(22));

        JPanel stats = new JPanel(new GridLayout(2, 4, 16, 16));
        stats.setOpaque(false);
        for (WatchStatus s : WatchStatus.values()) {
            stats.add(new StatCard(s.getSymbol(), String.valueOf(counts.get(s)), s.getDisplayName(), s.getColor(),
                    () -> app.showWatchlist(s, null)));
        }
        stats.add(new StatCard("▣", String.valueOf(wl.count(ContentType.DRAMA)), "K-Dramas tracked", UITheme.DUSTY_PINK,
                () -> app.showWatchlist(null, null)));
        stats.add(new StatCard("◉", String.valueOf(wl.count(ContentType.MOVIE)), "K-Movies tracked", UITheme.GOLD,
                () -> app.showWatchlist(null, null)));
        stats.add(new StatCard("♥", String.valueOf(wl.getFavorites().size()), "Favorites", UITheme.WINE_BRIGHT,
                () -> app.navigate(DashboardFrame.FAVORITES)));
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
        body.add(left(stats));

        if (wl.isEmpty()) {
            body.add(Box.createVerticalStrut(8));
            body.add(left(hint("Your watchlist is empty — click any poster below to add your first K-Drama or K-Movie.")));
        } else {
            addSection("Continue Watching", wl.filter(WatchStatus.WATCHING), WatchStatus.WATCHING,
                    "Nothing in progress — pick something from your Plan to Watch list!");
            addSection("Recently Added", wl.getRecentlyAdded(6), null, "No titles yet.");
            List<WatchlistEntry> favs = wl.getFavorites();
            body.add(left(new SectionHeader("Favorite Titles", "See all", () -> app.navigate(DashboardFrame.FAVORITES))));
            if (favs.isEmpty()) {
                body.add(left(hint("Mark titles as favourites with the ♥ button on their details page.")));
            } else {
                body.add(left(cardGrid(favs, 6)));
            }
        }
        addCatalogSections();
        body.add(Box.createVerticalGlue());
        body.revalidate();
        body.repaint();
    }

    private void addCatalogSections() {
        List<Entertainment> catalog = app.getCatalog();
        int thisYear = java.time.Year.now().getValue();
        catalogRow("Trending K-Dramas", catalog.stream()
                .filter(e -> e.getContentType() == ContentType.DRAMA).limit(12).toList());
        catalogRow("Popular K-Movies", catalog.stream()
                .filter(e -> e.getContentType() == ContentType.MOVIE).limit(12).toList());
        catalogRow("New Releases", catalog.stream()
                .filter(e -> e.getReleaseYear() >= thisYear - 1 && e.getReleaseYear() <= thisYear).limit(12).toList());
    }

    private void catalogRow(String title, List<Entertainment> titles) {
        if (titles.isEmpty()) return;
        body.add(left(new SectionHeader(title, "Browse all", () -> app.navigate(DashboardFrame.DISCOVER))));
        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        grid.setOpaque(false);
        for (Entertainment e : titles) {
            grid.add(new ContentCard(e, app.findEntry(e.getId()).orElse(null), () -> app.openDetails(e)));
        }
        body.add(left(grid));
    }

    @Override
    public void catalogProgress(boolean sourceFinished) {
        if (sourceFinished) refreshData();
    }

    private void addSection(String title, List<WatchlistEntry> entries, WatchStatus linkStatus, String emptyText) {
        body.add(left(new SectionHeader(title, "See all", () -> app.showWatchlist(linkStatus, null))));
        if (entries.isEmpty()) {
            body.add(left(hint(emptyText)));
        } else {
            body.add(left(cardGrid(entries, 6)));
        }
    }

    private JLabel hint(String text) {
        JLabel l = UITheme.label(text, UITheme.FONT_BODY, UITheme.TEXT_DIM);
        l.setBorder(UITheme.padding(0, 2, 8, 0));
        return l;
    }

    private JPanel heroBanner(Watchlist wl, Map<WatchStatus, Integer> counts) {
        RoundedPanel hero = new RoundedPanel(new BorderLayout(), UITheme.BURGUNDY, 26) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = UITheme.smooth(g);
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.14f));
                g2.setColor(UITheme.DUSTY_PINK);
                g2.fillOval(getWidth() - 260, -120, 360, 360);
                g2.fillOval(getWidth() - 420, getHeight() - 70, 200, 200);
                g2.dispose();
            }
        };
        hero.setGradientEnd(UITheme.WINE);
        hero.setBorder(UITheme.padding(28, 32, 28, 32));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(left(UITheme.label(greeting() + ",", UITheme.font(Font.PLAIN, 15f), new Color(0xF0D3DA))));
        text.add(left(UITheme.label("Welcome back, @" + app.getUser().getUsername(), UITheme.FONT_HERO, UITheme.OFF_WHITE)));
        text.add(Box.createVerticalStrut(6));
        text.add(left(UITheme.label(Main.TAGLINE, UITheme.font(Font.ITALIC, 15f), UITheme.DUSTY_PINK)));
        text.add(Box.createVerticalStrut(14));

        int watching = counts.get(WatchStatus.WATCHING);
        int episodesLeft = wl.filter(WatchStatus.WATCHING).stream().mapToInt(WatchlistEntry::getRemainingEpisodes).sum();
        String summary = wl.isEmpty()
                ? "Let's start your watchlist. Add a title or explore the Discover page."
                : "You're watching " + watching + (watching == 1 ? " title" : " titles")
                + (episodesLeft > 0 ? " with " + episodesLeft + " episodes to go" : "")
                + " · " + counts.get(WatchStatus.PLAN_TO_WATCH) + " waiting in Plan to Watch.";
        text.add(left(UITheme.label(summary, UITheme.FONT_BODY, new Color(0xF5E4E8))));
        hero.add(text, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        ModernButton add = new ModernButton("＋  Quick Add", ModernButton.Style.SECONDARY);
        add.addActionListener(e -> app.openAddDialog());
        ModernButton pick = new ModernButton("✦  What Should I Watch?", ModernButton.Style.OUTLINE);
        pick.setForeground(UITheme.OFF_WHITE);
        pick.addActionListener(e -> app.openRandomPicker());
        actions.add(add);
        actions.add(pick);
        actions.setBorder(UITheme.padding(18, -10, 0, 0));
        hero.add(actions, BorderLayout.SOUTH);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        return hero;
    }

    private static String greeting() {
        int h = LocalTime.now().getHour();
        if (h < 12) return "Good morning";
        if (h < 18) return "Good afternoon";
        return "Good evening";
    }
}
