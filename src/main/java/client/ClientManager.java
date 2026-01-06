package client;

import java.util.ArrayList;

import javax.swing.SwingUtilities;

import client.gui.GameTableScreen;
import client.gui.GameWindow;
import client.gui.ScreenID;

public class ClientManager{
    String[] args;
    Client client;
    GameWindow window;

    public ClientManager(String[] args) {
        this.args = args;

        ClientConfig config = new ClientConfig(args);
        
        this.client = new Client(config);
        
        this.window = new GameWindow(client); 

        window.showScreen(ScreenID.LOGIN);
    }

    public static void main(String[] args) {
        // FlatDarkLaf.setup();
        new ClientManager(args);
    }
}
