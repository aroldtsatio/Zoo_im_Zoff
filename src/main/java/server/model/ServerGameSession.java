package server.model;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.util.List;

import server.handle.InGameHandler;
import shared.CardsOnTable;
import shared.Deck;
import shared.GameRules;
import shared.Hand;

public class ServerGameSession {
    private InGameHandler gameHandler;
    private Map<Integer, ServerPlayer> playersInSession = new ConcurrentHashMap<>();
    private Map<Integer, Hand> playerHands = new ConcurrentHashMap<>();
    private ArrayList<Integer> playerIds = new ArrayList<>();
    private List<Integer> cardsInCurrentTrick = new ArrayList<>();
    private final Set<Integer> finishedPlayers = new HashSet<>();


    private boolean gameStarted = false;
    private int currentPlayerId;
    private int currentPlayerIndex;
    private ServerPlayer currentPlayer;
    private final CardsOnTable currentCardsOnTable = new CardsOnTable();
    private int lastPlayedPlayerId = -1;

    private final ServerPlayer admin;
    private final String name;
    private final int size;
    private ServerGameStats gameStats;
    private int activePlayerCount = 0;
    private boolean isExchangePhase = false;
    private boolean isSecondExchangePhase = false;
    private Map<Integer, Boolean> playersWhoExchanged = new ConcurrentHashMap<>();
    private int roundNumber = 0;
    private List<Integer> finishingOrder = new ArrayList<>();

    private Map<Integer, String> playerTeams = new ConcurrentHashMap<>();
    private Map<Integer, Boolean> isBigInTeam = new ConcurrentHashMap<>();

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

