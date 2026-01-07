package client.gui;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

import client.Client;
import client.PacketHandler;
import client.gui.screens.GameTableScreen;
import client.gui.screens.LobbyScreen;
import client.gui.screens.LoginScreen;
import client.gui.screens.RegisterScreen;

public class GameWindow implements NavigationController{
    private JFrame frame;
    private JPanel rootPanel;
    private CardLayout cardLayout;
    private Client client;

    public GameWindow(Client client) {
        this.client = client;

        frame = new JFrame("Zoff Im Zoo");
        cardLayout = new CardLayout();
        rootPanel = new JPanel(cardLayout);

        this.createScreens();

        frame.add(rootPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.pack();
        frame.setVisible(true);
    }

    @Override
    public void showScreen(ScreenID id) {
        cardLayout.show(rootPanel, id.name());
    }

    private void createScreens() {
        LoginScreen login = new LoginScreen(this, this.client);
        RegisterScreen register = new RegisterScreen(this, this.client);
        LobbyScreen lobby = new LobbyScreen(this, this.client);
        GameTableScreen gameTable = new GameTableScreen(this, client, 4); 


        rootPanel.add(login , ScreenID.LOGIN.name());
        rootPanel.add(register , ScreenID.REGISTER.name());
        rootPanel.add(lobby, ScreenID.LOBBY.name());
        rootPanel.add(gameTable, ScreenID.GAMETABLE.name());


        PacketHandler handler = this.client.getPacketHandler();

        handler.setLoginScreen(login);
        handler.setRegisterScreen(register);
        handler.setLobbyScreen(lobby);
        handler.setGameTableScreen(gameTable);
    }
}
