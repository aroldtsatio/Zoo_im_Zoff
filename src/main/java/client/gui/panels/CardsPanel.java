package client.gui.panels;
import  java.awt.Component;
import  java.awt.Dimension;

import  javax.swing.JLayeredPane;

import client.gui.CardButton;

public class CardsPanel extends JLayeredPane
{
    private static final int CARD_WIDTH  = 144;
    private static final int CARD_HEIGHT = 256;
    private static final int OVERLAP     = 30;

    public CardsPanel()
    {
        setPreferredSize(new Dimension(1200, 600));
        setLayout(null);
    }

    public void layoutHand()
    {
        int count = getComponentCount();
        if(count == 0)
        {
            return;
        }
        int startX  = (getWidth() - (CARD_WIDTH + (count - 1) * OVERLAP)) / 2;
        int centerY = 60;

        for (int i = 0; i < count; i++)
        {
            CardButton cardButton = (CardButton)getComponent(i);
            double    center      = (count - 1) / 2.0;
            double    dx          = i - center;
            int       yOffset     = (int)(Math.abs(dx) * 6);

            cardButton.setBounds
            (
                startX  + i * OVERLAP,
                centerY + yOffset,
                CARD_WIDTH,
                CARD_HEIGHT
            );

            cardButton.baseZ = i;
        }
    }
}
