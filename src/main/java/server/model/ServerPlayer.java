
package server.model;

import server.networking.Client;
import packets.Packet;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConnectionErrorPacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.server.ingame.InvalidCardPacket;
import packets.server.ErrorPacket;
import server.ServerManager;

public class ServerPlayer {
    private final Client client;
    private final int clientId;
    private String playerName;

    public boolean isConnected = false;
    public boolean isInGame = false;
    public ServerGameSession gameSession;

    public ServerPlayer(Client client, int clientId){
        this.client = client;
        this.clientId = clientId;
    }

    public String getName(){
        return this.playerName;
    }

    public int getClientId(){
        return this.getClientId();
    }

    public void loginWithName(String playerName){
        this.isConnected = true;
        this.playerName = playerName;
        this.client.send(new ConfirmConnectionPacket(this.clientId));
    }

    public void loginFailed(){
        this.client.send(new ConnectionErrorPacket("You need to login first or there were a problem logging in"));
    }

    public void joinGame(ServerGameSession gameSession){
        isInGame = true;
        this.gameSession = gameSession;
    }

    public void gameFailed(){
        this.client.send(new ErrorPacket("You need to be in game or there were a problem joining a game"));
    }

    public void notifyGameStart(String currentPlayerName){
        this.client.send(new CurrentPlayerPacket(this.clientId, currentPlayerName));
    }

    public ServerGameSession getGameSession(){
        return this.gameSession;
    }

    public void invalidMove(){
        this.client.send(new InvalidCardPacket());
    }

}