package com.twomuchdrama.ui;

import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.exception.ValidationException;
import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.Drama;
import com.twomuchdrama.model.Entertainment;
import com.twomuchdrama.model.EpisodeTrackable;
import com.twomuchdrama.model.Movie;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.service.WatchlistService;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.ModernTextField;
import com.twomuchdrama.ui.components.PosterPanel;
import com.twomuchdrama.ui.components.RatingSelector;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.ui.components.StyledComboBox;
import com.twomuchdrama.util.PosterStore;
import com.twomuchdrama.util.UITheme;
import com.twomuchdrama.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.time.Year;
import java.util.Optional;
import java.util.TreeSet;

public class AddContentDialog extends JDialog {
    private static final String[] DEFAULT_GENRES = {
            "Action", "Comedy", "Coming-of-Age", "Crime", "Drama", "Family", "Fantasy", "Historical", "Horror",
            "Legal", "Medical", "Melodrama", "Mystery", "Romance", "Romantic Comedy", "Sci-Fi", "Slice of Life", "Thriller"
    };

    private final DashboardFrame app;
    private final WatchlistEntry entry;
    private final boolean catalogLocked;

    private ContentType type = ContentType.DRAMA;
    private final ModernTextField titleField = new ModernTextField("e.g. Lovely Runner");
    private final ModernTextField koreanField = new ModernTextField("e.g. 선재 업고 튀어");
    private final ModernTextField englishField = new ModernTextField("Defaults to the title");
    private final StyledComboBox<String> genreBox;
    private final ModernTextField yearField = new ModernTextField(String.valueOf(Year.now().getValue()));
    private final ModernTextField episodesField = new ModernTextField("e.g. 16");
    private final ModernTextField runtimeField = new ModernTextField("Minutes, e.g. 120");
    private final ModernTextField watchedField = new ModernTextField("0");
    private final StyledComboBox<WatchStatus> statusBox = new StyledComboBox<>(WatchStatus.values());
    private final RatingSelector ratingSelector = new RatingSelector(0);
    private final JTextArea descriptionArea = new JTextArea(4, 30);
    private final ModernTextField posterField = new ModernTextField("Optional — choose an image");
    private final ModernButton dramaButton = new ModernButton("▣  K-Drama", ModernButton.Style.SECONDARY);
    private final ModernButton movieButton = new ModernButton("◉  K-Movie", ModernButton.Style.SECONDARY);
    private final CardLayout lengthCards = new CardLayout();
    private final JPanel lengthPanel = new JPanel(lengthCards);
    private final JPanel watchedPanel = new JPanel(new BorderLayout());
    private final PosterPanel preview = new PosterPanel(null, 220, 316);
    private final JLabel errorLabel = UITheme.label(" ", UITheme.FONT_SMALL, UITheme.DANGER);

    public AddContentDialog(DashboardFrame app, WatchlistEntry entry) {
        super(app, entry == null ? "Add New Content" : "Edit " + entry.getContent().getTitle(), true);
        this.app = app;
        this.entry = entry;
        this.catalogLocked = entry != null && !entry.getContent().isOwnedBy(app.getUser().getId());

        TreeSet<String> genres = new TreeSet<>(java.util.Arrays.asList(DEFAULT_GENRES));
        try {
            genres.addAll(app.getWatchlistService().getGenres());
        } catch (DataAccessException ignored) {
        }
        genreBox = new StyledComboBox<>(genres.toArray(new String[0]));
        genreBox.setEditable(true);
        styleComboEditor(genreBox);

        JPanel root = new JPanel(new BorderLayout(24, 16));
        root.setBackground(UITheme.CHARCOAL);
        root.setBorder(UITheme.padding(26, 28, 20, 28));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildPreviewColumn(), BorderLayout.WEST);
        JScrollPane formScroll = UITheme.scroll(buildForm());
        formScroll.getViewport().setBackground(UITheme.CHARCOAL);
        root.add(formScroll, BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);
        setContentPane(root);

