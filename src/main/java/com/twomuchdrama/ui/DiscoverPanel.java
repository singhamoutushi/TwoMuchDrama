package com.twomuchdrama.ui;

import com.twomuchdrama.catalog.CatalogSyncService;
import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.ui.components.ContentCard;
import com.twomuchdrama.ui.components.EmptyState;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.ModernProgressBar;
import com.twomuchdrama.ui.components.ModernTextField;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.ui.components.StyledComboBox;
import com.twomuchdrama.ui.components.WrapLayout;
import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;

public class DiscoverPanel extends BasePage implements DashboardFrame.CatalogAware {
    private static final int PAGE_SIZE = 60;

    private final ModernTextField searchField = new ModernTextField("Search all K-Dramas & K-Movies…", 18);
    private final StyledComboBox<String> typeBox = new StyledComboBox<>(new String[]{"All types", "K-Drama", "K-Movie"});
    private final StyledComboBox<String> genreBox = new StyledComboBox<>(new String[]{"All genres"});
    private final StyledComboBox<String> sortBox = new StyledComboBox<>(new String[]{"Most popular", "Newest", "Oldest", "Title (A → Z)"});
    private final JCheckBox hideTracked = new JCheckBox("Hide titles I track");
    private final JLabel countLabel = UITheme.label(" ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
    private final ScrollablePanel body = new ScrollablePanel(null);
    private final JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
    private final JPanel moreRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
    private final JScrollPane scroll;

    private final JLabel syncTitle = UITheme.label(" ", UITheme.FONT_BOLD, UITheme.OFF_WHITE);
    private final JLabel syncDetail = UITheme.label(" ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
    private final ModernProgressBar syncBar = new ModernProgressBar(6);
    private final ModernButton updateButton = new ModernButton("↻  Update catalogue", ModernButton.Style.OUTLINE);

    private List<Entertainment> results = new ArrayList<>();
    private int shown;
    private boolean loadingGenres;
    private final Timer searchDelay;

    public DiscoverPanel(DashboardFrame app) {
        super(app, new BorderLayout(0, 12));
        setBorder(UITheme.padding(4, 32, 16, 32));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(left(buildSyncBanner()));
        top.add(Box.createVerticalStrut(10));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(searchField);
        bar.add(typeBox);
        bar.add(genreBox);
        bar.add(sortBox);
        hideTracked.setOpaque(false);
        hideTracked.setFont(UITheme.FONT_SMALL);
        hideTracked.setForeground(UITheme.TEXT_MUTED);
        hideTracked.setFocusPainted(false);
        bar.add(hideTracked);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(bar);
        top.add(Box.createVerticalStrut(6));
        countLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(countLabel);
        add(top, BorderLayout.NORTH);

        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        moreRow.setOpaque(false);
        moreRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(grid);
        body.add(moreRow);
        body.add(Box.createVerticalGlue());
        scroll = UITheme.scroll(body);
        add(scroll, BorderLayout.CENTER);

        searchDelay = new Timer(250, e -> applyFilters());
        searchDelay.setRepeats(false);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { searchDelay.restart(); }
            @Override public void removeUpdate(DocumentEvent e) { searchDelay.restart(); }
            @Override public void changedUpdate(DocumentEvent e) { searchDelay.restart(); }
        });
        typeBox.addActionListener(e -> applyFilters());
        genreBox.addActionListener(e -> { if (!loadingGenres) applyFilters(); });
        sortBox.addActionListener(e -> applyFilters());
        hideTracked.addActionListener(e -> applyFilters());
        updateButton.addActionListener(e -> {
            CatalogSyncService.get().startAll(false);
            updateSyncBanner();
        });
    }

    private JPanel buildSyncBanner() {
        RoundedPanel banner = new RoundedPanel(new BorderLayout(16, 0), UITheme.SURFACE, 18);
        banner.setBorder(UITheme.padding(12, 18, 12, 14));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(left(syncTitle));
        text.add(Box.createVerticalStrut(3));
        text.add(left(syncDetail));
        text.add(Box.createVerticalStrut(6));
        syncBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        syncBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        text.add(syncBar);
        banner.add(text, BorderLayout.CENTER);
        JPanel bw = new JPanel(new java.awt.GridBagLayout());
        bw.setOpaque(false);
        bw.add(updateButton);
        banner.add(bw, BorderLayout.EAST);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        return banner;
    }

    @Override
    public void refreshData() {
        List<Entertainment> catalog = app.getCatalog();
        Object selectedGenre = genreBox.getSelectedItem();
        loadingGenres = true;
        TreeSet<String> genres = new TreeSet<>();
        for (Entertainment e : catalog) genres.add(e.getGenre());
        DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
        m.addElement("All genres");
        genres.forEach(m::addElement);
        genreBox.setModel(m);
        if (selectedGenre != null) genreBox.setSelectedItem(selectedGenre);
        loadingGenres = false;
        updateSyncBanner();
        applyFilters();
    }

