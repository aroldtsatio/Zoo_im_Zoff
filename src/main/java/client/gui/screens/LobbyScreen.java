package client.gui.screens;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

import client.Client;
import client.gui.NavigationController;
import client.gui.ScreenID;
import client.gui.UIConfig;
import client.gui.panels.NotificationPanel;
import packets.client.pregame.CreateLobbyPacket;
import packets.client.pregame.JoinLobbyPacket;

public class LobbyScreen extends GameScreen{
    
private final JTextField joinCodeField;

    public LobbyScreen(NavigationController controller, Client client) {
        super(controller);
        this.setLayout(new BorderLayout());

        GradientPanel background = new GradientPanel(UIConfig.PRIMARY_BLUE, UIConfig.ACCENT_BLUE);
        background.setLayout(new GridBagLayout());
        
        RoundedPanel card = new RoundedPanel(22, new Color(255, 255, 255, 245));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 40, 30, 40));
        card.setPreferredSize(new Dimension(450, 300));

        JLabel title = new JLabel("Lobby");
        title.setFont(UIConfig.TITLE_FONT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton createButton = primaryButton("Create New Lobby");
        createButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel orLabel = new JLabel("or");
        orLabel.setBorder(new EmptyBorder(15, 0, 15, 0));
        orLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel joinLobbyLabel = new JLabel("Enter Lobby-ID:");
        joinLobbyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12)); // Subtle style
        joinLobbyLabel.setForeground(new Color(80, 80, 80));
        joinLobbyLabel.setBorder(new EmptyBorder(0, 0, 5, 0)); // Small space above input
        joinLobbyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        this.joinCodeField = new JTextField();
        joinCodeField.setMaximumSize(new Dimension(200, 40));
        joinCodeField.setHorizontalAlignment(JTextField.CENTER);
        
        JButton joinButton = secondaryButton("Join");
        joinButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(25));
        card.add(createButton);
        card.add(orLabel);
        card.add(joinLobbyLabel);
        card.add(joinCodeField);
        card.add(Box.createVerticalStrut(10));
        card.add(joinButton);

        background.add(card, new GridBagConstraints());
        this.add(background, BorderLayout.CENTER);

        createButton.addActionListener(e -> {
            System.out.println("Creating Lobby...");
            client.sendObject(new CreateLobbyPacket());
        });

        joinButton.addActionListener(e -> {
            String code = joinCodeField.getText().trim();
            if (this.isInteger(code)) {
                int lobbyId = Integer.parseInt(code);
                System.out.println("Joining Lobby: " + lobbyId);
                client.sendObject(new JoinLobbyPacket(lobbyId));
            } else {
                // TODO
            }
        });
    }

    private boolean isInteger(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public void onLobbyPacket() {
        controller.showScreen(ScreenID.GAMETABLE);
    }

    public void onInvalidLobbyPacket() {
        NotificationPanel.showMessage(this, "Lobby doesn't exist or is deleted", "Invalid Lobby");
    }
}
