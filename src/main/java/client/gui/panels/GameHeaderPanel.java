package client.gui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import client.gui.UIConfig;

public class GameHeaderPanel {
    private  JPanel gameHeaderPanel;
    private final JLabel lobbyIdLabel;
    private JLabel activePlayerLabel;
    private final Map<String, OpponentCard> opponents;
    private JLabel gameStartedLabel;
    private String lobbyId;
    private String adminName;
    private JLabel scoreLabel;

    public GameHeaderPanel(JPanel root) {
        this.opponents = new HashMap<>();




        this.gameHeaderPanel = new JPanel();
        this.gameHeaderPanel.setBackground(Color.WHITE);
        this.gameHeaderPanel.setPreferredSize(new Dimension (1200, 100));
        this.gameHeaderPanel.setLayout(new GridLayout(1,7, 10, 0));

        this.scoreLabel = new JLabel("Points: 0");
        this.scoreLabel.setFont(UIConfig.MAIN_FONT);
        this.scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);

        this.lobbyIdLabel = new JLabel("Lobby-ID: " + this.lobbyId);
        this.lobbyIdLabel.setFont(UIConfig.MAIN_FONT);

        this.activePlayerLabel = new JLabel();
        this.lobbyIdLabel.setFont(UIConfig.MAIN_FONT);

        this.gameStartedLabel = new JLabel("The game hasn't started yet.");
        this.gameStartedLabel.setFont(UIConfig.MAIN_FONT);

        this.gameHeaderPanel.add(this.lobbyIdLabel);
        this.gameHeaderPanel.add(this.activePlayerLabel);
        // TODO
        // make this at the right end of the game header
        this.gameHeaderPanel.add(this.gameStartedLabel);
        this.gameHeaderPanel.add(this.scoreLabel);

        root.add(this.gameHeaderPanel, BorderLayout.NORTH);
    }


    private void refresh() {
        this.gameHeaderPanel.revalidate();
        this.gameHeaderPanel.repaint();
    }

    public void updateLobbyId(String lobbyName) {
        this.lobbyIdLabel.setText("Lobby-ID: " + lobbyName);
        this.refresh();
    }

    public void updateActivePlayer(String activePlayer) {
        this.activePlayerLabel.setText(activePlayer + "'s turn");
        // TODO
        // change the color of the active player maybe to new Color(144, 238, 144)
        this.refresh();
    }

    public void addPlayer(String playerName, boolean isAdmin) {
        OpponentCard card = new OpponentCard(playerName, isAdmin);

        this.opponents.put(playerName, card);
        this.gameHeaderPanel.add(card);
        this.refresh();
    }

    public void replacePlayerWithBot(String playerName) {
        this.opponents.get(playerName).replaceWithBot();
    }

    public void onGameStart() {
        this.gameStartedLabel.setText("TIMER");
        this.refresh();
    } 

    public void updateScore(int score){
        scoreLabel.setText("Points: " + score);
        refresh();
    }

    public void updateAllPoints(Map<String, Integer> playerPoints, String myName) {

        // update my points label
        Integer myPoints = playerPoints.get(myName);
        if (myPoints != null) {
            updateScore(myPoints);
        }

        // update each opponent card
        playerPoints.forEach((name, pts) -> {
            OpponentCard card = opponents.get(name);
            if (card != null) {
                card.setPoints(pts);
            }
        });

        refresh();
    }


}
