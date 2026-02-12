package server.model;

import java.util.Map;
import java.util.Objects;

import packets.server.ErrorPacket;
import packets.server.connection.ConfirmLoggingPacket;
import packets.server.connection.ConnectionErrorPacket;
import packets.server.ingame.CardPlayedPacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.server.ingame.InitialHandPacket;
import packets.server.ingame.InvalidCardPacket;
import packets.server.ingame.StartedNewStackPacket;
import packets.server.ingame.TurnPassedPacket;
import packets.server.ingame.TrickPacket;
import packets.server.pregame.JoinedLobbyPacket;
import packets.server.pregame.ActiveLobbiesPacket;
import packets.server.pregame.InvalidLobbyPacket;
import packets.server.pregame.LobbyCreatedPacket;
import packets.server.pregame.LobbyClosedPacket;
import packets.server.pregame.PlayerJoinedLobbyPacket;
import packets.server.pregame.PlayerLeftLobbyPacket;
import packets.server.pregame.PlayersInLobbyPacket;
import server.networking.Client;
import shared.CardsOnTable;
import shared.Hand;
import shared.LobbyData;
import packets.server.ingame.StartExchangePacket;
import packets.server.ingame.UpdateHandPacket;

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

    @Override
    public boolean equals(Object obj) {
        if (obj == this)
            return true;
        if (!(obj instanceof ServerPlayer other))
            return false;

        // Using Objects.equals is for safety
        return Objects.equals(this.getClientId(), other.getClientId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClientId());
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
        this.client.send(new ConfirmLoggingPacket(this.playerName));
    }

    public void loginFailed(){
        this.client.send(new ConnectionErrorPacket("You need to login first or there were a problem logging in"));
    }

    public void notifyActiveLobbies(LobbyData[] lobbies) {
        this.client.send(new ActiveLobbiesPacket(lobbies));
    }

    public void notifyLobbyCreated(String lobbyName) {
        this.client.send(new LobbyCreatedPacket(lobbyName));
    }

    public void notifyLobbyClosed() {
        this.client.send(new LobbyClosedPacket());
    }

    public void notifyJoinedLobby(String lobbyName) {
        this.client.send(new JoinedLobbyPacket(lobbyName));
    }

    public void sendPlayerNamesInLobby(String[] playerNames, String adminName) {
        this.client.send(new PlayersInLobbyPacket(playerNames, adminName));
    }

    public void notifyPlayerJoinedLobby(String playerName) {
        this.client.send(new PlayerJoinedLobbyPacket(playerName));
    }

    public void notifyPlayerLeftLobby(String playerName) {
        this.client.send(new PlayerLeftLobbyPacket(playerName));
    }

    public void notifyInvalidLobby() {
        this.client.send(new InvalidLobbyPacket());
    }

    public void joinGame(ServerGameSession gameSession){
        this.gameSession = gameSession;
    }

    public void gameFailed(){
        this.client.send(new ErrorPacket("You need to be in game or there were a problem joining a game"));
    }

    public void leaveGame() {
        this.gameSession = null;
    }

    public void dealCards(Hand hand){
        this.isInGame = true;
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

    public void notifyCardsPlayed(CardsOnTable cards){
        this.client.send(new CardPlayedPacket(
                cards.getCardId(),
                cards.getNumCards(),
                cards.getNumChameleons(),
                cards.getNumMosquitos()
        ));
    }

    public void notifyTurnPassed(){
        this.client.send(new TurnPassedPacket());
    }

    public void notifyStartedNewStack(){
        this.client.send(new StartedNewStackPacket());
    }

    public void notifyTrickPoints(String winnerName, Map<String, Integer> scores){
        this.client.send(new TrickPacket(winnerName, scores));
    }

    public void notifyExchangeStart(String partnerName, boolean amISender) {
        this.client.send(new packets.server.ingame.StartExchangePacket(partnerName, amISender));
    }

    public void notifyHandUpdate(Hand hand){
        this.client.send(new packets.server.ingame.UpdateHandPacket(hand.getCards()));
    }
    public void notifyTeamInfo(String myTeam, String partnerName, Map<String, String> playerTeams) {
        this.client.send(new TeamInfoPacket(myTeam, partnerName, playerTeams));
    }


}
