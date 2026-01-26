package client.gui;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import client.Client;
import client.PacketHandler;
import client.gui.screens.GameScreen;
import client.gui.screens.GameTableScreen;
import client.gui.screens.LobbyScreen;
import client.gui.screens.LoginScreen;
import client.gui.screens.RegisterScreen;

public class GameWindow implements NavigationController{
    private JFrame frame;
    private JPanel rootPanel;
    private CardLayout cardLayout;
    private Client client;

    private LoginScreen login;
    private RegisterScreen register;
    private LobbyScreen lobby;
    private GameTableScreen gameTable;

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

    private void createScreens() {
        this.login = new LoginScreen(this, this.client);
        this.register = new RegisterScreen(this, this.client);
        this.lobby = new LobbyScreen(this, this.client);
        this.gameTable = new GameTableScreen(this, client, 4); 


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

    @Override
    public void showScreen(ScreenID id) {
        cardLayout.show(rootPanel, id.name());
        if (id == ScreenID.LOBBY) {
            this.lobby.startRefreshing();
        }
    }

    @Override
    public LoginScreen getLoginScreen() {
        return login;
    }

    @Override
    public RegisterScreen getRegisterScreen() {
        return register;
    }

    @Override
    public LobbyScreen getLobbyScreen() {
        return lobby;
    }

    @Override
    public GameTableScreen getGameTableScreen() {
        return gameTable;
    }

}
