package server.model;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import server.handle.InGameHandler;
import shared.CardsOnTable;
import shared.Deck;
import shared.GameRules;
import shared.Hand;

public class ServerGameSession {
    private InGameHandler gameHandler;
    // private final int playerHostId;
    private Map<Integer, ServerPlayer> playersInSession = new ConcurrentHashMap<>(); 
    private Map<Integer, Hand> playerHands = new ConcurrentHashMap<>();
    private ArrayList<Integer> playerIds = new ArrayList<>(); // used for turn taking
    private final Set<Integer> finishedPlayers = new HashSet<>();


    private boolean gameStarted = false;
    private int currentPlayerId;
    private int currentPlayerIndex;
    private ServerPlayer currentPlayer;
    private final CardsOnTable currentCardsOnTable = new CardsOnTable(); 
    private int lastPlayedPlayerId;

    private final ServerPlayer admin;
    private final String name;
    private final int size;
    private ServerGameStats gameStats;
    
    public ServerGameSession(ServerPlayer admin, String lobbyName, int lobbySize){
        this.admin = admin;
        this.name = lobbyName;
        this.size = lobbySize;
        this.gameStats = new ServerGameStats();
    }

    public ServerPlayer getAdmin() {
        return admin;
    }

    public String getName() {
        return name;
    }

    public int getSize() {
        return size;
    }

    public boolean isAdmin(ServerPlayer player) {
        return admin.equals(player);
    }

    public void addPlayer(ServerPlayer player){
        System.out.println("lobby (" + this.name + "): player " + player.getName() + " joined");
        playersInSession.put(player.getClientId(), player);

        gameStats.addPlayer(player.getName());
    }

    public void removePlayer(ServerPlayer player) {
        System.out.println("lobby (" + this.name + "): player " + player.getName() + " left");
        playersInSession.remove(player.getClientId());
        
        // TODO:
        // handle gameStats when a player left
    }

    // Stream is more efficient
    public Stream<ServerPlayer> getPlayersInSession(){
        return playersInSession.values().stream();
    }

    public String[] getPlayerNames() {
        return playersInSession.values().stream().map(player -> player.getName()).toArray(String[]::new);
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public void startGame(){
        finishedPlayers.clear();
        gameHandler = new InGameHandler(this);

        ArrayList<ArrayList<Integer>> cardsInHands = Deck.dealCards(getPlayersCount());
        int i = 0;
        for(int playerId : playersInSession.keySet()){
            playerHands.put(playerId, new Hand(cardsInHands.get(i)));
            playerIds.add(playerId);
            ServerPlayer player = playersInSession.get(playerId);
            player.isInGame = true;
            i++;
        }

        Random rand = new Random();
        this.currentPlayerIndex = rand.nextInt(this.playersInSession.size());
        this.currentPlayerId = playerIds.get(this.currentPlayerIndex);
        this.currentPlayer = this.playersInSession.get(this.currentPlayerId);

        this.gameStarted = true;

    }

    public InGameHandler getInGameHandler(){
        return gameHandler;
    }

    public int getCurrentPlayerId(){
        return this.currentPlayerId;
    }

    public ServerPlayer getCurrentPlayer(){
        return this.playersInSession.get(this.currentPlayerId);
    }

    public String getCurrentPlayerName(){
        return currentPlayer.getName();
    }

    public boolean canPlayCards(int playerId, CardsOnTable cards){
        System.out.println(playerHands.get(playerId).containsCards(cards));
        System.out.println(GameRules.canPlayCard(currentCardsOnTable, cards));
        return playerHands.get(playerId).containsCards(cards) && GameRules.canPlayCard(currentCardsOnTable, cards);
    }

    public boolean canPassTurn(int playerId){
        return GameRules.canPassTurn(this.currentCardsOnTable);
    }

    private void playCards(CardsOnTable cards){
        this.currentCardsOnTable.set(cards);
        for(int i = 0; i < currentCardsOnTable.getNumCards(); i++){
            this.playerHands.get(currentPlayerId).removeCard(currentCardsOnTable.getCard().getId());
        }
    }

    private void nextPlayer(){
        this.currentPlayerIndex = (this.currentPlayerIndex + 1) % getPlayersCount();
        this.currentPlayerId = this.playerIds.get(this.currentPlayerIndex);
        this.currentPlayer = this.playersInSession.get(this.currentPlayerId);

        if(this.currentPlayerId == this.lastPlayedPlayerId){
            System.out.println("=== TRICK FINISHED ===");
            System.out.println("Last played player: " + this.lastPlayedPlayerId);
            System.out.println("Next player: " + this.currentPlayerId);
            this.currentCardsOnTable.clear();
        }
    }

    public void playerPlayedCards(int playerId, CardsOnTable cardsOnTable){
        this.playCards(cardsOnTable);

        this.lastPlayedPlayerId = playerId;

        this.nextPlayer();
    }

    public void playerPassedTurn(){
        this.nextPlayer();
    }

    public int getPlayersCount(){
        return this.playersInSession.size();
    }

    public Map<Integer, Hand> getPlayerHands(){
        return playerHands;
    }

    public boolean startedNewStack(){
        return this.currentCardsOnTable.isEmpty();
    }

    public boolean isGameOver() {
        long playersWithCards = playerHands.values().stream()
                .filter(hand -> !hand.isEmpty())
                .count();

        return playersWithCards <= 1;
    }


    public Integer getPlayerWithEmptyHand() {
        return playerHands.entrySet().stream()
                .filter(e -> e.getValue().isEmpty())
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    public ServerPlayer getPlayerById(int playerId) {
        return playersInSession.get(playerId);
    }

    public Map<String, Integer> awardPointToPlayer(String playerName, int points) {
        gameStats.addPoints(playerName, points);
        return gameStats.getAllPoints();
    }

    public Integer consumeNewFinishedPlayerId() {
        for (Map.Entry<Integer, Hand> e : playerHands.entrySet()) {
            int id = e.getKey();
            Hand hand = e.getValue();

            if (hand.isEmpty() && !finishedPlayers.contains(id)) {
                finishedPlayers.add(id);
                return id;
            }
        }
        return null;
    }







}
