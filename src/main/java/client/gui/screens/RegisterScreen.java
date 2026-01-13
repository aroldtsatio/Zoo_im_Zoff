package client.gui.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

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

public class RegisterScreen extends GameScreen{
   private final JTextField usernameField;
    private final JPasswordField pw1;
    private final JPasswordField pw2;
    private final JLabel statusLabel;

    public RegisterScreen(NavigationController controller, Client client) {
        super(controller);
        this.setLayout(new BorderLayout());

        // 1. Background
        LoginScreen.GradientPanel background = new LoginScreen.GradientPanel(
                new Color(18, 42, 120),
                new Color(52, 98, 170)
        );
        background.setLayout(new GridBagLayout());

        // 2. Card
        LoginScreen.RoundedPanel card = new LoginScreen.RoundedPanel(22, new Color(255, 255, 255, 245));
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Neues Konto erstellen");
        title.setFont(UIConfig.TITLE_FONT);
        title.setForeground(new Color(20, 28, 35));

        // Form fields
        this.usernameField = new JTextField();
        this.pw1 = new JPasswordField();
        this.pw2 = new JPasswordField();
        this.statusLabel = new JLabel(" ");
        statusLabel.setForeground(new Color(170, 0, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 0, 5, 0);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        c.gridy = 0; form.add(new JLabel("Benutzername"), c);
        c.gridy = 1; form.add(usernameField, c);
        c.gridy = 2; form.add(new JLabel("Passwort"), c);
        c.gridy = 3; form.add(pw1, c);
        c.gridy = 4; form.add(new JLabel("Passwort bestätigen"), c);
        c.gridy = 5; form.add(pw2, c);

        // Buttons
        JButton createBtn = primaryButton("Account erstellen");
        JButton backBtn = secondaryButton("Zurück");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        buttons.add(backBtn);
        buttons.add(createBtn);

        // Assembly
        card.add(title, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(statusLabel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        card.add(bottom, BorderLayout.SOUTH);

        background.add(card, new GridBagConstraints());
        this.add(background, BorderLayout.CENTER);

        // Listeners
        backBtn.addActionListener(e -> controller.showScreen(ScreenID.LOGIN));
        createBtn.addActionListener(e -> handleRegistration(client));
    }

    private void handleRegistration(Client client) {
        String user = usernameField.getText().trim();
        String p1 = new String(pw1.getPassword());
        String p2 = new String(pw2.getPassword());

        if (user.length() < 3 || user.length() > 16) {
            statusLabel.setText("Benutzername soll 3-15 Zeichen haben.");
            return;
        }

        if (p1.length() < 4) {
            statusLabel.setText("Passwort soll mindestens 4 Zeichen haben.");
            return;
        }

        if (user.isEmpty() || p1.isEmpty()) {
            statusLabel.setText("Felder dürfen nicht leer sein.");
            return;
        }
        if (!p1.equals(p2)) {
            statusLabel.setText("Passwörter stimmen nicht überein.");
            return;
        }

        if (client.register(user, p1)) {
            statusLabel.setText("Registering ...");
        } else {
            statusLabel.setText("Verbindung zum Server fehlgeschlagen.");
        }
        System.out.println("Registriere: " + user);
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