    @Override
    public void catalogProgress(boolean sourceFinished) {
        updateSyncBanner();

        if (sourceFinished) refreshData();
    }

    private void updateSyncBanner() {
        List<Entertainment> catalog = app.getCatalog();
        long dramas = catalog.stream().filter(e -> e.getContentType() == ContentType.DRAMA).count();
        long movies = catalog.size() - dramas;
        CatalogSyncService sync = CatalogSyncService.get();
        boolean running = sync.isRunning();
        syncTitle.setText(String.format("%,d K-Dramas  ·  %,d K-Movies in the catalogue", dramas, movies));
        if (running) {
            StringBuilder sb = new StringBuilder("Downloading the full catalogue in the background — ");
            int pct = 0, n = 0;
            for (Map.Entry<String, String> e : sync.getLastMessages().entrySet()) {
                sb.append(e.getKey()).append(": ").append(e.getValue()).append("   ");
                pct += sync.getLastPercents().getOrDefault(e.getKey(), 0);
                n++;
            }
            syncDetail.setText(sb.toString().trim());
            syncBar.setVisible(true);
            syncBar.setValue(n == 0 ? 2 : pct / n);
            updateButton.setEnabled(false);
        } else {
            String status = sync.getLastMessages().values().stream().filter(s -> s.startsWith("Paused")).findFirst()
                    .orElse(catalog.size() < 100
                            ? "Connect to the internet and press Update to download every K-Drama and K-Movie with posters."
                            : "Posters and details from TVMaze and Wikipedia. Updated automatically every week.");
            syncDetail.setText(status);
            syncBar.setVisible(false);
            updateButton.setEnabled(true);
        }
        syncDetail.setFont(UITheme.fit(UITheme.FONT_SMALL, syncDetail.getText()));
    }

    private void applyFilters() {
        String q = searchField.getText().trim().toLowerCase(Locale.ROOT);
        ContentType type = typeBox.getSelectedIndex() == 1 ? ContentType.DRAMA
                : typeBox.getSelectedIndex() == 2 ? ContentType.MOVIE : null;
        String genre = genreBox.getSelectedIndex() <= 0 ? null : (String) genreBox.getSelectedItem();
        List<Entertainment> list = new ArrayList<>();
        for (Entertainment e : app.getCatalog()) {
            if (type != null && e.getContentType() != type) continue;
            if (genre != null && !genre.equals(e.getGenre())) continue;
            if (!q.isEmpty() && !e.matches(q)) continue;
            if (hideTracked.isSelected() && app.findEntry(e.getId()).isPresent()) continue;
            list.add(e);
        }
        Comparator<Entertainment> order = switch (sortBox.getSelectedIndex()) {
            case 1 -> Comparator.comparingInt(Entertainment::getReleaseYear).reversed()
                    .thenComparing(Comparator.comparingInt(Entertainment::getPopularity).reversed());
            case 2 -> Comparator.comparingInt(Entertainment::getReleaseYear)
                    .thenComparing(Entertainment::getTitle, String.CASE_INSENSITIVE_ORDER);
            case 3 -> Comparator.comparing(Entertainment::getTitle, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparingInt(Entertainment::getPopularity).reversed()
                    .thenComparing(Comparator.comparingInt(Entertainment::getReleaseYear).reversed());
        };
        list.sort(order);
        results = list;
        shown = 0;
        grid.removeAll();
        showMore();
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    private void showMore() {
        int end = Math.min(results.size(), shown + PAGE_SIZE);
        for (int i = shown; i < end; i++) {
            Entertainment e = results.get(i);
            Optional<WatchlistEntry> entry = app.findEntry(e.getId());
            grid.add(new ContentCard(e, entry.orElse(null), () -> app.openDetails(e)));
        }
        shown = end;
        if (results.isEmpty()) {
            grid.add(new EmptyState("⌕", "No titles found",
                    "Try another search, or add the title yourself with Quick Add.", "＋  Add a title", app::openAddDialog));
        }
        countLabel.setText(String.format("Showing %,d of %,d titles", shown, results.size()));
        moreRow.removeAll();
        if (shown < results.size()) {
            ModernButton more = new ModernButton(String.format("Show more  (%,d left)", results.size() - shown),
                    ModernButton.Style.OUTLINE);
            more.addActionListener(ev -> showMore());
            moreRow.add(more);
        }
        body.revalidate();
        body.repaint();
    }
}
