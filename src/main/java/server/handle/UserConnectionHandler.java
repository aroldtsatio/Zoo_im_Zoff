package server.handle;

import server.ServerManager;
import server.model.ServerGameSession;
import server.model.ServerPlayer;
import packets.shared.ConnectionPacket;

import packets.client.connection.RequestConnectionPacket;

import packets.server.connection.ConfirmConnectionPacket;



public class UserConnectionHandler {

    private ServerPlayer player;
    private boolean isConnected = false;

    public UserConnectionHandler(ServerPlayer player){
        this.player = player;
    }

    public void handlePacket(ConnectionPacket connectionPacket){
        if(connectionPacket instanceof RequestConnectionPacket requestConnectionPacket){
            this.isConnected = true;
            String playerName = requestConnectionPacket.name;
            ServerManager.addPlayer(playerName, player);
            player.login();
            ServerManager.send(this.clientId, new ConfirmConnectionPacket(this.clientId));
            

            // temp
            ServerManager.gameSession.addPlayer(player);
        }
    }

    public boolean isConnected(){
        return this.isConnected;
    }
}
