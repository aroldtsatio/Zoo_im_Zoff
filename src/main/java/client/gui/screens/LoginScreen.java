package client.gui.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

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
        
        GradientPanel background = new GradientPanel(UIConfig.PRIMARY_BLUE, UIConfig.ACCENT_BLUE);
        background.setLayout(new GridBagLayout());
        background.setBorder(new EmptyBorder(20, 20, 20, 20));

        // 2. Create the "Card"
        RoundedPanel card = new RoundedPanel(22, new Color(255, 255, 255, 245));
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Header Section
        JLabel title = new JLabel("Anmelden");
        title.setFont(UIConfig.TITLE_FONT);
        title.setForeground(UIConfig.TEXT_DARK);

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

        JButton loginButton = primaryButton("Login");
        JButton registerButton = secondaryButton("Registrieren");
        JButton exitButton = secondaryButton("Beenden");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(exitButton);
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
        exitButton.addActionListener(e -> System.exit(0));
        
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

        if (client.login(username, password)) {
            statusLabel.setText("Verbindung wird hergestellt...");
            
            // Wait 1 second for visual feedback, then switch (MVP Logic)
            // Timer timer = new Timer(1000, e -> {
            //     controller.showScreen(ScreenID.GAMETABLE);
            // });
            // timer.setRepeats(false);
            // timer.start();
            
        } else {
            statusLabel.setText("Verbindung zum Server fehlgeschlagen.");
        }
    }

    public void onConnect() {
        controller.showScreen(ScreenID.LOBBY);
    }

    public void displayError(String message) {
        //SwingUtilities.invokeLater() für richtigen Thread
        javax.swing.SwingUtilities.invokeLater(() -> {
            statusLabel.setText(message);
        });
    }
}