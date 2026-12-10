package com.twomuchdrama.ui;

import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.SortOption;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.model.Watchlist;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.EmptyState;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.ModernTabbedPaneUI;
import com.twomuchdrama.ui.components.ModernTextField;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.ui.components.StyledComboBox;
import com.twomuchdrama.ui.components.WrapLayout;
import com.twomuchdrama.util.CsvExporter;
import com.twomuchdrama.util.UITheme;

import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class WatchlistPanel extends BasePage {
    private static final String ALL_TAB = "All";

    private final ModernTextField searchField = new ModernTextField("Search title, genre, year…", 16);
    private final StyledComboBox<String> typeBox = new StyledComboBox<>(new String[]{"All types", "K-Drama", "K-Movie"});
    private final StyledComboBox<SortOption> sortBox = new StyledComboBox<>(SortOption.values());

    private final JTabbedPane tabs = new JTabbedPane() {
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(100, 58);
        }

        @Override
        public Dimension getMinimumSize() {
            return new Dimension(80, 58);
        }
    };
    private final WatchlistTableModel model = new WatchlistTableModel();

    private final JTable table = new JTable(model) {
        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() == null || getPreferredSize().width <= getParent().getWidth();
        }
    };
    private final JLabel countLabel = UITheme.label(" ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
    private final CardLayout tableCards = new CardLayout();
    private final JPanel tableHolder = new JPanel(tableCards);
    private final JPanel emptyHolder = new JPanel(new BorderLayout());

    private ModernButton detailsBtn, editBtn, minusBtn, plusBtn, statusBtn, favBtn, deleteBtn;
    private boolean updatingTabs = false;

    public WatchlistPanel(DashboardFrame app) {
        super(app, new BorderLayout(0, 14));
        setBorder(UITheme.padding(4, 32, 26, 32));

        add(buildToolbar(), BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), UITheme.CHARCOAL, 20);
        tableCard.setBorder(UITheme.padding(6, 6, 10, 6));

        tabs.setUI(new ModernTabbedPaneUI());
        tabs.setOpaque(false);
        tabs.addTab(ALL_TAB, emptyTab());
        for (WatchStatus s : WatchStatus.values()) tabs.addTab(s.getDisplayName(), emptyTab());
        tabs.addChangeListener(e -> { if (!updatingTabs) refreshTable(); });
        tableCard.add(tabs, BorderLayout.NORTH);

        UITheme.styleTable(table);
        WatchlistCellRenderer renderer = new WatchlistCellRenderer();
        table.setDefaultRenderer(WatchlistEntry.class, renderer);
        int[] widths = {260, 80, 110, 64, 160, 90, 150, 110};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) openSelected();
            }

            @Override public void mousePressed(MouseEvent e) { maybePopup(e); }
            @Override public void mouseReleased(MouseEvent e) { maybePopup(e); }
        });
        tableHolder.setOpaque(false);
        tableHolder.add(UITheme.scroll(table), "table");
        emptyHolder.setOpaque(false);
        tableHolder.add(emptyHolder, "empty");
        tableCard.add(tableHolder, BorderLayout.CENTER);
        tableCard.add(buildActionBar(), BorderLayout.SOUTH);
        add(tableCard, BorderLayout.CENTER);
        updateButtons();
    }

    private static JPanel emptyTab() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 0));
        return p;
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);
        JPanel leftSide = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftSide.setOpaque(false);
        leftSide.add(searchField);
        leftSide.add(typeBox);
        sortBox.setToolTipText("Sort order");
        leftSide.add(sortBox);
        bar.add(leftSide, BorderLayout.CENTER);

        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightSide.setOpaque(false);
        ModernButton export = new ModernButton("⇩  Export CSV", ModernButton.Style.OUTLINE);
        export.setToolTipText("Save the titles currently shown to a CSV file (opens in Excel)");
        export.addActionListener(e -> exportCsv());
        rightSide.add(export);
        bar.add(rightSide, BorderLayout.EAST);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        typeBox.addActionListener(e -> refreshTable());
        sortBox.addActionListener(e -> refreshTable());
        return bar;
    }

    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        bar.setBorder(UITheme.padding(8, 0, 0, 0));
        detailsBtn = actionButton("Details", ModernButton.Style.SECONDARY, this::openSelected);
        editBtn = actionButton("✎  Edit", ModernButton.Style.SECONDARY, () -> withSelected(app::openEditDialog));
        minusBtn = actionButton("−  Episode", ModernButton.Style.SECONDARY, () -> changeEpisodes(-1));
        plusBtn = actionButton("＋  Episode", ModernButton.Style.SECONDARY, () -> changeEpisodes(1));
        statusBtn = actionButton("Set Status  ▾", ModernButton.Style.SECONDARY, this::showStatusMenu);
        favBtn = actionButton("♥  Favorite", ModernButton.Style.SECONDARY, this::toggleFavorite);
        deleteBtn = actionButton("Delete", ModernButton.Style.DANGER, () -> withSelected(e -> app.confirmAndDelete(this, e)));
        for (ModernButton b : new ModernButton[]{detailsBtn, editBtn, minusBtn, plusBtn, statusBtn, favBtn, deleteBtn}) bar.add(b);
        countLabel.setBorder(UITheme.padding(0, 10, 0, 0));
        countLabel.setToolTipText("Tip: double-click a row for details, right-click for more actions.");
        bar.add(countLabel);
        return bar;
    }

    private ModernButton actionButton(String text, ModernButton.Style style, Runnable action) {
        ModernButton b = new ModernButton(text, style);
        b.addActionListener(e -> action.run());
        return b;
    }

    @Override
    public void refreshData() {
        Watchlist wl = app.getWatchlist();
        Map<WatchStatus, Integer> counts = wl.countByStatus();
        updatingTabs = true;
        tabs.setTitleAt(0, ALL_TAB + "  " + wl.size());
        WatchStatus[] statuses = WatchStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            tabs.setTitleAt(i + 1, statuses[i].getDisplayName() + "  " + counts.get(statuses[i]));
        }
        updatingTabs = false;
        refreshTable();
    }

    private void refreshTable() {
        WatchlistEntry previouslySelected = getSelected();
        ContentType type = switch (typeBox.getSelectedIndex()) {
            case 1 -> ContentType.DRAMA;
            case 2 -> ContentType.MOVIE;
            default -> null;
        };
        List<WatchlistEntry> list = app.getWatchlist().filter(searchField.getText(), type, getSelectedStatus(), sortBox.getSelected());
        model.setEntries(list);
        countLabel.setText(list.size() + (list.size() == 1 ? " title" : " titles") + "  ·  double-click for details");

        if (list.isEmpty()) {
            emptyHolder.removeAll();
            boolean filtering = !searchField.getText().isBlank() || type != null;
            emptyHolder.add(filtering
                    ? new EmptyState("⌕", "No matches", "Try a different search or filter.")
                    : new EmptyState("☰", "Nothing here yet", "Titles with this status will appear here.",
                    "＋  Add a title", app::openAddDialog), BorderLayout.CENTER);
            tableCards.show(tableHolder, "empty");
        } else {
            tableCards.show(tableHolder, "table");
        }
        if (previouslySelected != null) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).getContent().getId() == previouslySelected.getContent().getId()) {
                    table.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
        emptyHolder.revalidate();
        updateButtons();
    }

    private WatchStatus getSelectedStatus() {
        int i = tabs.getSelectedIndex();
        return i <= 0 ? null : WatchStatus.values()[i - 1];
    }

    public void showStatus(WatchStatus status, String query) {
        tabs.setSelectedIndex(status == null ? 0 : status.ordinal() + 1);
        searchField.setText(query == null ? "" : query);
        typeBox.setSelectedIndex(0);
    }

    public void focusSearch() {
        searchField.requestFocusInWindow();
        searchField.selectAll();
    }

    private WatchlistEntry getSelected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : model.getEntry(table.convertRowIndexToModel(row));
    }

    private void withSelected(java.util.function.Consumer<WatchlistEntry> action) {
        WatchlistEntry e = getSelected();
        if (e != null) action.accept(e);
    }

    private void updateButtons() {
        WatchlistEntry e = getSelected();
        boolean has = e != null;
        for (ModernButton b : new ModernButton[]{detailsBtn, editBtn, statusBtn, favBtn, deleteBtn}) b.setEnabled(has);
        boolean trackable = has && e.isEpisodeTrackable();
        minusBtn.setEnabled(trackable && e.getWatchedEpisodes() > 0);
        plusBtn.setEnabled(trackable && (e.getRemainingEpisodes() > 0 || !e.getContent().isLengthKnown()));
        minusBtn.setToolTipText(has && !trackable ? "Episode tracking is only available for K-Dramas" : "Mark one episode as unwatched");
        plusBtn.setToolTipText(has && !trackable ? "Episode tracking is only available for K-Dramas" : "Mark the next episode as watched");
        favBtn.setText(has && e.isFavorite() ? "♡  Unfavorite" : "♥  Favorite");
    }

    private void openSelected() {
        withSelected(app::openDetails);
    }

    private void changeEpisodes(int delta) {
        withSelected(entry -> {
            try {
                boolean finished = app.getWatchlistService().changeWatchedEpisodes(entry, delta);
                if (finished && Dialogs.confirm(this, "All episodes watched!",
                        "You've finished all " + entry.getTrackable().getTotalEpisodes() + " episodes of \""
                                + entry.getContent().getTitle() + "\". Mark it as Completed?", "Mark Completed", false)) {
                    app.getWatchlistService().changeStatus(entry, WatchStatus.COMPLETED);
                }
                app.reload();
            } catch (DataAccessException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        });
    }

    private void showStatusMenu() {
        WatchlistEntry entry = getSelected();
        if (entry == null) return;
        JPopupMenu menu = statusMenu(entry);
        menu.show(statusBtn, 0, statusBtn.getHeight() + 4);
    }

    private JPopupMenu statusMenu(WatchlistEntry entry) {
        JPopupMenu menu = new JPopupMenu();
        for (WatchStatus s : WatchStatus.values()) {
            JMenuItem item = new JMenuItem((s == entry.getStatus() ? "✓  " : "     ") + s.getDisplayName());
            item.setFont(UITheme.fit(UITheme.FONT_BODY, item.getText()));
            item.setForeground(s.getColor());
            item.setBorder(UITheme.padding(6, 8, 6, 16));
            item.addActionListener(ev -> {
                try {
                    app.getWatchlistService().changeStatus(entry, s);
                    app.reload();
                } catch (DataAccessException ex) {
                    Dialogs.error(this, ex.getMessage());
                }
            });
            menu.add(item);
        }
        return menu;
    }

    private void toggleFavorite() {
        withSelected(entry -> {
            try {
                app.getWatchlistService().toggleFavorite(entry);
                app.reload();
            } catch (DataAccessException ex) {
                Dialogs.error(this, ex.getMessage());
            }
        });
    }

    private void maybePopup(MouseEvent e) {
        if (!e.isPopupTrigger()) return;
        int row = table.rowAtPoint(e.getPoint());
        if (row < 0) return;
        table.setRowSelectionInterval(row, row);
        WatchlistEntry entry = getSelected();
        JPopupMenu menu = new JPopupMenu();
        addItem(menu, "View details", this::openSelected);
        addItem(menu, "Edit…", () -> app.openEditDialog(entry));
        addItem(menu, entry.isFavorite() ? "Remove from favorites" : "Add to favorites", this::toggleFavorite);
        if (entry.isEpisodeTrackable()) {
            addItem(menu, "+1 episode", () -> changeEpisodes(1));
            addItem(menu, "−1 episode", () -> changeEpisodes(-1));
        }
        menu.addSeparator();
        for (java.awt.Component c : statusMenu(entry).getComponents()) menu.add(c);
        menu.addSeparator();
        addItem(menu, "Delete…", () -> app.confirmAndDelete(this, entry));
        menu.show(table, e.getX(), e.getY());
    }

    private void addItem(JPopupMenu menu, String text, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        item.setFont(UITheme.fit(UITheme.FONT_BODY, text));
        item.setBorder(UITheme.padding(6, 8, 6, 16));
        item.addActionListener(e -> action.run());
        menu.add(item);
    }

    private void exportCsv() {
        if (model.getEntries().isEmpty()) {
            Dialogs.info(this, "Nothing to export", "There are no titles in the current view.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export watchlist");
        chooser.setSelectedFile(new File("TwoMuchDrama-" + app.getUser().getUsername() + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) file = new File(file.getParentFile(), file.getName() + ".csv");
        try {
            CsvExporter.export(model.getEntries(), file.toPath());
            Dialogs.success(this, "Export complete", model.getEntries().size() + " titles saved to\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            Dialogs.error(this, "Export failed", ex.getMessage());
        }
    }
}
