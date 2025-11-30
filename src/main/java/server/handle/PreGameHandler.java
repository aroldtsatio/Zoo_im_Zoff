package server.handle;

import packets.client.pregame.StartGamePacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.shared.PreGamePacket;
import server.ServerManager;
import server.model.ServerGameSession;

public class PreGameHandler {

    private String playerName;
    private boolean inGame = false;

    private ServerGameSession gameSession;

    public PreGameHandler(String playerName){
        this.playerName = playerName;
    }

    public void handlePacket(PreGamePacket preGamePacket){
        // TODO lobbys (Fede?)
        // if (preGamePacket instanceof CreateServerPacket){

        // }
        // else if (preGamePacket instanceof JoinServerPacket){

        // }
        if (preGamePacket instanceof StartGamePacket startGamePacket){
            System.out.println("Game has started.");
            this.inGame = true;

            ServerManager.gameSession.startGame(startGamePacket.playersCount);

            //TODO see playerId
            ServerManager.gameSession.sendToAllPlayersInSession(new CurrentPlayerPacket(0, playerName));
        }

    }

    public boolean isInGame(){
        return inGame;
    }

    public InGameHandler getInGameHandler(){
        //fix
        return ServerManager.getInGameHandler(gameSession);
    }

}