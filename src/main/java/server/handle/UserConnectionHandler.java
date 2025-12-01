package server.handle;

import server.ServerManager;
import server.model.ServerGameSession;
import server.model.ServerPlayer;
import packets.shared.ConnectionPacket;

import packets.client.connection.RequestConnectionPacket;

import packets.server.connection.ConfirmConnectionPacket;



public class UserConnectionHandler {

    private ServerPlayer player;

    public UserConnectionHandler(ServerPlayer player){
        this.player = player;
    }

    public void handlePacket(ConnectionPacket connectionPacket){
        if(connectionPacket instanceof RequestConnectionPacket requestConnectionPacket){
            String playerName = requestConnectionPacket.name;
            ServerManager.addPlayer(playerName, player);
            player.loginWithName(playerName);

            // temp
            ServerManager.gameSession.addPlayer(player);
            player.joinGame(ServerManager.gameSession);
        }
    }
}
