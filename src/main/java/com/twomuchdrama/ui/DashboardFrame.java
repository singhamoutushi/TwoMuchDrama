package com.twomuchdrama.ui;

import com.twomuchdrama.Main;
import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.User;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.model.Watchlist;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.service.AuthService;
import com.twomuchdrama.service.StatisticsService;
import com.twomuchdrama.service.WatchlistService;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.ModernTextField;
import com.twomuchdrama.ui.components.SidebarButton;
import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;
import com.twomuchdrama.catalog.CatalogSyncService;

public class DashboardFrame extends JFrame {
    public static final String HOME = "Home";
    public static final String WATCHLIST = "My Watchlist";
    public static final String DISCOVER = "Discover";
    public static final String FAVORITES = "Favorites";
    public static final String REVIEWS = "Ratings & Reviews";
    public static final String STATISTICS = "Statistics";
    public static final String PROFILE = "Profile";

    private final User user;
    private final AuthService authService;
    private final WatchlistService watchlistService;
    private final StatisticsService statisticsService = new StatisticsService();

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Refreshable> pages = new LinkedHashMap<>();
    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<>();
    private final Map<String, String> subtitles = new LinkedHashMap<>();
    private JLabel pageTitle;
    private JLabel pageSubtitle;
    private WatchlistPanel watchlistPanel;
    private String currentPage = HOME;

