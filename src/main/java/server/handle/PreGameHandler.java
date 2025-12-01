package server.handle;

import packets.client.pregame.StartGamePacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.shared.PreGamePacket;
import server.ServerManager;
import server.model.ServerGameSession;
import server.model.ServerPlayer;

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

            this.gameSession.startGame(startGamePacket.playersCount);
            this.broadcastGameStart(this.gameSession.getCurrentPlayerName());
        }

    }

    public boolean isInGame(){
        return inGame;
    }

    public void broadcastGameStart(String currentPlayerName){
        this.gameSession.getPlayersInSession().forEach(player -> player.notifyGameStart(currentPlayerName));
    }

}