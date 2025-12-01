package server.model;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import assets.Deck;
import assets.Hand;
import server.handle.InGameHandler;

public class ServerGameSession {
    private InGameHandler gameHandler;
    // private final int playerHostId;
    private Map<Integer, ServerPlayer> playersInSession = new ConcurrentHashMap<>(); 
    private Map<Integer, Hand> playerHands = new ConcurrentHashMap<>();
    private ArrayList<Integer> playerIds; // used for turn taking
    private int currentPlayerId;
    private ServerPlayer currentPlayer;
    
    // TODO should be handled with lobbys
    // public ServerGameSession(int playerHostId){
    //     this.playerHostId = playerHostId;
    // }

    public void addPlayer(ServerPlayer player){
        playersInSession.put(player.getClientId(), player);
    }

    public void startGame(int playersCount){
        gameHandler = new InGameHandler(this);


        // TODO: Handle playersCount > clients.size()
        ArrayList<ArrayList<Integer>> cardsInHands = Deck.dealCards(playersCount);
        System.out.println("Starting game with " + playersCount + " players");
        int i = 0;
        for(Integer playerId : playersInSession.keySet()){
            playerHands.put(playerId, new Hand(cardsInHands.get(i)));
            playerIds.add(playerId);
            i++;
        }

        this.currentPlayerId = playerIds.get(0);
        this.currentPlayer = this.playersInSession.get(this.currentPlayerId);
        this.broadcastGameStart(this.currentPlayer.getName());
    }

    public void broadcastGameStart(String currentPlayerName){
       for(ServerPlayer player : playersInSession.values()){
            player.notifyGameStart(currentPlayerName);
        }
    }

    public InGameHandler getInGameHandler(){
        return gameHandler;
    }

    public Integer getCurrentPlayerId(){
        return this.currentPlayerId;
    }
}
