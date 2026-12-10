package com.twomuchdrama.ui.components;

import javax.swing.JPasswordField;
import java.awt.Dimension;
import java.awt.Graphics;

public class ModernPasswordField extends JPasswordField {
    private final String placeholder;

    public ModernPasswordField(String placeholder) {
        this.placeholder = placeholder;
        ModernTextField.setup(this);
        setEchoChar('•');
    }

    @Override
    protected void paintComponent(Graphics g) {
        ModernTextField.paintBackground(this, g);
        super.paintComponent(g);
        ModernTextField.paintOverlay(this, g, placeholder);
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, Math.max(d.height, 42));
    }

    public String getPasswordText() {
        return new String(getPassword());
    }
}
