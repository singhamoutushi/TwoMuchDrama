package com.twomuchdrama.ui;

import com.twomuchdrama.exception.DataAccessException;
import com.twomuchdrama.exception.ValidationException;
import com.twomuchdrama.model.ContentType;
import com.twomuchdrama.model.User;
import com.twomuchdrama.model.WatchStatus;
import com.twomuchdrama.ui.components.Dialogs;
import com.twomuchdrama.ui.components.ModernButton;
import com.twomuchdrama.ui.components.ModernPasswordField;
import com.twomuchdrama.ui.components.ModernTextField;
import com.twomuchdrama.ui.components.RoundedPanel;
import com.twomuchdrama.util.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;

public class ProfilePanel extends BasePage {
    private final JLabel nameLabel = UITheme.label(" ", UITheme.FONT_TITLE, UITheme.OFF_WHITE);
    private final JLabel handleLabel = UITheme.label(" ", UITheme.FONT_BODY, UITheme.DUSTY_PINK);
    private final JLabel emailLabel = UITheme.label(" ", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
    private final JLabel statsLabel = UITheme.label(" ", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
    private final ModernTextField fullNameField = new ModernTextField("Full name");
    private final ModernTextField usernameField = new ModernTextField("Username");
    private final ModernTextField emailField = new ModernTextField("Email");
    private final ModernPasswordField currentPw = new ModernPasswordField("Current password");
    private final ModernPasswordField newPw = new ModernPasswordField("New password");
    private final ModernPasswordField confirmPw = new ModernPasswordField("Confirm new password");
    private final AvatarCircle avatar = new AvatarCircle();

    public ProfilePanel(DashboardFrame app) {
        super(app, new BorderLayout());
        ScrollablePanel body = new ScrollablePanel(null);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(UITheme.padding(4, 32, 30, 32));

        RoundedPanel header = new RoundedPanel(new BorderLayout(24, 0), UITheme.BURGUNDY, 24);
        header.setGradientEnd(UITheme.WINE);
        header.setBorder(UITheme.padding(24, 28, 24, 28));
        header.add(avatar, BorderLayout.WEST);
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.add(Box.createVerticalGlue());
        info.add(left(nameLabel));
        info.add(left(handleLabel));
        info.add(Box.createVerticalStrut(4));
        info.add(left(emailLabel));
        info.add(Box.createVerticalStrut(8));
        info.add(left(statsLabel));
        info.add(Box.createVerticalGlue());
        header.add(info, BorderLayout.CENTER);
        ModernButton logout = new ModernButton("⎋  Log out", ModernButton.Style.SECONDARY);
        logout.addActionListener(e -> app.logout());
        JPanel lw = new JPanel(new java.awt.GridBagLayout());
        lw.setOpaque(false);
        lw.add(logout);
        header.add(lw, BorderLayout.EAST);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        body.add(left(header));
        body.add(Box.createVerticalStrut(20));

        JPanel forms = new JPanel(new GridLayout(1, 2, 18, 0));
        forms.setOpaque(false);
        forms.add(profileForm());
        forms.add(passwordForm());
        forms.setMaximumSize(new Dimension(Integer.MAX_VALUE, 380));
        body.add(left(forms));
        body.add(Box.createVerticalGlue());
        add(UITheme.scroll(body), BorderLayout.CENTER);
    }

    private JComponent profileForm() {
        RoundedPanel card = formCard("Personal information", "Update how you appear in TwoMuchDrama.");
        addField(card, "FULL NAME", fullNameField);
        addField(card, "USERNAME", usernameField);
        addField(card, "EMAIL", emailField);
        card.add(Box.createVerticalStrut(16));
        ModernButton save = new ModernButton("Save changes");
        save.addActionListener(e -> saveProfile());
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.add(save);
        card.add(left(row));
        return card;
    }

    private JComponent passwordForm() {
        RoundedPanel card = formCard("Change password", "Passwords are stored as salted PBKDF2 hashes.");
        addField(card, "CURRENT PASSWORD", currentPw);
        addField(card, "NEW PASSWORD", newPw);
        addField(card, "CONFIRM NEW PASSWORD", confirmPw);
        card.add(Box.createVerticalStrut(16));
        ModernButton save = new ModernButton("Update password", ModernButton.Style.OUTLINE);
        save.addActionListener(e -> changePassword());
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.add(save);
        card.add(left(row));
        return card;
    }

    private RoundedPanel formCard(String title, String subtitle) {
        RoundedPanel card = new RoundedPanel(null, UITheme.SURFACE, 20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(UITheme.padding(22, 24, 22, 24));
        card.add(left(UITheme.label(title, UITheme.FONT_SUBTITLE, UITheme.OFF_WHITE)));
        card.add(Box.createVerticalStrut(4));
        card.add(left(UITheme.label(subtitle, UITheme.FONT_SMALL, UITheme.TEXT_MUTED)));
        return card;
    }

    private void addField(JPanel card, String label, JComponent field) {
        JLabel l = UITheme.label(label, UITheme.FONT_TINY, UITheme.TEXT_MUTED);
        l.setBorder(UITheme.padding(14, 2, 6, 0));
        card.add(left(l));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        card.add(left(field));
    }

    @Override
    public void refreshData() {
        User u = app.getUser();
        nameLabel.setText(u.getFullName());
        nameLabel.setFont(UITheme.fit(UITheme.FONT_TITLE, u.getFullName()));
        handleLabel.setText("@" + u.getUsername());
        emailLabel.setText(u.getEmail() + "  ·  member since " + u.getMemberSince());
        var wl = app.getWatchlist();
        statsLabel.setText(wl.size() + " titles tracked  ·  " + wl.count(ContentType.DRAMA) + " K-Dramas  ·  "
                + wl.count(ContentType.MOVIE) + " K-Movies  ·  " + wl.countByStatus().get(WatchStatus.COMPLETED) + " completed");
        statsLabel.setForeground(new java.awt.Color(0xF0D3DA));
        fullNameField.setText(u.getFullName());
        usernameField.setText(u.getUsername());
        emailField.setText(u.getEmail());
        avatar.repaint();
    }

    private void saveProfile() {
        try {
            app.getAuthService().updateProfile(app.getUser(), fullNameField.getText(), usernameField.getText(), emailField.getText());
            refreshData();
            app.refreshUserDisplay();
            Dialogs.success(this, "Profile updated", "Your personal information has been saved.");
        } catch (ValidationException ex) {
            Dialogs.error(this, "Cannot save profile", ex.getMessage());
        } catch (DataAccessException ex) {
            Dialogs.error(this, "Database error", ex.getMessage());
        }
    }

    private void changePassword() {
        try {
            app.getAuthService().changePassword(app.getUser(), currentPw.getPasswordText(),
                    newPw.getPasswordText(), confirmPw.getPasswordText());
            currentPw.setText("");
            newPw.setText("");
            confirmPw.setText("");
            Dialogs.success(this, "Password changed", "Use your new password the next time you sign in.");
        } catch (ValidationException ex) {
            Dialogs.error(this, "Cannot change password", ex.getMessage());
        } catch (DataAccessException ex) {
            Dialogs.error(this, "Database error", ex.getMessage());
        }
    }

    private final class AvatarCircle extends JComponent {
        AvatarCircle() {
            setPreferredSize(new Dimension(96, 96));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = UITheme.smooth(g);
            int size = Math.min(getWidth(), getHeight());
            int y = (getHeight() - size) / 2;
            g2.setPaint(new GradientPaint(0, 0, UITheme.DUSTY_PINK, size, size, UITheme.WINE_BRIGHT));
            g2.fillOval(0, y, size, size);
            g2.setColor(UITheme.BLACK);
            g2.fillOval(4, y + 4, size - 8, size - 8);
            String initials = app.getUser().getInitials();
            g2.setFont(UITheme.fit(UITheme.font(Font.BOLD, 30f), initials));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(UITheme.OFF_WHITE);
            g2.drawString(initials, (size - fm.stringWidth(initials)) / 2, y + (size - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
