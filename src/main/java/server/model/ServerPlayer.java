
package server.model;

import packets.Packet;
import server.ServerManager;

public class ServerPlayer {
    private final int clientId;
    private final String playerName;

    public ServerPlayer(int clientId, String playerName){
        this.clientId = clientId;
        this.playerName = playerName;
    }

    public void send(Packet packet){
        ServerManager.send(this.clientId, packet);
    }
}