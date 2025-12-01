
package server.model;

import server.networking.Client;
import packets.Packet;
import packets.server.connection.ConfirmConnectionPacket;
import server.ServerManager;

public class ServerPlayer {
    private final Client client;
    private final int clientId;
    private String playerName;

    private boolean isConnected = false;
    private boolean isInGame = false;

    public ServerPlayer(Client client, int clientId){
        this.client = client;
        this.clientId = clientId;
    }

    public void login(){
        isConnected = true;
        this.client.send(new ConfirmConnectionPacket(this.clientId));
    }

    public boolean isConnected(){
        return isConnected;
    }

    public void joinGame(){
        isInGame = true;
        // game = gameSession
    }
}