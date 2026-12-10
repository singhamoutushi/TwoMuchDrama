package com.twomuchdrama.ui;

import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.ui.components.ModernProgressBar;
import com.twomuchdrama.ui.components.PosterPanel;
import com.twomuchdrama.ui.components.StatusPill;
import com.twomuchdrama.util.UITheme;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;

public class WatchlistCellRenderer implements TableCellRenderer {
    private static final Color ROW_ALT = new Color(0x201A1C);

    private final JPanel titlePanel = new JPanel(new BorderLayout(12, 0));
    private final PosterPanel miniPoster = new PosterPanel(null, 30, 44);
    private final JLabel titleLabel = new JLabel();
    private final JLabel koreanLabel = new JLabel();

    private final JPanel progressPanel = new JPanel(new BorderLayout(0, 4));
    private final ModernProgressBar progressBar = new ModernProgressBar(6);
    private final JLabel progressLabel = new JLabel();

    private final JPanel statusPanel = new JPanel(new GridBagLayout());
    private final StatusPill statusPill = new StatusPill(null, true);

    private final JLabel textLabel = new JLabel();

    public WatchlistCellRenderer() {
        miniPoster.setRadius(6);
        miniPoster.setShowText(false);
        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        titleLabel.setForeground(UITheme.OFF_WHITE);
        koreanLabel.setForeground(UITheme.TEXT_MUTED);
        texts.add(titleLabel);
        texts.add(koreanLabel);
        JPanel posterWrap = new JPanel(new GridBagLayout());
        posterWrap.setOpaque(false);
        posterWrap.add(miniPoster);
        titlePanel.add(posterWrap, BorderLayout.WEST);
        titlePanel.add(texts, BorderLayout.CENTER);
        texts.setBorder(UITheme.padding(10, 0, 0, 0));
        titlePanel.setBorder(UITheme.padding(0, 14, 0, 8));

        progressPanel.setBorder(UITheme.padding(14, 14, 12, 18));
        progressBar.setPreferredSize(new Dimension(100, 6));
        progressPanel.add(progressBar, BorderLayout.NORTH);
        progressLabel.setFont(UITheme.FONT_SMALL);
        progressLabel.setForeground(UITheme.TEXT_MUTED);
        progressPanel.add(progressLabel, BorderLayout.CENTER);

        statusPanel.add(statusPill);
        textLabel.setOpaque(true);
        textLabel.setBorder(UITheme.padding(0, 14, 0, 8));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        WatchlistEntry entry = (WatchlistEntry) value;
        Entertainment c = entry.getContent();
        Color bg = selected ? table.getSelectionBackground() : (row % 2 == 0 ? UITheme.CHARCOAL : ROW_ALT);

        switch (column) {
            case 0 -> {
                miniPoster.setContent(c);
                miniPoster.setRepaintTarget(table);
                titleLabel.setText((entry.isFavorite() ? "♥ " : "") + c.getTitle());
                titleLabel.setFont(UITheme.fit(UITheme.FONT_BOLD, titleLabel.getText()));
                String sub = c.getKoreanTitle() == null || c.getKoreanTitle().isBlank() ? c.getEnglishTitle() : c.getKoreanTitle();
                koreanLabel.setText(sub);
                koreanLabel.setFont(UITheme.fit(UITheme.FONT_SMALL, sub));
                titlePanel.setBackground(bg);
                return titlePanel;
            }
            case 4 -> {
                progressPanel.setBackground(bg);
                if (entry.isEpisodeTrackable()) {
                    progressBar.setVisible(true);
                    progressBar.setValue(entry.getProgressPercent());
                    progressLabel.setText(entry.getProgressLabel() + "  ·  " + entry.getProgressPercent() + "%");
                } else {
                    progressBar.setVisible(false);
                    progressLabel.setText("Movie · " + c.getLengthLabel());
                }
                return progressPanel;
            }
            case 6 -> {
                statusPill.setStatus(entry.getStatus());
                statusPanel.setBackground(bg);
                return statusPanel;
            }
            default -> {
                String text;
                Color fg = UITheme.OFF_WHITE;
                switch (column) {
                    case 1 -> { text = c.getContentType().getDisplayName(); fg = UITheme.DUSTY_PINK; }
                    case 2 -> text = c.getGenre();
                    case 3 -> text = String.valueOf(c.getReleaseYear());
                    case 5 -> {
                        text = entry.getRating() == null ? "—" : "★ " + entry.getRatingValue() + "/10";
                        fg = entry.getRating() == null ? UITheme.TEXT_DIM : UITheme.GOLD;
                    }
                    case 7 -> { text = entry.getFormattedDateAdded(); fg = UITheme.TEXT_MUTED; }
                    default -> text = "";
                }
                textLabel.setText(text);
                java.awt.Font f = column == 5 ? UITheme.FONT_BOLD : column == 7 ? UITheme.font(java.awt.Font.PLAIN, 13f) : UITheme.FONT_BODY;
                textLabel.setFont(UITheme.fit(f, text));
                textLabel.setForeground(fg);
                textLabel.setBackground(bg);
                return textLabel;
            }
        }
    }
}
