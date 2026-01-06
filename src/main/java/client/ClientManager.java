package client;

import client.gui.GameWindow;

public class ClientManager {
    public static void main(String[] args) {
        ClientConfig config = new ClientConfig(args);
        
        Client client = new Client(config);
        
        new GameWindow(client); 
    }
}
