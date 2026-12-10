package com.twomuchdrama.ui;

import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.model.UserStatistics;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.service.StatisticsService;
import com.twomuchdrama.ui.components.BarChartPanel;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.DonutChartPanel;
import com.twomuchdrama.ui.components.ModernProgressBar;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.ui.components.StatCard;
import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

public class StatisticsPanel extends BasePage {
    private final ScrollablePanel body = new ScrollablePanel(null);

    public StatisticsPanel(DashboardFrame app) {
        super(app, new BorderLayout());
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(UITheme.padding(4, 32, 30, 32));
        add(UITheme.scroll(body), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        UserStatistics s;
        try {
            s = app.getStatisticsService().getStatistics(app.getUser().getId());
        } catch (DataAccessException e) {
            Dialogs.error(this, e.getMessage());
            return;
        }
        body.removeAll();

        JPanel tiles = new JPanel(new GridLayout(2, 4, 16, 16));
        tiles.setOpaque(false);
        tiles.add(new StatCard("∑", String.valueOf(s.getTotalTracked()), "Total content tracked", UITheme.DUSTY_PINK, null));
        tiles.add(new StatCard("▣", String.valueOf(s.getDramasCompleted()), "K-Dramas completed", WatchStatus.COMPLETED.getColor(), null));
        tiles.add(new StatCard("◉", String.valueOf(s.getMoviesWatched()), "K-Movies watched", UITheme.GOLD, null));
        tiles.add(new StatCard("▶", String.valueOf(s.getEpisodesWatched()), "Drama episodes watched", WatchStatus.WATCHING.getColor(), null));
        tiles.add(new StatCard("★", s.getRatedCount() == 0 ? "—" : String.format("%.1f", s.getAverageRating()),
                "Average personal rating", UITheme.GOLD, null));
        tiles.add(new StatCard("◷", s.getFormattedWatchTime(), "Estimated watch time", WatchStatus.PLAN_TO_WATCH.getColor(), null));
        tiles.add(new StatCard("✎", String.valueOf(s.getReviewCount()), "Reviews written", UITheme.DUSTY_PINK, null));
        tiles.add(new StatCard("♥", String.valueOf(s.getFavoriteCount()), "Favorites", UITheme.WINE_BRIGHT, null));
        tiles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
        body.add(left(tiles));
        body.add(Box.createVerticalStrut(18));

        JPanel charts = new JPanel(new GridLayout(1, 2, 16, 0));
        charts.setOpaque(false);

        DonutChartPanel donut = new DonutChartPanel();
        Map<String, Integer> statusData = new LinkedHashMap<>();
        Map<String, Color> statusColors = new LinkedHashMap<>();
        for (WatchStatus st : WatchStatus.values()) {
            statusData.put(st.getDisplayName(), s.getStatusCount(st));
            statusColors.put(st.getDisplayName(), st.getColor());
        }
        donut.setData(statusData, statusColors, "titles");
        charts.add(chartCard("Status breakdown", donut));

        BarChartPanel bars = new BarChartPanel();
        bars.setData(s.getGenreCounts());
        bars.setMaxBars(7);
        bars.setEmptyText("Add titles to see your genres");
        charts.add(chartCard("Top genres", bars));
        charts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));
        charts.setPreferredSize(new Dimension(800, 310));
        body.add(left(charts));
        body.add(Box.createVerticalStrut(18));

