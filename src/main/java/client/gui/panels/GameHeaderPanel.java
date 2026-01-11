package client.gui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.JLabel;
import javax.swing.JPanel;

import client.gui.UIConfig;

public class GameHeaderPanel {
    private final JPanel gameHeaderPanel;
    private JLabel lobbyIdLabel;
    private JLabel activePlayerLabel;
    private ArrayList<JPanel> opponentsHand;
    private JLabel gameStartedLabel;
    private String lobbyId;

    public GameHeaderPanel(JPanel root) {
        this.gameHeaderPanel = new JPanel();
        this.gameHeaderPanel.setBackground(Color.WHITE);
        this.gameHeaderPanel.setPreferredSize(new Dimension (1200, 100));
        this.gameHeaderPanel.setLayout(new GridLayout(1,7, 10, 0));

        this.lobbyIdLabel = new JLabel("Lobby ID: " + this.lobbyId);
        this.lobbyIdLabel.setFont(UIConfig.MAIN_FONT);

        this.gameHeaderPanel.add(this.lobbyIdLabel);
        this.gameHeaderPanel.add(new JLabel("The game has not started."));

        root.add(this.gameHeaderPanel, BorderLayout.NORTH);
    }

}