        // TODO: handle gameStats when a player left
    }

    public Stream<ServerPlayer> getPlayersInSession(){
        return playersInSession.values().stream();
    }

    public String[] getPlayerNames() {
        return playersInSession.values().stream()
                .map(p -> p.getName())
                .toArray(String[]::new);
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public void startGame(){
        finishedPlayers.clear();
        gameHandler = new InGameHandler(this);

        this.roundNumber = 1;
        this.finishingOrder.clear();

        this.gameStats = new ServerGameStats();
        this.playersInSession.values().forEach(p -> this.gameStats.addPlayer(p.getName()));

        this.activePlayerCount = getPlayersCount(); //Spieler mit Karten in Hand von 0 auf Anzahl Spieler setzen, die im Game sind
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
        this.lastPlayedPlayerId = -1;
        this.currentCardsOnTable.clear();

        System.out.println("Round 1");
    }

    public void startNextRound() {
        this.roundNumber++;
        System.out.println("Round " + (this.roundNumber));

        // Winner of last round starts the next round
        int nextStarterId = this.finishingOrder.get(0);

        //Teams must be assigned BEFORE we send any team info to clients
        if (this.roundNumber > 1) {
            assignTeams(); // <-- IMPORTANT: first assign, then notify
        }


        this.gameStats.prepareNextRound();

        Map<String, Integer> resetScores = this.gameStats.getAllPoints();
        this.getPlayersInSession().forEach(pl -> pl.notifyTrickPoints("NEW ROUND", resetScores));


        this.gameStats.setupPointStack();


        this.currentCardsOnTable.clear();
        this.cardsInCurrentTrick.clear();
        this.lastPlayedPlayerId = -1;


        this.activePlayerCount = getPlayersCount();
        ArrayList<ArrayList<Integer>> cardsInHands = Deck.dealCards(getPlayersCount());
        int i = 0;
        for (int playerId : playerIds) {
            playerHands.put(playerId, new Hand(cardsInHands.get(i)));
            i++;
        }

        //Set starting player for the new round
        this.currentPlayerId = nextStarterId;
        this.currentPlayerIndex = playerIds.indexOf(this.currentPlayerId);
        this.currentPlayer = playersInSession.get(this.currentPlayerId);

        //If team mode (round > 1): send TeamInfo to each client
        if (this.roundNumber > 1) {
            // Build map: playerName -> team
            Map<String, String> nameTeams = new HashMap<>();
            for (int id : playerIds) {
                ServerPlayer pl = playersInSession.get(id);
                if (pl != null) {
                    nameTeams.put(pl.getName(), playerTeams.get(id));
                }
            }

            // Send each player: myTeam, partnerName, and all playerTeams
            for (int id : playerIds) {
                ServerPlayer pl = playersInSession.get(id);
                if (pl == null) continue;

                String myTeam = playerTeams.get(id);

                int partnerId = getPartnerOf(id);
                String partnerName = (partnerId != -1 && playersInSession.get(partnerId) != null)
                        ? playersInSession.get(partnerId).getName()
                        : "-";

                pl.notifyTeamInfo(myTeam, partnerName, nameTeams);
            }
        }

        //Start exchange phase
        startExchangePhase();

        //Solo rule + notify exchange start for team players
        for (int playerId : playerIds) {
            ServerPlayer p = playersInSession.get(playerId);
            if (p == null) continue;

            int partnerId = getPartnerOf(playerId);
            String team = playerTeams.get(playerId);

            // SOLO: start stack with up to 2 cards (simplified: auto take first 2)
            if (this.roundNumber > 1 && team != null && team.equals(GameRules.SOLO)) {
                Hand h = playerHands.get(playerId);
                List<Integer> startCards = new ArrayList<>();

                for (int j = 0; j < 2 && !h.getCards().isEmpty(); j++) {
                    int cardId = h.getCards().get(0);
                    h.removeCard(cardId);
                    startCards.add(cardId);
                }

                gameStats.addWonCards(p.getName(), startCards);
                p.notifyHandUpdate(h);
            }
            // TEAM: notify exchange partner + who is sender (small sends first)
            else if (this.roundNumber > 1 && partnerId != -1) {
                String partnerName = playersInSession.get(partnerId).getName();
                boolean isBig = isBigInTeam.getOrDefault(playerId, false);

                //small players send first => amISender = true when !isBig
                p.notifyExchangeStart(partnerName, !isBig);
            }
        }

        //Clear finishing order for the new round ranking
        this.finishingOrder.clear();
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
        //bei Tausch, dürfen keine karten momentan gespielt werden
        if (this.isExchangePhase){
            return false;
        }

        return playerHands.get(playerId).containsCards(cards)
                && GameRules.canPlayCard(currentCardsOnTable, cards);
    }

    public boolean canPassTurn(int playerId){
        return GameRules.canPassTurn(this.currentCardsOnTable);
    }

    private void playCards(CardsOnTable cards){
        this.currentCardsOnTable.set(cards);

        int cardId = cards.getCard().getId();
        int count = cards.getTotalCards();

        for (int i = 0; i < count; i++) {
            this.cardsInCurrentTrick.add(cardId);
        }

        this.playerHands.get(currentPlayerId).removeCards(cards);
    }
    /*
    private void nextPlayer(){
        this.currentPlayerIndex = (this.currentPlayerIndex + 1) % getPlayersCount();
        this.currentPlayerId = this.playerIds.get(this.currentPlayerIndex);
        this.currentPlayer = this.playersInSession.get(this.currentPlayerId);

        if(this.lastPlayedPlayerId != -1 && this.currentPlayerId == this.lastPlayedPlayerId){
            System.out.println("=== TRICK FINISHED ===");
            System.out.println("Last played player: " + this.lastPlayedPlayerId);
            System.out.println("Next player: " + this.currentPlayerId);
            this.currentCardsOnTable.clear();
        }
    }
    */

    private void nextPlayer() {
        int count = 0;
        do {
            this.currentPlayerIndex = (this.currentPlayerIndex + 1) % getPlayersCount();
            this.currentPlayerId = this.playerIds.get(this.currentPlayerIndex);
            this.currentPlayer = this.playersInSession.get(this.currentPlayerId);

            if (this.currentPlayerId == this.lastPlayedPlayerId) {
                this.currentCardsOnTable.clear();
            }
            count++;
        } while (playerHands.get(this.currentPlayerId).isEmpty() && count <= getPlayersCount());
    }


    /*
    public void playerPlayedCards(int playerId, CardsOnTable cardsOnTable){
        this.playCards(cardsOnTable);
        this.lastPlayedPlayerId = playerId;
        this.nextPlayer();
    }
    */

    public void playerPlayedCards(int playerId, CardsOnTable cardsOnTable){
        this.playCards(cardsOnTable);

        if (playerHands.get(playerId).getCards().isEmpty()) {
            System.out.println("Player " + playerId + " has finished!");
            this.finishingOrder.add(playerId);

            ServerPlayer player = playersInSession.get(playerId);

            if (this.roundNumber > 1) {
                int partnerId = getPartnerOf(playerId);
                String team = playerTeams.get(partnerId);
                boolean isSolo = team != null && team.equals(shared.GameRules.SOLO); //TODO: Reicht die abfrage für solo?
                String partnerName = (partnerId != -1) ? playersInSession.get(partnerId).getName() : null;
                //Teampunkte Regel um Zwei Karten zu nehmen und zu teilen (unten auf Seite 6 der Regeln)
                gameStats.distributePointCards(player.getName(), partnerName, isSolo);
                //Löwen/Igel regeln etc.
                int finalPoints = gameStats.calculateFinalRoundScore(player.getName(), null); //Berechnung am Ende, null (keine Handkarten), also keine Minuspunkte)
                System.out.println("Final Score for " + player.getName() + ": " +finalPoints);
            } else {
                System.out.println("Round 1:  Only position");
            }

            this.activePlayerCount--;

            if (this.activePlayerCount <= 1) {
                finishRoundForLoser();
            }
        }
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

    public int finishTrickAndGetPoints() {
        if (lastPlayedPlayerId == -1) {
            return 0;
        }

        ServerPlayer winner = playersInSession.get(lastPlayedPlayerId);
        if (winner == null) {
            return 0;
        }

        String winnerName = winner.getName();
        gameStats.addPoints(winnerName, 1);
        gameStats.addWonCards(winnerName, new ArrayList<>(cardsInCurrentTrick));
        cardsInCurrentTrick.clear();

        return gameStats.getPoints(winnerName);
    }

    public Map<String, Integer> getAllPoints() {
        return gameStats.getAllPoints();
    }

    public String getLastPlayedPlayerName() {
        ServerPlayer winner = playersInSession.get(lastPlayedPlayerId);
        return winner != null ? winner.getName() : null;
    }

    public void finishRoundForLoser() {
        System.out.println("Last Player left");

        //Der Spieler, der noch Karten hat, damit ihm für jeden Löwen punkt abgezogen wird (Teamregel)
        for (Map.Entry<Integer, Hand> entry : playerHands.entrySet()) {
            Hand hand = entry.getValue();
            if (!hand.getCards().isEmpty()) {
                int loserId = entry.getKey();
                ServerPlayer loser = playersInSession.get(loserId);

                this.finishingOrder.add(loserId);

                if (this.roundNumber > 1) {
                    int points = gameStats.calculateFinalRoundScore(loser.getName(), hand.getCards());
                    System.out.println("Loser is " + loser.getName() + " with Score:" + points);
                } else {
                    System.out.println("Round 1 ended. " + loser.getName() + " is the loser");
                }
            }
        }

        startNextRound();
    }

    public void startExchangePhase() { //start von Tauschphase, nach Austeilen ausrufen
        this.isExchangePhase = true;
        this.playersWhoExchanged.clear(); //falls wir neue Runde starten können, kann hier gecleart werden.
        this.isSecondExchangePhase = false;
        System.out.println("Starting exchange phase");
    }

    public void endExchangePhase() {
        this.isExchangePhase = false;
        System.out.println("Ending exchange phase");
    }

    public boolean performCardExchange(int senderId, ArrayList<Integer> cardIds) {
        if (!isExchangePhase) return false;
        if (cardIds == null || cardIds.size() != 2) return false;

        int partnerId = getPartnerIdBasedOnRank(senderId);
        boolean isBig = isBigInTeam.getOrDefault(senderId, false);

        //Phase1: Nur Kleine senden an Große
        if (!isSecondExchangePhase && !isBig) {
            cardExchange(senderId, partnerId, cardIds);
            playersWhoExchanged.put(senderId, true);
        }
        //Phase2: Nur Große senden an Kleine zurück
        else if (isSecondExchangePhase && isBig) {
            cardExchange(senderId, partnerId, cardIds);
            playersWhoExchanged.put(senderId, true);
        } else {
            return false;
        }

        checkExchangeProgress();
        return true;
    }

    private void checkExchangeProgress() {
        int neededExchanges = getPlayersCount() / 2; //Anzahl der Teams

        if (playersWhoExchanged.size() >= neededExchanges) {
            if (!isSecondExchangePhase) {
                //Wechsel von Phase 1 zu Phase 2
                this.isSecondExchangePhase = true;
                this.playersWhoExchanged.clear();
                System.out.println("Phase 1 finished. Big players must now return cards.");

                //benachrichtung an großen in ServerGameSession erstmal drin und die notify Methode
                for (int playerId : playerIds) {
                    if (isBigInTeam.getOrDefault(playerId, false)) {
                        int partnerId = getPartnerIdBasedOnRank(playerId);
                        String partnerName = playersInSession.get(partnerId).getName();
                        playersInSession.get(playerId).notifyExchangeStart(partnerName, true);
                    }
                }
            } else {
                //Phase 2 ist beendet, Spiel kann starten
                endExchangePhase();
                this.isSecondExchangePhase = false;
            }
        }
    }

    public int getPartnerIdBasedOnRank(int senderId) {
        String team = playerTeams.get(senderId);
        if (team == null || team.equals(GameRules.SOLO)) return -1;

        //Spieler im gleichen Team
        for (Map.Entry<Integer, String> entry : playerTeams.entrySet()) {
            if (entry.getValue().equals(team) && !entry.getKey().equals(senderId)) {
                return entry.getKey();
            }
        }
        return -1;
    }

    private boolean isSenderAllowedToGive(int senderId) {
        // Nur der "Kleine" darf zuerst senden
        return Boolean.FALSE.equals(isBigInTeam.get(senderId));
    }

    private void cardExchange(int fromPlayerId, int toPlayerId, ArrayList<Integer> cardIds) {
        Hand senderHand = playerHands.get(fromPlayerId);
        Hand receiverHand = playerHands.get(toPlayerId);

        if (senderHand != null && receiverHand != null) {
            for (int cardId : cardIds) {
                senderHand.removeCard(cardId);
            }
            receiverHand.addCards(cardIds);
            System.out.println("Card exchanged from " + fromPlayerId + " to " + toPlayerId);
        }
    }

    public int getPartnerOf(int playerId) {
        return getPartnerIdBasedOnRank(playerId);
    }

    public boolean isExchangePhase() {
        return this.isExchangePhase;
    }

    public int getRoundNumber() {
        return this.roundNumber;
    }

    public void assignTeams() {
        int count = getPlayersCount();
        playerTeams.clear();
        isBigInTeam.clear();

        if (count == 4) {
            setTeam(0, 2, GameRules.TEAM_RED);
            setTeam(1, 3, GameRules.TEAM_YELLOW);
        }
        else if (count == 5) {
            setTeam(0, 3, GameRules.TEAM_RED);
            setTeam(1, 4, GameRules.TEAM_YELLOW);
            setSolo(2);
        }
        else if (count == 6) {
            setTeam(0, 3, GameRules.TEAM_RED);
            setTeam(1, 4, GameRules.TEAM_YELLOW);
            setTeam(2, 5, GameRules.TEAM_BLUE);
        }
        else if (count == 7) {
            setTeam(0, 4, GameRules.TEAM_RED);
            setTeam(1, 5, GameRules.TEAM_YELLOW);
            setTeam(2, 6, GameRules.TEAM_BLUE);
            setSolo(3);
        }
    }

    private void setTeam(int bigRankIdx, int smallRankIdx, String teamName) {
        int bigId = finishingOrder.get(bigRankIdx);
        int smallId = finishingOrder.get(smallRankIdx);

        playerTeams.put(bigId, teamName);
        playerTeams.put(smallId, teamName);

        isBigInTeam.put(bigId, true);  //Der besser Platzierte ist der Grpße
        isBigInTeam.put(smallId, false); //Der schlechter Platzierte ist der Kleine
    }

    // Hilfsmethode für Einzelspieler (Einzelmücke)
    private void setSolo(int rankIdx) {
        int soloId = finishingOrder.get(rankIdx);
        playerTeams.put(soloId, GameRules.SOLO);
        isBigInTeam.put(soloId, true); //anders vllt.?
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