        JPanel highlights = new JPanel(new GridLayout(1, 4, 16, 0));
        highlights.setOpaque(false);
        highlights.add(highlight("FAVORITE GENRE", s.getFavoriteGenre() == null ? "—" : s.getFavoriteGenre(),
                s.getFavoriteGenre() == null ? "No titles yet" : s.getGenreCounts().get(s.getFavoriteGenre()) + " titles tracked", null));
        highlights.add(highlight("HIGHEST-RATED DRAMA", s.getHighestRatedDrama() == null ? "—" : s.getHighestRatedDrama(),
                s.getHighestRatedDrama() == null ? "Rate a drama to see it here" : "★ " + s.getHighestRatedDramaScore() + " / 10", null));
        highlights.add(highlight("HIGHEST-RATED MOVIE", s.getHighestRatedMovie() == null ? "—" : s.getHighestRatedMovie(),
                s.getHighestRatedMovie() == null ? "Rate a movie to see it here" : "★ " + s.getHighestRatedMovieScore() + " / 10", null));
        int completion = StatisticsService.completionRate(s);
        ModernProgressBar bar = new ModernProgressBar(8);
        bar.setValue(completion);
        bar.setColors(UITheme.WINE, WatchStatus.COMPLETED.getColor());
        highlights.add(highlight("COMPLETION RATE", completion + "%",
                s.getStatusCount(WatchStatus.COMPLETED) + " of " + s.getTotalTracked() + " completed · "
                        + StatisticsService.dropRate(s) + "% dropped", bar));
        highlights.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        body.add(left(highlights));
        body.add(Box.createVerticalStrut(18));

        body.add(left(typeSplit(s)));
        body.add(Box.createVerticalGlue());
        body.revalidate();
        body.repaint();
    }

    private JPanel chartCard(String title, JComponent chart) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), UITheme.SURFACE, 20);
        card.setBorder(UITheme.padding(18, 20, 18, 20));
        card.add(UITheme.label(title, UITheme.FONT_SUBTITLE, UITheme.OFF_WHITE), BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JPanel highlight(String label, String value, String sub, JComponent extra) {
        RoundedPanel card = new RoundedPanel(null, UITheme.SURFACE, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(UITheme.padding(18, 20, 18, 20));
        card.add(left(UITheme.label(label, UITheme.FONT_TINY, UITheme.TEXT_MUTED)));
        card.add(Box.createVerticalStrut(8));
        JLabel v = UITheme.label(value, UITheme.font(Font.BOLD, 20f), UITheme.OFF_WHITE);
        v.setToolTipText(value);
        card.add(left(v));
        card.add(Box.createVerticalStrut(6));
        card.add(left(UITheme.label(sub, UITheme.FONT_SMALL, UITheme.DUSTY_PINK)));
        if (extra != null) {
            card.add(Box.createVerticalStrut(10));
            extra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
            card.add(left(extra));
        }
        return card;
    }

    private JPanel typeSplit(UserStatistics s) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), UITheme.SURFACE, 20);
        card.setBorder(UITheme.padding(18, 20, 18, 20));
        card.add(UITheme.label("K-Dramas vs K-Movies", UITheme.FONT_SUBTITLE, UITheme.OFF_WHITE), BorderLayout.NORTH);
        int total = Math.max(1, s.getTotalDramas() + s.getTotalMovies());
        int dramaPct = (int) Math.round(s.getTotalDramas() * 100.0 / total);
        ModernProgressBar split = new ModernProgressBar(16);
        split.setValue(s.getTotalTracked() == 0 ? 0 : dramaPct);
        split.setColors(UITheme.WINE, UITheme.DUSTY_PINK);
        card.add(split, BorderLayout.CENTER);
        JPanel legend = new JPanel(new BorderLayout());
        legend.setOpaque(false);
        legend.add(UITheme.label("▣  " + s.getTotalDramas() + " K-Dramas (" + (s.getTotalTracked() == 0 ? 0 : dramaPct) + "%)",
                UITheme.FONT_BOLD, UITheme.DUSTY_PINK), BorderLayout.WEST);
        legend.add(UITheme.label(s.getTotalMovies() + " K-Movies (" + (s.getTotalTracked() == 0 ? 0 : 100 - dramaPct) + "%)  ◉",
                UITheme.FONT_BOLD, UITheme.GOLD), BorderLayout.EAST);
        card.add(legend, BorderLayout.SOUTH);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        return card;
    }
}
