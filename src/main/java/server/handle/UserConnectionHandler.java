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

            System.out.println("Client " +  playerName + " with id " + player.getClientId() + " joined the game."); 

            player.loginWithName(playerName);
            ServerManager.addPlayer(playerName, player);

            // temp
            ServerManager.gameSession.addPlayer(player);
            player.joinGame(ServerManager.gameSession);
        }
    }
}
