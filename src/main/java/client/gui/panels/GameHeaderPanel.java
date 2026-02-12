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
    private JLabel teamLabel;
    private JLabel partnerLabel;
    private JLabel teamScoreLabel;


    public GameHeaderPanel(JPanel root) {
        this.opponents = new HashMap<>();


        this.teamLabel = new JLabel("Team: -");
        this.teamLabel.setFont(UIConfig.MAIN_FONT);
        this.teamLabel.setHorizontalAlignment(SwingConstants.CENTER);

        this.partnerLabel = new JLabel("Partner: -");
        this.partnerLabel.setFont(UIConfig.MAIN_FONT);
        this.partnerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        this.teamScoreLabel = new JLabel("Teams: -");
        this.teamScoreLabel.setFont(UIConfig.MAIN_FONT);
        this.teamScoreLabel.setHorizontalAlignment(SwingConstants.CENTER);

        this.gameHeaderPanel = new JPanel();
        this.gameHeaderPanel.setBackground(Color.WHITE);
        this.gameHeaderPanel.setPreferredSize(new Dimension (1200, 100));
        this.gameHeaderPanel.setLayout(new GridLayout(1,0, 10, 0));
        this.gameHeaderPanel.add(this.teamLabel);
        this.gameHeaderPanel.add(this.partnerLabel);
        this.gameHeaderPanel.add(this.teamScoreLabel);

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
        this.activePlayerLabel.setFont(UIConfig.TITLE_FONT);
        this.activePlayerLabel.setForeground(new Color(20, 120, 20));
        this.refresh();
    }

    public void highlightActivePlayer(String activePlayerName) {
        for (Map.Entry<String, OpponentCard> e : opponents.entrySet()) {
            e.getValue().setActive(e.getKey().equals(activePlayerName));
        }
        refresh();
    }


    public void addPlayer(String playerName, boolean isAdmin) {
        OpponentCard card = new OpponentCard(playerName, isAdmin);

        this.opponents.put(playerName, card);
        this.gameHeaderPanel.add(card);
        this.refresh();
    }

    public void replacePlayerWithBot(String playerName) {
        OpponentCard card = this.opponents.get(playerName);
        if (card != null) {
            card.replaceWithBot();
            refresh();
        }
    }

    public void onGameStart() {
        this.gameStartedLabel.setText("TIMER");
        this.refresh();
    } 

    public void updateScore(int score){
        scoreLabel.setText("Points: " + score);
        refresh();
    }

    public void updateMyTeam(String team) {
        this.teamLabel.setText("Team: " + team);
        refresh();
    }

    public void updatePartner(String partnerName) {
        this.partnerLabel.setText("Partner: " + partnerName);
        refresh();
    }

    public void updateTeamScores(Map<String, Integer> scores) {
        if (scores == null || scores.isEmpty()) {
            this.teamScoreLabel.setText("Teams: -");
            refresh();
            return;
        }


        Integer r = scores.getOrDefault("RED", 0);
        Integer y = scores.getOrDefault("YELLOW", 0);
        Integer p = scores.getOrDefault("PURPLE", 0);
        Integer s = scores.getOrDefault("SOLO", 0);

        String text = "Teams: R=" + r + " | Y=" + y + " | P=" + p;
        if (s != 0) text += " | S=" + s;

        this.teamScoreLabel.setText(text);
        refresh();
    }

    public void updateOpponentTeam(String playerName, Color teamColor, boolean isPartner) {
        OpponentCard card = this.opponents.get(playerName);
        if (card == null) return;

        card.setTeamColor(teamColor);
        card.setPartner(isPartner);
    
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
