package client.gui;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

public class UIConfig {

    public static final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);

    public static final Color PRIMARY_BLUE = new Color(18, 42, 120);
    public static final Color ACCENT_BLUE = new Color(52, 98, 170);
    public static final Color TEXT_DARK = new Color(20, 28, 35);

    // Gemini
    public static void setupGlobalUI() {
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();

            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 12);
        } catch (Exception e) {
            System.err.println("ohne Flatlaf ausführen");
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Apply the font to every possible Swing component
            FontUIResource fontResource = new FontUIResource(MAIN_FONT);
            Enumeration<Object> keys = UIManager.getDefaults().keys();
            
            while (keys.hasMoreElements()) {
                Object key = keys.nextElement();
                Object value = UIManager.get(key);
                if (value instanceof FontUIResource || key.toString().endsWith(".font")) {
                    UIManager.put(key, fontResource);
                }
            }
        } catch (Exception e) {
            System.err.println("Could not set Global UI: " + e.getMessage());
        }
    }
}