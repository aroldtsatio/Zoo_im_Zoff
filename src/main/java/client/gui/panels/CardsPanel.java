package client.gui.panels;
import  java.awt.Component;
import  java.awt.Dimension;
import  javax.swing.JLayeredPane;

public class CardsPanel extends JLayeredPane
{
    private static final int CARD_WIDTH  = 144;
    private static final int CARD_HEIGHT = 256;
    private static final int OVERLAP     = 30;

    public CardsPanel()
    {
        setPreferredSize(new Dimension(600, 200));
        setLayout(null);
    }

    public void layoutHand() {
        int count   = getComponentCount();
        int startX  = (getWidth() - (CARD_WIDTH + (count - 1) * OVERLAP)) / 2;
        int centerY = 60;

        for (int i = 0; i < count; i++) {
            Component c = getComponent(i);

            int dx      = i - count / 2;
            int yOffset = Math.abs(dx) * 6;

            c.setBounds
            (
                startX + i * OVERLAP,
                centerY + yOffset,
                CARD_WIDTH,
                CARD_HEIGHT
            );

            setLayer(c, i);
        }
    }
}
