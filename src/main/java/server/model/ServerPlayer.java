
package server.model;

import server.networking.Client;

import packets.shared.*;
import assets.Hand;
import packets.server.ErrorPacket;
import packets.server.connection.*;
import packets.server.ingame.*;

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
        return this.clientId;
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
        this.gameSession = gameSession;
    }

    public void gameFailed(){
        this.client.send(new ErrorPacket("You need to be in game or there were a problem joining a game"));
    }

    public void dealCards(Hand hand){
        this.client.send(new InitialHandPacket(hand.getCards()));
    }

    public void notifyCurrentTurn(String currentPlayerName){
        this.client.send(new CurrentPlayerPacket(currentPlayerName));
    }

    public ServerGameSession getGameSession(){
        return this.gameSession;
    }

    public void invalidMove(){
        this.client.send(new InvalidCardPacket());
    }

    public void notifyCardPlayed(Integer cardId){
        this.client.send(new CardPlayedPacket(cardId));
    }
 }