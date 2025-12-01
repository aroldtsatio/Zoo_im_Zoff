
package server.model;

import server.networking.Client;
import packets.Packet;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConnectionErrorPacket;
import packets.server.ErrorPacket;
import server.ServerManager;

public class ServerPlayer {
    private final Client client;
    private final int clientId;
    private String playerName;

    public boolean isConnected = false;
    public boolean isInGame = false;

    public ServerPlayer(Client client, int clientId){
        this.client = client;
        this.clientId = clientId;
    }

    public void loginWithName(String playerName){
        this.isConnected = true;
        this.playerName = playerName;
        this.client.send(new ConfirmConnectionPacket(this.clientId));
    }

    public void loginFailed(){
        this.client.send(new ConnectionErrorPacket("You need to login first or there were a problem logging in"));
    }

    public void joinGame(){
        isInGame = true;
        // game = gameSession
    }

    public void gameFailed(){
        this.client.send(new ErrorPacket("You need to be in game or there were a problem joining a game"));
    }
}