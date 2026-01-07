package client;

import javax.swing.SwingUtilities;

import client.gui.GameWindow;
import client.gui.ScreenID;
import client.gui.UIConfig;

public class ClientManager{
    String[] args;
    Client client;
    GameWindow window;

    public ClientManager(String[] args) {
        this.args = args;

        ClientConfig config = new ClientConfig(args);
        
        this.client = new Client(config);

        UIConfig.setupGlobalUI();
        
        SwingUtilities.invokeLater(() -> {
            this.window = new GameWindow(client);
            if (this.client.tryConnect()) {
                window.showScreen(ScreenID.LOGIN);
            } else {
                // TODO
                // create loading screen maybe
                window.showScreen(ScreenID.LOGIN);
            }
        });
    }

    public static void main(String[] args) {
        // FlatDarkLaf.setup();
        new ClientManager(args);
    }
}
