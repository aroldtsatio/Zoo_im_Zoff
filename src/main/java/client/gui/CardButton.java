package client.gui;
import  javax.swing.ImageIcon;
import  javax.swing.JButton;

public class CardButton extends JButton
{
    private final ImageIcon smallIcon;
    private final ImageIcon largeIcon;

    public CardButton(ImageIcon normalIcon, ImageIcon largeIcon)
    {
        this.smallIcon = normalIcon;
        this.largeIcon = largeIcon;
        this.setIcon(normalIcon);
        this.setSize(normalIcon.getIconWidth(), normalIcon.getIconHeight());
    }

    public void grow()
    {
        this.setIcon(largeIcon);
        this.setSize(largeIcon.getIconWidth(), largeIcon.getIconHeight());
    }

    public void shrink()
    {
        this.setIcon(smallIcon);
        this.setSize(smallIcon.getIconWidth(), smallIcon.getIconHeight());
    }
}