    public DashboardFrame(User user, AuthService authService) {
        super(Main.APP_NAME + " — " + Main.TAGLINE);
        this.user = user;
        this.authService = authService;
        this.watchlistService = new WatchlistService(user);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(AuthFrame.createAppIcon());
        setMinimumSize(new Dimension(1100, 700));
        setSize(1360, 860);
        setLocationRelativeTo(null);

        watchlistService.reload();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BACKGROUND);
        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BACKGROUND);
        main.add(buildTopBar(), BorderLayout.NORTH);
        content.setBackground(UITheme.BACKGROUND);
        main.add(content, BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);

        watchlistPanel = new WatchlistPanel(this);
        addPage(HOME, new HomePanel(this), "Your drama journey at a glance");
        addPage(WATCHLIST, watchlistPanel, "Everything you are tracking, organised by status");
        addPage(DISCOVER, new DiscoverPanel(this), "Browse the K-Drama & K-Movie catalogue");
        addPage(FAVORITES, new FavoritesPanel(this), "Your all-time favourite titles");
        addPage(REVIEWS, new ReviewsPanel(this), "Your personal scores and written reviews");
        addPage(STATISTICS, new StatisticsPanel(this), "Real numbers from your watch history");
        addPage(PROFILE, new ProfilePanel(this), "Manage your account");

        registerShortcuts();
        navigate(HOME);
        startCatalogDownload();
    }

    private JComponent buildSidebar() {
        JPanel side = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, UITheme.BLACK, 0, getHeight(), new Color(0x1A0D12)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.BORDER);
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
                g2.dispose();
            }
        };
        side.setPreferredSize(new Dimension(252, 0));
        side.setBorder(UITheme.padding(26, 18, 22, 18));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JLabel logo = UITheme.label("TwoMuchDrama", UITheme.FONT_LOGO.deriveFont(22f), UITheme.OFF_WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setBorder(UITheme.padding(0, 8, 0, 0));
        top.add(logo);
        JLabel tag = UITheme.label("<html>Too many dramas,<br>never enough time.</html>", UITheme.font(Font.ITALIC, 12f), UITheme.DUSTY_PINK);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        tag.setBorder(UITheme.padding(4, 9, 26, 0));
        top.add(tag);

        top.add(sectionLabel("MENU"));
        addNav(top, "⌂", HOME);
        addNav(top, "☰", WATCHLIST);
        addNav(top, "◎", DISCOVER);
        addNav(top, "♥", FAVORITES);
        addNav(top, "★", REVIEWS);
        addNav(top, "▤", STATISTICS);
        top.add(Box.createVerticalStrut(14));
        top.add(sectionLabel("ACCOUNT"));
        addNav(top, "●", PROFILE);
        side.add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        ModernButton random = new ModernButton("✦  What Should I Watch?");
        random.setAlignmentX(Component.LEFT_ALIGNMENT);
        random.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        random.addActionListener(e -> openRandomPicker());
        bottom.add(random);
        bottom.add(Box.createVerticalStrut(10));
        ModernButton logout = new ModernButton("⎋  Log out", ModernButton.Style.GHOST);
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logout.addActionListener(e -> logout());
        bottom.add(logout);
        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = UITheme.label(text, UITheme.FONT_TINY, UITheme.TEXT_DIM);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(UITheme.padding(0, 10, 8, 0));
        return l;
    }

    private void addNav(JPanel parent, String symbol, String page) {
        SidebarButton b = new SidebarButton(symbol, page);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(e -> navigate(page));
        navButtons.put(page, b);
        parent.add(b);
        parent.add(Box.createVerticalStrut(2));
    }

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(20, 0));
        bar.setBackground(UITheme.BACKGROUND);
        bar.setBorder(UITheme.padding(22, 32, 14, 32));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        pageTitle = UITheme.label(HOME, UITheme.FONT_TITLE, UITheme.OFF_WHITE);
        pageSubtitle = UITheme.label(" ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(2));
        titles.add(pageSubtitle);
        bar.add(titles, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        ModernTextField search = new ModernTextField("⌕  Search your watchlist…", 20);
        search.setToolTipText("Search by title, Korean title, genre or year (Ctrl+F)");
        search.addActionListener(e -> {
            showWatchlist(null, search.getText());
            search.setText("");
        });
        right.add(search);
        ModernButton quickAdd = new ModernButton("＋  Quick Add");
        quickAdd.setToolTipText("Add a K-Drama or K-Movie (Ctrl+N)");
        quickAdd.addActionListener(e -> openAddDialog());
        right.add(quickAdd);
        right.add(new Avatar());
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private final class Avatar extends JComponent {
        Avatar() {
            setPreferredSize(new Dimension(42, 42));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(user.getFullName() + " (@" + user.getUsername() + ")");
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { navigate(PROFILE); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = UITheme.smooth(g);
            g2.setPaint(new GradientPaint(0, 0, UITheme.WINE_BRIGHT, getWidth(), getHeight(), UITheme.BURGUNDY));
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            String initials = user.getInitials();
            g2.setFont(UITheme.fit(UITheme.font(Font.BOLD, 14f), initials));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(UITheme.OFF_WHITE);
            g2.drawString(initials, (getWidth() - fm.stringWidth(initials)) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    private void addPage(String name, Refreshable page, String subtitle) {
        pages.put(name, page);
        subtitles.put(name, subtitle);
        content.add((Component) page, name);
    }

    private void registerShortcuts() {
        JComponent root = getRootPane();
        root.registerKeyboardAction(e -> openAddDialog(),
                KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        root.registerKeyboardAction(e -> {
            navigate(WATCHLIST);
            watchlistPanel.focusSearch();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    public void navigate(String page) {
        currentPage = page;
        cards.show(content, page);
        pageTitle.setText(page);
        pageSubtitle.setText(subtitles.getOrDefault(page, " "));
        navButtons.forEach((name, b) -> b.setSelectedItem(name.equals(page)));
        pages.get(page).refreshData();
    }

    public void showWatchlist(WatchStatus status, String query) {
        watchlistPanel.showStatus(status, query);
        navigate(WATCHLIST);
    }

    private List<Entertainment> catalog;
    private volatile boolean catalogDirty = true;

    private void startCatalogDownload() {
        CatalogSyncService sync = CatalogSyncService.get();
        CatalogSyncService.Listener listener = new CatalogSyncService.Listener() {
            @Override
            public void onProgress(String source, int percent, String message) {
                javax.swing.SwingUtilities.invokeLater(() -> notifyCatalogProgress(false));
            }

            @Override
            public void onBatchSaved(String source) {
                catalogDirty = true;
            }

            @Override
            public void onFinished(String source, boolean success, String message) {
                catalogDirty = true;
                javax.swing.SwingUtilities.invokeLater(() -> notifyCatalogProgress(true));
            }
        };
        sync.addListener(listener);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                sync.removeListener(listener);
            }

            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                sync.cancel();
            }
        });
        sync.startIfNeeded();
        if (sync.isAutoSyncEnabled()) {
            Thread check = new Thread(() -> {
                String problem = CatalogSyncService.checkConnection();
                if (problem != null) {
                    javax.swing.SwingUtilities.invokeLater(() -> Dialogs.error(this, "Catalogue download", problem));
                }
            }, "catalog-connection-check");
            check.setDaemon(true);
            check.start();
        }
    }

    private void notifyCatalogProgress(boolean finished) {
        if (finished) {
            try {
                watchlistService.reload();
            } catch (DataAccessException ignored) {
            }
        }
        Refreshable page = pages.get(currentPage);
        if (page instanceof CatalogAware aware) aware.catalogProgress(finished);
    }

    public interface CatalogAware {
        void catalogProgress(boolean sourceFinished);
    }

    public List<Entertainment> getCatalog() {
        if (catalog == null || catalogDirty) {
            try {
                catalogDirty = false;
                catalog = watchlistService.getCatalog();
            } catch (DataAccessException e) {
                if (catalog == null) catalog = new java.util.ArrayList<>();
            }
        }
        return catalog;
    }

    public void markCatalogDirty() {
        catalogDirty = true;
    }

    public void reload() {
        try {
            watchlistService.reload();
        } catch (DataAccessException e) {
            Dialogs.error(this, "Database error", e.getMessage());
        }
        pages.get(currentPage).refreshData();
    }

    public void openAddDialog() {
        new AddContentDialog(this, null).setVisible(true);
    }

    public void openEditDialog(WatchlistEntry entry) {
        new AddContentDialog(this, entry).setVisible(true);
    }

    public void openDetails(WatchlistEntry entry) {
        new ContentDetailsDialog(this, entry.getContent()).setVisible(true);
    }

    public void openDetails(Entertainment content) {
        new ContentDetailsDialog(this, content).setVisible(true);
    }

    public void openRandomPicker() {
        if (getWatchlist().filter(WatchStatus.PLAN_TO_WATCH).isEmpty()) {
            Dialogs.info(this, "Your Plan to Watch list is empty",
                    "Add some titles with the status \"Plan to Watch\" and I'll pick one for you. "
                            + "Tip: the Discover page has plenty of ideas.");
            return;
        }
        new RandomPickerDialog(this).setVisible(true);
    }

    public boolean confirmAndDelete(Component parent, WatchlistEntry entry) {
        String title = entry.getContent().getTitle();
        boolean owned = entry.getContent().isOwnedBy(user.getId());
        boolean ok = Dialogs.confirm(parent, "Remove \"" + title + "\"?",
                "This removes the title from your watchlist together with your episode progress, rating, "
                        + "review and favourite status." + (owned ? " Because you created this title, it will be deleted completely." : "")
                        + "\n\nThis cannot be undone.", "Delete", true);
        if (!ok) return false;
        try {
            watchlistService.removeEntry(entry);
            reload();
            return true;
        } catch (DataAccessException e) {
            Dialogs.error(parent, "Could not delete", e.getMessage());
            return false;
        }
    }

    public void logout() {
        if (!Dialogs.confirm(this, "Log out?", "You can sign back in at any time. Your watchlist is saved in the database.",
                "Log out", false)) return;
        authService.logout();
        LoginFrame login = new LoginFrame();
        login.setVisible(true);
        dispose();
    }

    public Optional<WatchlistEntry> findEntry(int titleId) {
        return getWatchlist().find(titleId);
    }

    public User getUser() {
        return user;
    }

    public Watchlist getWatchlist() {
        return user.getWatchlist();
    }

    public WatchlistService getWatchlistService() {
        return watchlistService;
    }

    public StatisticsService getStatisticsService() {
        return statisticsService;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public void refreshUserDisplay() {
        repaint();
    }
}
