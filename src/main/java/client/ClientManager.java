package client;

import javax.swing.SwingUtilities;

import client.gui.GameWindow;
import client.gui.ScreenID;
import client.gui.UIConfig;
import packets.client.pregame.CreateLobbyPacket;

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
                String screenToLoad = System.getProperty("debugScreen");
                if (screenToLoad == null) {
                // start game normally

                    // TODO
                    // create loading screen maybe
                    window.showScreen(ScreenID.LOGIN);
                } else {
                // debug mode
                    System.out.println("Debug mode activated");
                    screenToLoad = screenToLoad.toLowerCase();
                    if (screenToLoad.equals("gametable")) {
                        this.debugGameTable();
                    }
                }
            } else {
                window.showScreen(ScreenID.LOGIN);
            }
        });
    }

    private void debugGameTable() {
        String player = getNameFromSystemPropery();
        String password = "1234";
        this.client.register(player, password);
        this.client.login(player, password);
        if (player.equals("player1")) {
            this.client.sendObject(new CreateLobbyPacket("Debug Lobby", 4));
            this.window.showScreen(ScreenID.GAMETABLE);
        } else {
            this.window.showScreen(ScreenID.LOBBY);
        }
    }

    private String getNameFromSystemPropery() {
        String name = System.getProperty("clientName");
        if (name == null) {
            return "player1";
        } else {
            return name;
        }
    } 

    public static void main(String[] args) {
        // FlatDarkLaf.setup();
        new ClientManager(args);
        
    }
}
