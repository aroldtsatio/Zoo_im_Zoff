package server.handle;

import packets.client.pregame.StartGamePacket;
import packets.client.pregame.LeaveGamePacket;
import packets.shared.PreGamePacket;
import server.ServerManager;
import server.model.ServerGameSession;
import server.model.ServerPlayer;
import shared.Hand;

import java.util.Map;

import packets.client.pregame.CreateLobbyPacket;
import packets.client.pregame.GetLobbiesPacket;
import packets.client.pregame.JoinLobbyPacket;

public class PreGameHandler {

    private ServerPlayer player;

    private ServerGameSession gameSession;

    public PreGameHandler(ServerPlayer player){
        this.player = player;
    }

    public void handlePacket(PreGamePacket preGamePacket){
        if (preGamePacket instanceof GetLobbiesPacket){
            player.notifyActiveLobbies(ServerManager.getActiveLobbies());
        }
        else if (preGamePacket instanceof CreateLobbyPacket lobbyPacket){
            this.gameSession = ServerManager.createGameSession(player, lobbyPacket.lobbyName, lobbyPacket.lobbySize);

            this.gameSession.addPlayer(player);
            player.joinGame(this.gameSession);

            player.sendPlayerNamesInLobby(new String[] {player.getName()}, player.getName());
            player.notifyLobbyCreated(this.gameSession.getName());
        }
        else if (preGamePacket instanceof JoinLobbyPacket joinPacket){
            System.out.println("player " + player.getName() + " wants to join lobby " + joinPacket.lobbyName);
            if (!ServerManager.isValidSession(joinPacket.lobbyName)){
                System.out.println("player " + player.getName() + " wants to join invalid lobby " + joinPacket.lobbyName);
                player.notifyInvalidLobby();
            } else {
                System.out.println("player " + player.getName() + " wants to join lobby " + joinPacket.lobbyName);

                this.gameSession = ServerManager.getSession(joinPacket.lobbyName);

                // it is saved to avoid duplicated of the same player
                String[] playerNames = this.gameSession.getPlayerNames();

                this.gameSession.addPlayer(player);
                this.broadcastPlayerJoin(player.getName());
                player.joinGame(this.gameSession);

                player.sendPlayerNamesInLobby(playerNames, this.gameSession.getAdmin().getName());
                player.notifyJoinedLobby(joinPacket.lobbyName);
            }
        } else if (preGamePacket instanceof LeaveGamePacket) {
            handlePlayerLeaving(player);
        } else if (preGamePacket instanceof StartGamePacket startGamePacket){
            if (this.gameSession == null) {
                // TODO:
                return;
            }

            if (!gameSession.isAdmin(this.player)) {
                System.out.println("player " + this.player.getName() + " tried to start the game");
                return;
            }

            System.out.println("Game has started.");

            System.out.println("Starting game with " + this.gameSession.getPlayersCount() + " players");
            this.gameSession.startGame();
            System.out.println("dealing cards...");
            this.broadcastGameStart(this.gameSession.getCurrentPlayerName());
            System.out.println("cards dealt.");
        }

    }

    private void broadcastGameStart(String currentPlayerName){
        Map<Integer, Hand> hands = this.gameSession.getPlayerHands();
        this.gameSession.getPlayersInSession().forEach(player -> {
            player.dealCards(hands.get(player.getClientId())); 
            player.notifyCurrentTurn(currentPlayerName);
        } );
        System.out.println("it's " + currentPlayerName + " turn");
    }

    private void broadcastPlayerJoin(String playerName) {
        this.gameSession.getPlayersInSession().forEach(player -> {
            player.notifyPlayerJoinedLobby(playerName);
        } );
    }
    
    private static void broadcastCloseLobby(ServerGameSession gameSession) {
        gameSession.getPlayersInSession().forEach(player -> {
            if(!gameSession.isAdmin(player)){
                player.notifyLobbyClosed();
            }
        } );
    }
    
    private static void broadcastPlayerLeftLobby(ServerGameSession gameSession, String playerName) {
        gameSession.getPlayersInSession().forEach(player -> {
            player.notifyPlayerLeftLobby(playerName);
        } );
    }

    public static void handlePlayerLeaving(ServerPlayer player) {
        ServerGameSession gameSession = player.getGameSession();
        if (player.equals(gameSession.getAdmin())) {
            // handle admin leaving
            broadcastCloseLobby(gameSession);
            ServerManager.deleteGameSession(gameSession);
            return;
        } 

        gameSession.removePlayer(player);
        player.leaveGame();

        broadcastPlayerLeftLobby(gameSession, player.getName());
    }
}
