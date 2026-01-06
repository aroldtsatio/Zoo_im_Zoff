package client.gui;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

import client.Client;

public class GameWindow implements NavigationController{
    private ScreenID currentScreen;
    private JFrame frame;
    private JPanel rootPanel;
    private CardLayout cardLayout;

    public GameWindow(Client client) {
        frame = new JFrame("Zoff Im Zoo");
        cardLayout = new CardLayout();
        rootPanel = new JPanel(cardLayout);

        rootPanel.add(new LoginScreen(this, client), ScreenID.LOGIN);
        // rootPanel.add(new LobbyScreen(this, client), ScreenID.LOBBY);
        rootPanel.add(new GameTableScreen(this, client, 4), ScreenID.GAMETABLE);

        frame.add(rootPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }

    @Override
    public void showScreen(ScreenID id) {
        cardLayout.show(rootPanel, id.name());
        this.currentScreen = id;
    }

    @Override
    public void setTitle(String title){
        frame.setTitle(title);
    }

    public ScreenID getCurrentScreen() {
        return currentScreen;
    }
}
