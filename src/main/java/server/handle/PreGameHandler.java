package server.handle;

import packets.client.pregame.StartGamePacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.shared.PreGamePacket;
import server.ServerManager;
import server.model.ServerGameSession;
import server.model.ServerPlayer;

import java.util.Map;

import assets.Hand;

public class PreGameHandler {

    private ServerPlayer player;
    private boolean inGame = false;

    private ServerGameSession gameSession;

    public PreGameHandler(ServerPlayer player){
        this.player = player;
    }

    public void handlePacket(PreGamePacket preGamePacket){
        // TODO lobbys (Fede?)
        // if (preGamePacket instanceof CreateServerPacket){
        //      this.gameSession = ServerManager.createGameSession();
        // }
        // else if (preGamePacket instanceof JoinServerPacket){

        // }
        if (preGamePacket instanceof StartGamePacket startGamePacket){
            System.out.println("Game has started.");

            //temp
            this.gameSession = ServerManager.gameSession;


            System.out.println("Starting game with " + this.gameSession.getPlayersCount() + " players");
            this.gameSession.startGame();
            System.out.println("dealing cards...");
            this.broadcastGameStart(this.gameSession.getCurrentPlayerName());
            System.out.println("cards dealt.");
        }

    }

    public void broadcastGameStart(String currentPlayerName){
        Map<Integer, Hand> hands = this.gameSession.getPlayerHands();
        this.gameSession.getPlayersInSession().forEach(player -> {
            player.dealCards(hands.get(player.getClientId())); 
            player.notifyCurrentTurn(currentPlayerName);
            System.out.println("it's " + currentPlayerName + " turn");
        } );
    }

}