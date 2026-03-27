package gui;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Simple placeholder support for Swing text components (no external deps).
 * Works with both {@link JTextField} and {@link JPasswordField}.
 */
public final class PlaceholderUtil {
    private static final Color PLACEHOLDER_FOREGROUND = new Color(130, 130, 130);

    private PlaceholderUtil() {}

    public static void setPlaceholder(JTextComponent field, String placeholder) {
        if (field == null) return;

        field.putClientProperty("placeholderText", placeholder);
        field.putClientProperty("originalForeground", field.getForeground());
        field.putClientProperty("placeholderForeground", PLACEHOLDER_FOREGROUND);

        if (field instanceof JPasswordField pf) {
            field.putClientProperty("originalEchoChar", pf.getEchoChar());
            pf.setEchoChar((char) 0); // show placeholder plainly
        }

        field.putClientProperty("isPlaceholderActive", Boolean.TRUE);
        field.setForeground(PLACEHOLDER_FOREGROUND);
        field.setText(placeholder);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                boolean active = Boolean.TRUE.equals(field.getClientProperty("isPlaceholderActive"));
                if (!active) return;

                field.setText("");
                field.setForeground((Color) field.getClientProperty("originalForeground"));

                if (field instanceof JPasswordField pf) {
                    Character originalEcho = (Character) field.getClientProperty("originalEchoChar");
                    if (originalEcho != null) pf.setEchoChar(originalEcho);
                }

                field.putClientProperty("isPlaceholderActive", Boolean.FALSE);
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText() != null && !field.getText().isEmpty()) return;

                field.setForeground((Color) field.getClientProperty("placeholderForeground"));
                field.setText(placeholder);
                field.putClientProperty("isPlaceholderActive", Boolean.TRUE);

                if (field instanceof JPasswordField pf) {
                    pf.setEchoChar((char) 0);
                }
            }
        });
    }

    public static void resetToPlaceholder(JTextComponent field) {
        if (field == null) return;

        String placeholder = (String) field.getClientProperty("placeholderText");
        Color placeholderForeground = (Color) field.getClientProperty("placeholderForeground");
        if (placeholder == null) placeholder = "";
        if (placeholderForeground == null) placeholderForeground = PLACEHOLDER_FOREGROUND;

        field.setForeground(placeholderForeground);
        field.setText(placeholder);
        field.putClientProperty("isPlaceholderActive", Boolean.TRUE);

        if (field instanceof JPasswordField pf) {
            pf.setEchoChar((char) 0);
        }
    }
}

