package com.twomuchdrama;

import com.twomuchdrama.ui.LoginFrame;
import com.twomuchdrama.util.UITheme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static final String APP_NAME = "TwoMuchDrama";
    public static final String TAGLINE = "Too many dramas, never enough time.";
    public static final String VERSION = "1.0.0";

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        System.out.println("Launching " + APP_NAME + " v" + VERSION + "...");

        SwingUtilities.invokeLater(() -> {
            try {
                UITheme.install();
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                System.out.println(APP_NAME + " started successfully.");
            } catch (Exception e) {
                System.out.println("Startup error: " + e.getMessage());
                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start " + APP_NAME + ": " + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}

