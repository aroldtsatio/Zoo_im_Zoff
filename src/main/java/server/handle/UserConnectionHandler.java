package server.handle;

import server.ServerManager;
import server.model.ServerGameSession;
import server.model.ServerPlayer;
import packets.shared.ConnectionPacket;

import packets.client.connection.RequestConnectionPacket;

import packets.server.connection.ConfirmConnectionPacket;



public class UserConnectionHandler {

    private int clientId;
    private boolean isConnected = false;

    public UserConnectionHandler(int clientId){
        this.clientId = clientId;
    }

    public void handlePacket(ConnectionPacket connectionPacket){
        if(connectionPacket instanceof RequestConnectionPacket requestConnectionPacket){
            this.isConnected = true;
            String playerName = requestConnectionPacket.name;
            ServerPlayer player = new ServerPlayer(clientId, playerName);
            ServerManager.addPlayer(playerName, player);
            ServerManager.send(this.clientId, new ConfirmConnectionPacket(this.clientId));
            

            // temp
            ServerManager.gameSession.addPlayer(player);
        }
    }

    public boolean isConnected(){
        return this.isConnected;
    }
}
