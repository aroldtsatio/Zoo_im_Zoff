package client.gui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import client.gui.UIConfig;

public class GameHeaderPanel {
    private final JPanel gameHeaderPanel;
    private final JLabel lobbyIdLabel;
    private JLabel activePlayerLabel;
    private final ArrayList<JPanel> opponentsHand;
    private JLabel gameStartedLabel;
    private String lobbyId;

    public GameHeaderPanel(JPanel root) {
        this.opponentsHand = new ArrayList<>();

        this.gameHeaderPanel = new JPanel();
        this.gameHeaderPanel.setBackground(Color.WHITE);
        this.gameHeaderPanel.setPreferredSize(new Dimension (1200, 100));
        this.gameHeaderPanel.setLayout(new GridLayout(1,7, 10, 0));

        this.lobbyIdLabel = new JLabel("Lobby ID: " + this.lobbyId);
        this.lobbyIdLabel.setFont(UIConfig.MAIN_FONT);

        this.activePlayerLabel = new JLabel();
        this.lobbyIdLabel.setFont(UIConfig.MAIN_FONT);

        this.gameStartedLabel = new JLabel("Das Spiel hat noch nicht angefangen");
        this.gameStartedLabel.setFont(UIConfig.MAIN_FONT);

        this.gameHeaderPanel.add(this.lobbyIdLabel);
        this.gameHeaderPanel.add(this.activePlayerLabel);
        // TODO
        // make this at the right end of the game header
        this.gameHeaderPanel.add(this.gameStartedLabel);

        root.add(this.gameHeaderPanel, BorderLayout.NORTH);
    }

    private void refresh() {
        this.gameHeaderPanel.revalidate();
        this.gameHeaderPanel.repaint();
    }

    public void updateLobbyId(int lobbyId) {
        this.lobbyIdLabel.setText("Lobby ID: " + lobbyId);
        this.refresh();
    }

    public void updateActivePlayer(String activePlayer) {
        this.activePlayerLabel.setText(activePlayer + "'s Zug");
        // TODO
        // change the color of the active player maybe to new Color(144, 238, 144)
        this.refresh();
    }

    // Gemini
    public void addPlayer(String playerName) {
        System.out.println("adding " + playerName + " to the game header");
        JPanel opponentCard = new JPanel(new BorderLayout());
        if (this.opponentsHand.isEmpty()) {
            opponentCard.setBackground(new Color(255, 215, 0));
        } else {
            opponentCard.setBackground(new Color(173, 216, 230));
        }
        opponentCard.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        // 2. Create the label to show the player's name and card count
        // Using HTML in JLabel allows for easy line breaks
        JLabel infoLabel = new JLabel("<html><center>" + playerName + "<br>Cards: 0</center></html>");
        infoLabel.setForeground(Color.BLACK);
        infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        infoLabel.setFont(new Font("Arial", Font.BOLD, 12));

        opponentCard.add(infoLabel, BorderLayout.CENTER);

        this.opponentsHand.add(opponentCard);
        this.gameHeaderPanel.add(opponentCard);

        // 3. Refresh the UI to show the new player
        this.refresh();
    }

    public void onGameStart() {
        this.gameStartedLabel.setText("TIMER");
        this.refresh();
    }

}
