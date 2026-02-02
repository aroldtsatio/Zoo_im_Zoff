package client.gui;
import  javax.swing.ImageIcon;
import  javax.swing.JButton;

public class CardButton extends JButton
{
    private final ImageIcon smallIcon;
    private final ImageIcon largeIcon;
    public        int       baseZ;

    public CardButton(ImageIcon smallIcon, ImageIcon largeIcon)
    {
        this.smallIcon = smallIcon;
        this.largeIcon = largeIcon;
        this.setIcon(smallIcon);
        this.setSize(155, 265);
    }

    public void grow()
    {
        this.setIcon(this.largeIcon);
        this.setSize(300, 525);
    }

    public void shrink()
    {
        this.setIcon(this.smallIcon);
        this.setSize(155, 265);
    }
}
