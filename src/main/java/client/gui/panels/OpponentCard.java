package client.gui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class OpponentCard extends JPanel {
    private String playerName;
    private final JLabel infoLabel;
    private final JLabel roleLabel; 
    private int cardCount = 0;
    private int points = 0;


    public OpponentCard(String playerName, boolean isAdmin) {
        this.playerName = playerName;
        
        this.setLayout(new BorderLayout());
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        this.setPreferredSize(new Dimension(120, 70));

        this.roleLabel = new JLabel(" "); 
        this.roleLabel.setFont(new Font("Arial", Font.BOLD, 10));
        this.roleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        if (isAdmin) {
            this.roleLabel.setText("★ ADMIN ★");
            this.setBackground(new Color(255, 215, 0)); // Gold
        } else {
            this.setBackground(new Color(173, 216, 230)); // Light Blue
        }
        this.infoLabel = new JLabel();
        this.infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        this.infoLabel.setFont(new Font("Arial", Font.BOLD, 12));
        
        this.add(roleLabel, BorderLayout.NORTH);
        this.add(infoLabel, BorderLayout.CENTER);
        
        updateLabel();
    }

    private void updateLabel() {
        this.infoLabel.setText("<html><center>" + playerName +
                "<br>Cards: " + cardCount +
                "<br>Points: " + points +
                "</center></html>");
    }

    public void replaceWithBot() {
        this.playerName = "Bot";
        updateLabel();
    }

    public void setCardCount(int count) {
        this.cardCount = count;
        updateLabel();
    }

    public void setPoints(int points) {
        this.points = points;
        updateLabel();
    }



}
