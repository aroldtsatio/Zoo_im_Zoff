package server.handle;

import packets.client.pregame.StartGamePacket;
import packets.shared.PreGamePacket;
import server.ServerManager;

public class PreGameHandler {

    private int playerId;

    public PreGameHandler(int ClientId){
        this.playerId = playerId;
    }

    public void handlePacket(PreGamePacket preGamePacket){
        // TODO lobbys (Fede?)
        // if (preGamePacket instanceof CreateServerPacket){

        // }
        // else if (preGamePacket instanceof JoinServerPacket){

        // }
        if (preGamePacket instanceof StartGamePacket){
            InGameHandler
            ServerManager.send(this.playerId, new ConfirmConnectionPacket(this.playerId));
        }

    }

}