        if (entry != null) fillFromEntry(entry);
        else {
            statusBox.setSelectedItem(WatchStatus.PLAN_TO_WATCH);
            genreBox.setSelectedItem("Romance");
            yearField.setText(String.valueOf(Year.now().getValue()));
        }
        setType(type);
        updatePreview();

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(1000, 760);
        setMinimumSize(new Dimension(860, 600));
        setLocationRelativeTo(app);
    }

    private JComponent buildHeader() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(left(UITheme.label(entry == null ? "Add New Content" : "Edit Content", UITheme.FONT_TITLE, UITheme.OFF_WHITE)));
        p.add(Box.createVerticalStrut(4));
        String sub = entry == null ? "Track a new Korean drama or movie. Fields marked * are required."
                : catalogLocked ? "This is a shared catalogue title — its details are read-only. You can change your status, progress and rating."
                : "Update the details of a title you added.";
        p.add(left(UITheme.label(sub, UITheme.FONT_BODY, catalogLocked ? UITheme.GOLD : UITheme.TEXT_MUTED)));
        return p;
    }

    private JComponent buildPreviewColumn() {
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(left(UITheme.label("POSTER PREVIEW", UITheme.FONT_TINY, UITheme.TEXT_MUTED)));
        col.add(Box.createVerticalStrut(8));
        preview.setAlignmentX(Component.LEFT_ALIGNMENT);
        preview.setMaximumSize(new Dimension(220, 316));
        col.add(preview);
        col.add(Box.createVerticalStrut(12));
        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        buttons.setOpaque(false);
        ModernButton browse = new ModernButton("Choose image", ModernButton.Style.OUTLINE);
        browse.addActionListener(e -> choosePoster());
        ModernButton clear = new ModernButton("Remove", ModernButton.Style.GHOST);
        clear.addActionListener(e -> {
            posterField.setText("");
            updatePreview();
        });
        browse.setEnabled(!catalogLocked);
        clear.setEnabled(!catalogLocked);
        buttons.add(browse);
        buttons.add(clear);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(220, 40));
        col.add(buttons);
        col.add(Box.createVerticalStrut(8));
        JLabel tip = UITheme.label("<html><body style='width:200px'>Without an image, a poster is generated from the title.</body></html>",
                UITheme.FONT_SMALL, UITheme.TEXT_DIM);
        col.add(left(tip));
        col.add(Box.createVerticalGlue());
        return col;
    }

    private JComponent buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UITheme.CHARCOAL);
        form.setBorder(UITheme.padding(0, 0, 0, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 12);
        int row = 0;

        addFull(form, c, row++, "TITLE *", titleField);
        addPair(form, c, row++, "KOREAN TITLE", koreanField, "ENGLISH TITLE", englishField);

        JPanel typeToggle = new JPanel(new GridLayout(1, 2, 8, 0));
        typeToggle.setOpaque(false);
        dramaButton.addActionListener(e -> setType(ContentType.DRAMA));
        movieButton.addActionListener(e -> setType(ContentType.MOVIE));
        typeToggle.add(dramaButton);
        typeToggle.add(movieButton);
        addPair(form, c, row++, "CONTENT TYPE *", typeToggle, "GENRE *", genreBox);

        lengthPanel.setOpaque(false);
        lengthPanel.add(field("NUMBER OF EPISODES *", episodesField), ContentType.DRAMA.name());
        lengthPanel.add(field("RUNTIME (MINUTES) *", runtimeField), ContentType.MOVIE.name());
        c.gridy = row++;
        c.gridx = 0;
        c.gridwidth = 1;
        form.add(field("RELEASE YEAR *", yearField), c);
        c.gridx = 1;
        form.add(lengthPanel, c);

        watchedPanel.setOpaque(false);
        watchedPanel.add(field("EPISODES WATCHED", watchedField), BorderLayout.CENTER);
        c.gridy = row++;
        c.gridx = 0;
        form.add(field("WATCHING STATUS *", statusBox), c);
        c.gridx = 1;
        form.add(watchedPanel, c);

        addFull(form, c, row++, "PERSONAL RATING (1–10)", ratingSelector);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBackground(UITheme.SURFACE);
        descriptionArea.setForeground(UITheme.OFF_WHITE);
        descriptionArea.setCaretColor(UITheme.DUSTY_PINK);
        descriptionArea.setFont(UITheme.FONT_BODY);
        descriptionArea.setBorder(UITheme.padding(10, 12, 10, 12));
        RoundedPanel descWrap = new RoundedPanel(new BorderLayout(), UITheme.SURFACE, 14);
        descWrap.setBorderColor(UITheme.BORDER);
        JScrollPane ds = UITheme.scroll(descriptionArea);
        ds.getViewport().setBackground(UITheme.SURFACE);
        ds.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        ds.setOpaque(false);
        descWrap.add(ds);
        descWrap.setPreferredSize(new Dimension(300, 110));
        addFull(form, c, row++, "DESCRIPTION", descWrap);

        posterField.setEditable(false);
        addFull(form, c, row++, "POSTER IMAGE PATH (OPTIONAL)", posterField);

        c.gridy = row;
        c.weighty = 1;
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        form.add(filler, c);

        DocumentListener live = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updatePreview(); }
            @Override public void removeUpdate(DocumentEvent e) { updatePreview(); }
            @Override public void changedUpdate(DocumentEvent e) { updatePreview(); }
        };
        titleField.getDocument().addDocumentListener(live);
        koreanField.getDocument().addDocumentListener(live);
        yearField.getDocument().addDocumentListener(live);
        statusBox.addActionListener(e -> {
            if (statusBox.getSelected() == WatchStatus.COMPLETED && type == ContentType.DRAMA && !episodesField.getText().isBlank()) {
                watchedField.setText(episodesField.getText().trim());
            }
        });

        if (catalogLocked) {
            for (JComponent comp : new JComponent[]{titleField, koreanField, englishField, genreBox, yearField,
                    episodesField, runtimeField, dramaButton, movieButton}) {
                comp.setEnabled(false);
            }
            descriptionArea.setEditable(false);
            descriptionArea.setForeground(UITheme.TEXT_MUTED);
        }
        return form;
    }

    private JComponent buildFooter() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(errorLabel, BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        ModernButton cancel = new ModernButton("Cancel", ModernButton.Style.GHOST);
        cancel.addActionListener(e -> dispose());
        ModernButton save = new ModernButton(entry == null ? "＋  Add to Watchlist" : "Save Changes");
        save.addActionListener(e -> save());
        buttons.add(cancel);
        buttons.add(save);
        p.add(buttons, BorderLayout.EAST);
        getRootPane().setDefaultButton(save);
        return p;
    }

    private void addFull(JPanel form, GridBagConstraints c, int row, String label, JComponent comp) {
        c.gridy = row;
        c.gridx = 0;
        c.gridwidth = 2;
        form.add(field(label, comp), c);
        c.gridwidth = 1;
    }

    private void addPair(JPanel form, GridBagConstraints c, int row, String l1, JComponent c1, String l2, JComponent c2) {
        c.gridy = row;
        c.gridx = 0;
        c.gridwidth = 1;
        form.add(field(l1, c1), c);
        c.gridx = 1;
        form.add(field(l2, c2), c);
    }

    private static JPanel field(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setBorder(UITheme.padding(12, 0, 0, 0));
        p.add(UITheme.label(label, UITheme.FONT_TINY, UITheme.TEXT_MUTED), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static <T extends JComponent> T left(T c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private static void styleComboEditor(StyledComboBox<String> box) {
        Component ed = box.getEditor().getEditorComponent();
        if (ed instanceof JTextField tf) {
            tf.setOpaque(false);
            tf.setBorder(UITheme.padding(0, 6, 0, 0));
            tf.setForeground(UITheme.OFF_WHITE);
            tf.setCaretColor(UITheme.DUSTY_PINK);
            tf.setFont(UITheme.FONT_BODY);
            tf.setSelectionColor(UITheme.WINE);
        }
    }

    private void setType(ContentType newType) {
        this.type = newType;
        dramaButton.setHighlighted(newType == ContentType.DRAMA);
        movieButton.setHighlighted(newType == ContentType.MOVIE);
        lengthCards.show(lengthPanel, newType.name());
        watchedPanel.setVisible(newType == ContentType.DRAMA);
        updatePreview();
    }

    private void fillFromEntry(WatchlistEntry e) {
        Entertainment c = e.getContent();
        titleField.setText(c.getTitle());
        koreanField.setText(c.getKoreanTitle());
        englishField.setText(c.getEnglishTitle().equals(c.getTitle()) ? "" : c.getEnglishTitle());
        genreBox.setSelectedItem(c.getGenre());
        yearField.setText(String.valueOf(c.getReleaseYear()));
        descriptionArea.setText(c.getDescription());
        descriptionArea.setFont(UITheme.fit(UITheme.FONT_BODY, c.getDescription()));
        posterField.setText(c.getPosterPath() == null ? "" : c.getPosterPath());

        if (c instanceof Drama d) {
            type = ContentType.DRAMA;
            episodesField.setText(String.valueOf(d.getTotalEpisodes()));
            watchedField.setText(String.valueOf(e.getWatchedEpisodes()));
        } else if (c instanceof Movie m) {
            type = ContentType.MOVIE;
            runtimeField.setText(String.valueOf(m.getRuntimeMinutes()));
        }
        statusBox.setSelectedItem(e.getStatus());
        ratingSelector.setValue(e.getRatingValue());
    }

    private void choosePoster() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a poster image");
        chooser.setFileFilter(new FileNameExtensionFilter("Images (PNG, JPG, GIF, BMP)", "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        try {
            String stored = PosterStore.importPoster(file);
            posterField.setText(stored);
            updatePreview();
        } catch (IOException ex) {
            Dialogs.error(this, "Cannot use this image", ex.getMessage());
        }
    }

    private void updatePreview() {
        String title = titleField.getText().isBlank() ? "New Title" : titleField.getText();
        int year;
        try {
            year = Integer.parseInt(yearField.getText().trim());
            if (year < Entertainment.MIN_YEAR || year > Year.now().getValue() + 5) year = Year.now().getValue();
        } catch (NumberFormatException e) {
            year = Year.now().getValue();
        }
        Entertainment temp = type == ContentType.DRAMA
                ? new Drama(title, koreanField.getText(), "Drama", year, 16)
                : new Movie(title, koreanField.getText(), "Drama", year, 120);
        temp.setPosterPath(posterField.getText());
        preview.setContent(temp);
    }

    private Entertainment buildContent() throws ValidationException {
        ValidationUtil.require(titleField.getText(), "Title");
        String genre = genreBox.getEditor().getItem() == null ? "" : genreBox.getEditor().getItem().toString();
        ValidationUtil.require(genre, "Genre");
        int maxYear = Year.now().getValue() + 5;
        int year = ValidationUtil.parseInt(yearField.getText(), "Release year", Entertainment.MIN_YEAR, maxYear);
        Entertainment content;
        try {
            if (type == ContentType.DRAMA) {
                int eps = ValidationUtil.parseInt(episodesField.getText(), "Number of episodes", 1, Drama.MAX_EPISODES);
                content = new Drama(titleField.getText(), koreanField.getText(), englishField.getText(), genre, year, eps,
                        descriptionArea.getText());
            } else {
                int runtime = ValidationUtil.parseInt(runtimeField.getText(), "Runtime", 1, Movie.MAX_RUNTIME);
                content = new Movie(titleField.getText(), koreanField.getText(), englishField.getText(), genre, year, runtime,
                        descriptionArea.getText());
            }
            content.setPosterPath(posterField.getText());
        } catch (IllegalArgumentException ex) {
            throw new ValidationException(ex.getMessage());
        }
        return content;
    }

    private int readWatched(Entertainment content) throws ValidationException {
        if (!(content instanceof EpisodeTrackable t)) return 0;
        if (watchedField.getText().isBlank()) return 0;
        return ValidationUtil.parseInt(watchedField.getText(), "Episodes watched", 0, t.getTotalEpisodes());
    }

    private void save() {
        errorLabel.setText(" ");
        WatchlistService service = app.getWatchlistService();
        try {
            Entertainment content = catalogLocked ? entry.getContent() : buildContent();
            WatchStatus status = statusBox.getSelected();
            int watched = readWatched(content);
            int rating = ratingSelector.getValue();

            if (entry != null) {
                service.updateEntry(entry, content, status, watched, rating);
                app.reload();
                dispose();
                return;
            }

            Optional<Entertainment> existing = service.findExisting(content.getTitle(), content.getContentType());
            if (existing.isPresent()) {
                Entertainment found = existing.get();
                if (service.isInWatchlist(found.getId())) {
                    throw new ValidationException("\"" + found.getTitle() + "\" is already in your watchlist.");
                }
                boolean useCatalog = Dialogs.confirm(this, "Found in the catalogue",
                        "\"" + found.getTitle() + "\" (" + found.getReleaseYear() + ") is already in the TwoMuchDrama catalogue. "
                                + "Add the catalogue version to your watchlist with your status and rating?", "Add it", false);
                if (!useCatalog) return;
                service.addCatalogTitle(found, status);
                WatchlistEntry added = service.reload().find(found.getId()).orElseThrow();
                if (rating > 0) service.saveRating(added, rating);
                if (added.isEpisodeTrackable() && status != WatchStatus.COMPLETED && watched > 0) {
                    service.setWatchedEpisodes(added, watched);
                }
            } else {
                service.addNewContent(content, status, watched, rating);
            }
            app.reload();
            dispose();
            WatchStatus finalStatus = WatchlistService.effectiveStatus(content, status, watched);
            Dialogs.success(app, "Added to your watchlist",
                    "\"" + content.getTitle() + "\" was added as " + finalStatus.getDisplayName() + ".");
        } catch (ValidationException ex) {
            errorLabel.setText(ex.getMessage());
            errorLabel.setFont(UITheme.fit(UITheme.FONT_SMALL, ex.getMessage()));
            Dialogs.error(this, "Please check the form", ex.getMessage());
        } catch (DataAccessException ex) {
            Dialogs.error(this, "Database error", ex.getMessage());
        }
    }
}
