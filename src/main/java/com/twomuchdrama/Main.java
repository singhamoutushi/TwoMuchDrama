package com.twomuchdrama;

import com.twomuchdrama.ui.LoginFrame;
import com.twomuchdrama.util.UITheme;

import javax.swing.SwingUtilities;

public class Main {
    public static final String APP_NAME = "TwoMuchDrama";
    public static final String TAGLINE = "Too many dramas, never enough time.";
    public static final String VERSION = "1.0.0";

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            UITheme.install();
            new LoginFrame().setVisible(true);
        });
    }
}
