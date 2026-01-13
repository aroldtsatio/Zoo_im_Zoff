package client.gui.panels;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

import javax.swing.JPanel;

public class OpponentCard extends JPanel {
    public int count = 0; 

    public OpponentCard() {
        setPreferredSize(new Dimension(60, 80));
    }

    // Gemini
    @Override
    protected void paintComponent(Graphics g) {
        // 1. Draw the card body
        g.setColor(Color.BLUE);
        g.fillRect(0, 0, 60, 80);
        
        // 2. Draw the number
        g.setColor(Color.WHITE);
        g.drawString("Cards: " + count, 10, 40);
    }
}