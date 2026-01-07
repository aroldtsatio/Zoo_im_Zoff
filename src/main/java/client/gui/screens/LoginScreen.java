package client.gui.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import client.Client;
import client.gui.NavigationController;
import client.gui.ScreenID;
import client.gui.UIConfig;

public class LoginScreen extends GameScreen {
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JLabel statusLabel;

    public LoginScreen(NavigationController controller, Client client) {
        super(controller);
        
        // 1. Setup the main layout of this Screen (The Background)
        this.setLayout(new BorderLayout());
        
        GradientPanel background = new GradientPanel(
                new Color(18, 42, 120),
                new Color(52, 98, 170)
        );
        background.setLayout(new GridBagLayout());
        background.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 2. Create the "Card"
        RoundedPanel card = new RoundedPanel(22, new Color(255, 255, 255, 245));
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Header Section
        JLabel title = new JLabel("Anmelden");
        title.setFont(UIConfig.TITLE_FONT);
        title.setForeground(new Color(20, 28, 35));

        JLabel subtitle = new JLabel("Willkommen bei Zoff im Zoo!");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(90, 100, 112));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        // Form Section
        this.usernameField = new JTextField();
        this.passwordField = new JPasswordField();
        
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        c.gridx = 0; c.gridy = 0;
        form.add(createLabel("Benutzername", UIConfig.MAIN_FONT), c);
        c.gridy = 1;
        form.add(usernameField, c);
        c.gridy = 2;
        form.add(createLabel("Passwort", UIConfig.MAIN_FONT), c);
        c.gridy = 3;
        form.add(passwordField, c);

        // Bottom Section (Buttons & Status)
        this.statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(170, 0, 0));

        JButton loginButton = primaryButton("Login", UIConfig.MAIN_FONT);
        JButton registerButton = secondaryButton("Registrieren", UIConfig.MAIN_FONT);
        JButton cancelButton = secondaryButton("Beenden", UIConfig.MAIN_FONT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(registerButton);
        buttons.add(loginButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        // 3. Assemble the Card
        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        // 4. Final Assembly
        background.add(card, new GridBagConstraints());
        this.add(background, BorderLayout.CENTER);

        // 5. Action Listeners
        cancelButton.addActionListener(e -> System.exit(0));
        
        registerButton.addActionListener(e -> {
            this.controller.showScreen(ScreenID.REGISTER);
        });

        loginButton.addActionListener(e -> handleLogin(client));
        usernameField.addActionListener(e -> handleLogin(client));
        passwordField.addActionListener(e -> handleLogin(client));
    }

    private void handleLogin(Client client) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Eingabe unvollständig!");
            return;
        }

        // Connect logic
        if (client.login(username, password)) {
            statusLabel.setText("Logging in ...");
        } else {
            statusLabel.setText("Verbindung zum Server fehlgeschlagen.");
        }
    }

    private static JLabel createLabel(String text, Font font) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(new Color(45, 55, 65));
        return l;
    }

    // Helper methods for Buttons
    private static JButton primaryButton(String text, Font font) {
        JButton b = new JButton(text);
        b.setFont(font);
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.setBackground(new Color(35, 125, 220));
        b.setForeground(Color.WHITE);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 36));
        return b;
    }

    private static JButton secondaryButton(String text, Font font) {
        JButton b = new JButton(text);
        b.setFont(font);
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 36));
        return b;
    }

    // --- Static Inner Classes ---
    static class GradientPanel extends JPanel {
        private final Color top, bottom;
        GradientPanel(Color top, Color bottom) { this.top = top; this.bottom = bottom; }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    static class RoundedPanel extends JPanel {
        private final int radius; private final Color fill;
        RoundedPanel(int radius, Color fill) { this.radius = radius; this.fill = fill; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
        }
    }

    public void onConnect() {
        controller.showScreen(ScreenID.GAMETABLE);
    }
}