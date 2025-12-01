package server.model;

import java.util.ArrayList;

import assets.Deck;
import assets.Hand;
import packets.Packet;

public class ServerGameSession {
    // private final int playerHostId;
    private ArrayList<ServerPlayer> playersInSession = new ArrayList<>(); 
    private ArrayList<Hand> playerHands = new ArrayList<>();

    private int currentPlayerIndexTurn;
    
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
        this.currentPlayerIndexTurn = 0;
        String currentPlayerName =  this.playersInSession.get(this.currentPlayerIndexTurn).getName();
        this.broadcastGameStart(currentPlayerName);
    }

    public void broadcastGameStart(String currentPlayerName){
       for(ServerPlayer player : playersInSession){
            player.notifyGameStart(currentPlayerName);
        }
    }
}
