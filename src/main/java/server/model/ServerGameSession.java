package server.model;

import java.util.ArrayList;

import assets.Deck;
import assets.Hand;
import packets.Packet;

public class ServerGameSession {
    // private final int playerHostId;
    private ArrayList<ServerPlayer> playersInSession = new ArrayList<>(); 
    private ArrayList<Hand> playerHands = new ArrayList<>();

    private int currentPlayerIdTurn;
    
    // TODO should be handled with lobbys
    // public ServerGameSession(int playerHostId){
    //     this.playerHostId = playerHostId;
    // }

    public void addPlayer(ServerPlayer player){
        playersInSession.add(player);

    }

    public void startGame(int playersCount){
        // TODO: Handle playersCount > clients.size()
        ArrayList<ArrayList<Integer>> cardsInHands = Deck.dealCards(playersCount);
        System.out.println("Starting game with " + playersCount + " players");
        for(int i = 0; i < playersInSession.size(); i++){
            playerHands.add(new Hand(cardsInHands.get(i)));
        }
        currentPlayerIdTurn = 0;
    }

    public void sendToAllPlayersInSession(Packet packet){
        for(ServerPlayer player : playersInSession){
            player.send(packet);
        }
    }
}
