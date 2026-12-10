package com.twomuchdrama.ui;

import com.twomuchdrama.database.DatabaseConnection;
import com.twomuchdrama.database.DatabaseInitializer;
import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.exception.ValidationException;
import com.twomuchdrama.model.User;
import com.twomuchdrama.service.AuthService;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.ModernPasswordField;
import com.twomuchdrama.ui.components.ModernTextField;
import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;

public class LoginFrame extends AuthFrame {
    private static boolean databaseReady = false;

    private ModernTextField identifierField;
    private ModernPasswordField passwordField;
    private ModernButton loginButton;
    private ModernButton demoButton;
    private JLabel errorLabel;
    private JLabel statusLabel;
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        super("Sign in");
        if (databaseReady) {
            setReady(true, " ");
        } else {
            connectToDatabase();
        }
    }

    public LoginFrame(String username) {
        this();
        identifierField.setText(username);
        passwordField.requestFocusInWindow();
    }

    @Override
    protected JComponent buildForm() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = UITheme.label("Welcome back", UITheme.FONT_TITLE, UITheme.OFF_WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);
        form.add(Box.createVerticalStrut(6));
        JLabel sub = UITheme.label("Sign in to continue your drama journey.", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(14));

        form.add(fieldLabel("USERNAME OR EMAIL"));
        identifierField = full(new ModernTextField("e.g. demo or demo@twomuchdrama.com"));
        form.add(identifierField);
        form.add(fieldLabel("PASSWORD"));
        passwordField = full(new ModernPasswordField("Your password"));
        form.add(passwordField);

        errorLabel = errorLabel();
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(14));

        loginButton = full(new ModernButton("Sign in"));
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> attemptLogin());
        form.add(loginButton);
        form.add(Box.createVerticalStrut(10));

        demoButton = full(new ModernButton("Try the demo account", ModernButton.Style.OUTLINE));
        demoButton.addActionListener(e -> {
            identifierField.setText(DatabaseInitializer.DEMO_USERNAME);
            passwordField.setText(DatabaseInitializer.DEMO_PASSWORD);
            attemptLogin();
        });
        form.add(demoButton);
        form.add(Box.createVerticalStrut(18));
        form.add(divider());
        form.add(Box.createVerticalStrut(16));
        form.add(linkRow("New to TwoMuchDrama?", "Create an account", this::openRegister));
        form.add(Box.createVerticalStrut(14));

        JPanel statusRow = new JPanel(new GridLayout(1, 1));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel = UITheme.label("Connecting to database…", UITheme.FONT_SMALL, UITheme.TEXT_DIM);
        statusRow.add(statusLabel);
        form.add(statusRow);

        identifierField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> attemptLogin());
        setReady(false, "Connecting to database…");
        return form;
    }

    private void connectToDatabase() {
        setReady(false, "Connecting to database…");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                DatabaseConnection.testConnection();
                DatabaseInitializer.initialize();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    databaseReady = true;
                    setReady(true, "● Connected to MySQL");
                    statusLabel.setForeground(UITheme.SUCCESS);
                    identifierField.requestFocusInWindow();
                } catch (InterruptedException | ExecutionException ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    setReady(false, "● Database unavailable — click to retry");
                    statusLabel.setForeground(UITheme.DANGER);
                    statusLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                    statusLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                        @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                            if (!databaseReady) connectToDatabase();
                        }
                    });
                    Dialogs.error(LoginFrame.this, "Cannot reach MySQL", cause.getMessage());
                }
            }
        }.execute();
    }

    private void setReady(boolean ready, String status) {
        loginButton.setEnabled(ready);
        demoButton.setEnabled(ready);
        statusLabel.setText(status);
    }

    private void attemptLogin() {
        if (!databaseReady) return;
        errorLabel.setText(" ");
        try {
            User user = authService.login(identifierField.getText(), passwordField.getPasswordText());
            DashboardFrame dashboard = new DashboardFrame(user, authService);
            dashboard.setVisible(true);
            dispose();
        } catch (ValidationException ex) {
            errorLabel.setText(ex.getMessage());
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        } catch (DataAccessException ex) {
            Dialogs.error(this, "Database error", ex.getMessage());
        }
    }

    private void openRegister() {
        RegisterFrame register = new RegisterFrame();
        register.setBounds(getBounds());
        register.setExtendedState(getExtendedState());
        register.setVisible(true);
        dispose();
    }
}
