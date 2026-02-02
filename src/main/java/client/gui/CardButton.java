package client.gui;
import  javax.swing.ImageIcon;
import  javax.swing.JButton;

public class CardButton extends JButton
{
    private final ImageIcon smallIcon;
    private final ImageIcon largeIcon;

    public CardButton(ImageIcon smallIcon, ImageIcon largeIcon)
    {
        this.smallIcon = smallIcon;
        this.largeIcon = largeIcon;
        this.setIcon(smallIcon);
        this.setSize(smallIcon.getIconWidth(), smallIcon.getIconHeight());
    }

    public void grow()
    {
        this.setIcon(this.largeIcon);
        this.setSize(this.largeIcon.getIconWidth(), this.largeIcon.getIconHeight());
    }

    public void shrink()
    {
        this.setIcon(this.smallIcon);
        this.setSize(this.smallIcon.getIconWidth(), this.smallIcon.getIconHeight());
    }
}
