package client.gui;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class GameWindow implements NavigationController{
    private JFrame frame;
    private JPanel rootPanel;
    private CardLayout cardLayout;

    public GameWindow() {
        frame = new JFrame("Zoff Im Zoo");
        cardLayout = new CardLayout();
        rootPanel = new JPanel(cardLayout);

        rootPanel.add(new LoginScreen(this), "MENU");
        rootPanel.add(new PlayScreen(this), "PLAY");

        frame.add(rootPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }

    @Override
    public void showScreen(String screenName) {
        cardLayout.show(rootPanel, screenName);
    }
}
