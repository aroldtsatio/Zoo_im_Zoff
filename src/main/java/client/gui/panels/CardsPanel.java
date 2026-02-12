package client.gui.panels;
import  java.awt.Dimension;

import  javax.swing.JLayeredPane;

import client.gui.CardButton;

public class CardsPanel extends JLayeredPane
{
    private static final int CARD_WIDTH  = 155;
    private static final int CARD_HEIGHT = 265;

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

        int spacing;
        if(count < 2)
        {
            spacing = CARD_WIDTH;
        }
        else
        {
            spacing = (getWidth() - CARD_WIDTH) / (count - 1);
            spacing = Math.max(30, Math.min(CARD_WIDTH, spacing));
        }

        int centerY = 60;
        int startX  = (getWidth() - (CARD_WIDTH + (count - 1) * spacing) - spacing / 2);

        for (int i = 0; i < count; i++)
        {
            CardButton cardButton = (CardButton)getComponent(i);
            double    center      = (count - 1) / 2.0;
            double    dx          = i - center;
            int       yOffset     = (int)(Math.abs(dx) * 6);

            cardButton.setBounds
            (
                startX  + i * spacing,
                centerY + yOffset,
                CARD_WIDTH,
                CARD_HEIGHT
            );

            cardButton.baseZ = i;
        }
    }
}
