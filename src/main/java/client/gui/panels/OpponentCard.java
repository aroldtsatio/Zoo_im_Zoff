package client.gui.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

public class OpponentCard extends JPanel {
    private String playerName;
    private final JLabel infoLabel;
    private final JLabel roleLabel; 
    private int cardCount = 0;
    private Color teamColor = null;
    private boolean isPartner = false;
    private final boolean isAdmin;
    private int points = 0;


    public OpponentCard(String playerName, boolean isAdmin) {
        this.playerName = playerName;
        this.isAdmin = isAdmin;
        
        this.setLayout(new BorderLayout());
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

        applyStyle();
        updateLabel();
    }

    private void updateLabel() {
        String partnerTag = isPartner ? "🤝 Partner<br>" : "";
        this.infoLabel.setText("<html><center>"
                + partnerTag
                + playerName
                + "<br>Cards: " + cardCount
                + "<br>Points: " + points
                + "</center></html>");
    }

    private void applyStyle() {

        if (isAdmin) {
            this.roleLabel.setText("★ ADMIN ★");
            this.setBackground(new Color(255, 215, 0)); // Gold
        } else {
            this.roleLabel.setText(" ");
            if (teamColor != null) {
                // slightly lighter background using teamColor mix
                this.setBackground(mixWithWhite(teamColor, 0.70f));
            } else {
                this.setBackground(new Color(173, 216, 230));
            }
        }

        // Border priority:
        // Partner gets thicker border (keeps admin border)
        Border border;
        if (isPartner) {
            border = BorderFactory.createLineBorder(Color.BLACK, 4);
        } else {
            border = BorderFactory.createLineBorder(Color.BLACK, 2);
        }
        this.setBorder(border);

        revalidate();
        repaint();
    }

    private Color mixWithWhite(Color base, float baseWeight) {
        // baseWeight in [0..1], higher -> closer to base
        float w = Math.max(0f, Math.min(1f, baseWeight));
        int r = (int) (base.getRed() * w + 255 * (1 - w));
        int g = (int) (base.getGreen() * w + 255 * (1 - w));
        int b = (int) (base.getBlue() * w + 255 * (1 - w));
        return new Color(r, g, b);
    }

    public void replaceWithBot() {
        this.playerName = "Bot";
        updateLabel();
    }

    public void setCardCount(int count) {
        this.cardCount = count;
        updateLabel();
    }


    public void setTeamColor(Color teamColor) {
        this.teamColor = teamColor;
        applyStyle();
    }

    public void setPartner(boolean partner) {
        this.isPartner = partner;
        applyStyle();
        updateLabel();
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
        updateLabel();
    }
    public void setPoints(int points) {
        this.points = points;
        updateLabel();
    }

    public void setActive(boolean active) {
        if (active) {
            this.setBorder(BorderFactory.createLineBorder(new Color(50, 200, 50), 4));
        } else {
            this.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        }
        repaint();
    }




}
