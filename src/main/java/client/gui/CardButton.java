package client.gui;
import  javax.swing.ImageIcon;
import  javax.swing.JLabel;

public class CardLabel extends JLabel
{
    private final ImageIcon smallIcon;
    private final ImageIcon largeIcon;

    public CardLabel(ImageIcon normalIcon, ImageIcon largeIcon)
    {
        this.smallIcon = normalIcon;
        this.largeIcon = largeIcon;
        setIcon(normalIcon);
        setSize(normalIcon.getIconWidth(), normalIcon.getIconHeight());
    }

    public void grow()
    {
        setIcon(largeIcon);
        setSize(largeIcon.getIconWidth(), largeIcon.getIconHeight());
    }

    public void shrink()
    {
        setIcon(smallIcon);
        setSize(smallIcon.getIconWidth(), smallIcon.getIconHeight());
    }
}
