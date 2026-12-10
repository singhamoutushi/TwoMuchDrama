package com.twomuchdrama.ui;

import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.exception.ValidationException;
import com.twomuchdrama.model.User;
import com.twomuchdrama.service.AuthService;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.ModernPasswordField;
import com.twomuchdrama.ui.components.ModernTextField;
import com.twomuchdrama.util.UITheme;
import com.twomuchdrama.util.ValidationUtil;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.GridLayout;

public class RegisterFrame extends AuthFrame {
    private ModernTextField fullNameField;
    private ModernTextField usernameField;
    private ModernTextField emailField;
    private ModernPasswordField passwordField;
    private ModernPasswordField confirmField;
    private JLabel errorLabel;
    private JLabel strengthLabel;
    private final AuthService authService = new AuthService();

    public RegisterFrame() {
        super("Create account");
    }

    @Override
    protected JComponent buildForm() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = UITheme.label("Create your account", UITheme.FONT_TITLE, UITheme.OFF_WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);
        form.add(Box.createVerticalStrut(6));
        JLabel sub = UITheme.label("Start tracking your K-Dramas and K-Movies.", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sub);

        form.add(fieldLabel("FULL NAME"));
        fullNameField = full(new ModernTextField("e.g. Kim Ji-woo"));
        form.add(fullNameField);

        JPanel row = new JPanel(new GridLayout(1, 2, 12, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel u = column("USERNAME", usernameField = new ModernTextField("jiwoo_k"));
        JPanel em = column("EMAIL", emailField = new ModernTextField("you@example.com"));
        row.add(u);
        row.add(em);
        row.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        form.add(row);

        form.add(fieldLabel("PASSWORD"));
        passwordField = full(new ModernPasswordField("At least 6 characters, with a number"));
        form.add(passwordField);
        strengthLabel = UITheme.label(" ", UITheme.FONT_SMALL, UITheme.TEXT_DIM);
        strengthLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        strengthLabel.setBorder(UITheme.padding(6, 2, 0, 0));
        form.add(strengthLabel);
        form.add(fieldLabel("CONFIRM PASSWORD"));
        confirmField = full(new ModernPasswordField("Type the password again"));
        form.add(confirmField);

        errorLabel = errorLabel();
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(12));

        ModernButton create = full(new ModernButton("Create account"));
        create.addActionListener(e -> attemptRegister());
        form.add(create);
        form.add(Box.createVerticalStrut(16));
        form.add(linkRow("Already have an account?", "Sign in", () -> backToLogin(null)));

        passwordField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void update() {
                String p = passwordField.getPasswordText();
                if (p.isEmpty()) {
                    strengthLabel.setText(" ");
                } else if (ValidationUtil.isStrongPassword(p)) {
                    strengthLabel.setText(p.length() >= 10 ? "✓ Strong password" : "✓ Good password");
                    strengthLabel.setForeground(UITheme.SUCCESS);
                } else {
                    strengthLabel.setText("Needs 6+ characters including a letter and a number");
                    strengthLabel.setForeground(UITheme.GOLD);
                }
                strengthLabel.setFont(UITheme.fit(UITheme.FONT_SMALL, strengthLabel.getText()));
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });
        confirmField.addActionListener(e -> attemptRegister());
        return form;
    }

    private JPanel column(String label, ModernTextField field) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(fieldLabel(label));
        p.add(full(field));
        return p;
    }

    private void attemptRegister() {
        errorLabel.setText(" ");
        try {
            User user = authService.register(fullNameField.getText(), usernameField.getText(), emailField.getText(),
                    passwordField.getPasswordText(), confirmField.getPasswordText());
            Dialogs.success(this, "Welcome, " + user.getFirstName() + "!",
                    "Your account has been created. Sign in to start building your watchlist.");
            backToLogin(user.getUsername());
        } catch (ValidationException ex) {
            errorLabel.setText(ex.getMessage());
            errorLabel.setFont(UITheme.fit(UITheme.FONT_SMALL, ex.getMessage()));
        } catch (DataAccessException ex) {
            Dialogs.error(this, "Database error", ex.getMessage());
        }
    }

    private void backToLogin(String username) {
        LoginFrame login = username == null ? new LoginFrame() : new LoginFrame(username);
        login.setBounds(getBounds());
        login.setExtendedState(getExtendedState());
        login.setVisible(true);
        dispose();
    }
}
