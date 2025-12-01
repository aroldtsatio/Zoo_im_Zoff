package server.model;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import assets.Card;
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
    private Card currentCardOnTable = null; 
    private int lastPlayedPlayerId;
    
    // TODO should be handled with lobbys
    // public ServerGameSession(int playerHostId){
    //     this.playerHostId = playerHostId;
    // }

    public void addPlayer(ServerPlayer player){
        playersInSession.put(player.getClientId(), player);
    }

    // Stream is more efficient
    public Stream<ServerPlayer> getPlayersInSession(){
        return playersInSession.values().stream();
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
    }

    public InGameHandler getInGameHandler(){
        return gameHandler;
    }

    public Integer getCurrentPlayerId(){
        return this.currentPlayerId;
    }

    public String getCurrentPlayerName(){
        return currentPlayer.getName();
    }

    public boolean canPlayCard(Integer playerId, Integer cardId){
        return playerHands.get(playerId).containsCard(cardId) && ServerGameRules.canPlayCard(currentCardOnTable, cardId);
    }

    private void playCard(Integer cardId){
        this.currentCardOnTable = ServerGameRules.getCard(cardId);
        this.playerHands.get(currentPlayerId).removeCard(cardId);
    }

    private void nextPlayer(){
        this.currentPlayerId = (this.currentPlayerId + 1) % this.playerIds.size();
        this.currentPlayer = this.playersInSession.get(this.currentPlayerId);

        if(this.currentPlayerId == this.lastPlayedPlayerId){
            this.currentCardOnTable = null;
        }
    }

    public void playerPlayedCard(Integer playerId, Integer cardId){
        playCard(cardId);

        this.lastPlayedPlayerId = playerId;

        this.nextPlayer();
    }
}
