package com.twomuchdrama.ui;

import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.PosterPanel;
import com.twomuchdrama.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Random;

public class RandomPickerDialog extends JDialog {
    private final DashboardFrame app;
    private final List<WatchlistEntry> pool;
    private final Random random = new Random();
    private final PosterPanel poster = new PosterPanel(null, 230, 330);
    private final JLabel headline = UITheme.label("Shuffling your Plan to Watch list…", UITheme.FONT_TINY, UITheme.DUSTY_PINK);
    private final JLabel title = UITheme.label(" ", UITheme.FONT_HERO, UITheme.OFF_WHITE);
    private final JLabel korean = UITheme.label(" ", UITheme.font(Font.PLAIN, 18f), UITheme.DUSTY_PINK);
    private final JLabel meta = UITheme.label(" ", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
    private final JTextArea description = new JTextArea();
    private final ModernButton again = new ModernButton("↻  Pick Again", ModernButton.Style.OUTLINE);
    private final ModernButton details = new ModernButton("View Details", ModernButton.Style.SECONDARY);
    private final ModernButton start = new ModernButton("▶  Start Watching");
    private WatchlistEntry pick;
    private Timer timer;

    public RandomPickerDialog(DashboardFrame app) {
        super(app, "What Should I Watch?", true);
        this.app = app;
        this.pool = app.getWatchlist().filter(WatchStatus.PLAN_TO_WATCH);

        JPanel root = new JPanel(new BorderLayout(28, 0));
        root.setBackground(UITheme.CHARCOAL);
        root.setBorder(UITheme.padding(28));
        root.add(poster, BorderLayout.WEST);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.add(left(UITheme.label("✦  What Should I Watch?", UITheme.FONT_SUBTITLE, UITheme.OFF_WHITE)));
        right.add(Box.createVerticalStrut(4));
        right.add(left(UITheme.label("A random pick from your " + pool.size() + " Plan to Watch titles",
                UITheme.FONT_SMALL, UITheme.TEXT_MUTED)));
        right.add(Box.createVerticalStrut(26));
        right.add(left(headline));
        right.add(Box.createVerticalStrut(6));
        right.add(left(title));
        right.add(left(korean));
        right.add(Box.createVerticalStrut(8));
        right.add(left(meta));
        right.add(Box.createVerticalStrut(14));
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setFocusable(false);
        description.setOpaque(false);
        description.setForeground(new Color(0xE6DBDF));
        description.setFont(UITheme.FONT_BODY);
        description.setBorder(BorderFactory.createEmptyBorder());
        description.setRows(4);
        right.add(left(description));
        right.add(Box.createVerticalGlue());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        again.addActionListener(e -> spin());
        details.addActionListener(e -> {
            if (pick == null) return;
            Entertainment c = pick.getContent();
            dispose();
            app.openDetails(c);
        });
        start.addActionListener(e -> startWatching());
        buttons.add(start);
        buttons.add(details);
        buttons.add(again);
        right.add(left(buttons));
        root.add(right, BorderLayout.CENTER);
        setContentPane(root);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(820, 440);
        setMinimumSize(new Dimension(720, 420));
        setLocationRelativeTo(app);
        spin();
    }

    private void spin() {
        if (pool.isEmpty()) return;
        setButtonsEnabled(false);
        headline.setText("Shuffling your Plan to Watch list…");
        final int[] tick = {0};
        final int totalTicks = pool.size() == 1 ? 1 : 16;
        if (timer != null) timer.stop();
        timer = new Timer(60, null);
        timer.addActionListener(e -> {
            tick[0]++;
            show(pool.get(random.nextInt(pool.size())));
            timer.setDelay(60 + tick[0] * 14);
            if (tick[0] >= totalTicks) {
                timer.stop();
                pick = app.getWatchlistService().pickRandom().orElse(pool.get(0));
                show(pick);
                headline.setText("TONIGHT, YOU SHOULD WATCH…");
                setButtonsEnabled(true);
            }
        });
        timer.start();
    }

    private void show(WatchlistEntry e) {
        Entertainment c = e.getContent();
        poster.setContent(c);
        title.setText(c.getTitle());
        title.setFont(UITheme.fit(UITheme.FONT_HERO, c.getTitle()));
        korean.setText(c.getKoreanTitle().isBlank() ? " " : c.getKoreanTitle());
        korean.setFont(UITheme.fit(UITheme.font(Font.PLAIN, 18f), c.getKoreanTitle()));
        meta.setText(c.getSummaryLine());
        description.setText(c.getDescription().isBlank() ? "No description yet." : c.getDescription());
        description.setFont(UITheme.fit(UITheme.FONT_BODY, c.getDescription()));
    }

    private void setButtonsEnabled(boolean enabled) {
        again.setEnabled(enabled && pool.size() > 1);
        details.setEnabled(enabled);
        start.setEnabled(enabled);
    }

    private void startWatching() {
        if (pick == null) return;
        try {
            app.getWatchlistService().changeStatus(pick, WatchStatus.WATCHING);
            app.reload();
            dispose();
            Dialogs.success(app, "Enjoy the show!", "\"" + pick.getContent().getTitle() + "\" moved to Currently Watching.");
        } catch (DataAccessException ex) {
            Dialogs.error(this, "Database error", ex.getMessage());
        }
    }

    @Override
    public void dispose() {
        if (timer != null) timer.stop();
        super.dispose();
    }

    private static <T extends JComponent> T left(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }
}
