package com.twomuchdrama.ui;

import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.exception.ValidationException;
import com.twomuchdrama.model.Review;
import com.twomuchdrama.model.SortOption;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.RatingSelector;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.ui.components.StyledComboBox;
import com.twomuchdrama.util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

public class ReviewEditorDialog extends JDialog {
    private final DashboardFrame app;
    private WatchlistEntry entry;
    private StyledComboBox<WatchlistEntry> titleBox;
    private final RatingSelector rating = new RatingSelector(0);
    private final JTextArea text = new JTextArea(8, 40);
    private final JLabel counter = UITheme.label(" ", UITheme.FONT_SMALL, UITheme.TEXT_DIM);

    public ReviewEditorDialog(DashboardFrame app, WatchlistEntry entry) {
        super(app, entry == null ? "Write a review" : "Edit review", true);
        this.app = app;
        this.entry = entry;

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UITheme.CHARCOAL);
        root.setBorder(UITheme.padding(24));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(left(UITheme.label(entry == null ? "Write a review" : "Your review of " + entry.getContent().getTitle(),
                UITheme.FONT_TITLE, UITheme.OFF_WHITE)));
        form.add(Box.createVerticalStrut(14));

        if (entry == null) {
            List<WatchlistEntry> all = app.getWatchlist().filter(null, null, null, SortOption.TITLE_ASC);
            titleBox = new StyledComboBox<>(all.toArray(new WatchlistEntry[0]));
            titleBox.setRenderer(new javax.swing.DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean sel, boolean focus) {
                    super.getListCellRendererComponent(list, value, index, sel, focus);
                    WatchlistEntry e = (WatchlistEntry) value;
                    String label = e == null ? "" : e.getContent().getTitle() + (e.getReview() != null ? "   (has review)" : "");
                    setText(label);
                    setFont(UITheme.fit(UITheme.FONT_BODY, label));
                    setBorder(UITheme.padding(8, 10, 8, 10));
                    setBackground(sel ? UITheme.WINE : UITheme.SURFACE);
                    setForeground(UITheme.OFF_WHITE);
                    if (index == -1) setOpaque(false);
                    return this;
                }
            });
            titleBox.addActionListener(e -> loadEntry(titleBox.getSelected()));
            form.add(left(label("TITLE")));
            titleBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            form.add(left(titleBox));
        }

        form.add(left(label("YOUR RATING")));
        form.add(left(rating));
        form.add(left(label("YOUR REVIEW")));
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBackground(UITheme.SURFACE);
        text.setForeground(UITheme.OFF_WHITE);
        text.setCaretColor(UITheme.DUSTY_PINK);
        text.setFont(UITheme.FONT_BODY);
        text.setBorder(UITheme.padding(12));
        text.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void update() {
                counter.setText(text.getText().length() + " / " + Review.MAX_LENGTH);
                text.setFont(UITheme.fit(UITheme.FONT_BODY, text.getText()));
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { }
        });
        RoundedPanel textWrap = new RoundedPanel(new BorderLayout(), UITheme.SURFACE, 14);
        textWrap.setBorderColor(UITheme.BORDER);
        JScrollPane sp = UITheme.scroll(text);
        sp.getViewport().setBackground(UITheme.SURFACE);
        sp.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        sp.setOpaque(false);
        textWrap.add(sp);
        textWrap.setPreferredSize(new Dimension(520, 200));
        form.add(left(textWrap));
        form.add(left(counter));
        root.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Style.GHOST);
        cancel.addActionListener(e -> dispose());
        ModernButton save = new ModernButton("Save Review");
        save.addActionListener(e -> save());
        buttons.add(cancel);
        buttons.add(save);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        loadEntry(entry != null ? entry : (titleBox != null ? titleBox.getSelected() : null));
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(app);
    }

    private void loadEntry(WatchlistEntry e) {
        this.entry = e;
        if (e == null) return;
        rating.setValue(e.getRatingValue());
        text.setText(e.getReview() == null ? "" : e.getReview().getText());
        text.setCaretPosition(0);
    }

    private void save() {
        if (entry == null) return;
        try {
            app.getWatchlistService().saveReview(entry, text.getText());
            if (rating.getValue() > 0) {
                app.getWatchlistService().saveRating(entry, rating.getValue());
            } else {
                app.getWatchlistService().removeRating(entry);
            }
            app.reload();
            dispose();
        } catch (ValidationException ex) {
            Dialogs.error(this, "Cannot save review", ex.getMessage());
        } catch (DataAccessException ex) {
            Dialogs.error(this, "Database error", ex.getMessage());
        }
    }

    private static JLabel label(String text) {
        JLabel l = UITheme.label(text, UITheme.FONT_TINY, UITheme.TEXT_MUTED);
        l.setBorder(UITheme.padding(14, 2, 6, 0));
        return l;
    }

    private static <T extends javax.swing.JComponent> T left(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }
}
