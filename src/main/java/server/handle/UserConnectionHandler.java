package server.handle;

import server.ServerManager;

import packets.shared.ConnectionPacket;

import packets.client.connection.RequestConnectionPacket;

import packets.server.connection.ConfirmConnectionPacket;



public class UserConnectionHandler {

    private int clientId;

    public UserConnectionHandler(int clientId){
        this.clientId = clientId;
    }

    public void handlePacket(ConnectionPacket connectionPacket){
        if(connectionPacket instanceof RequestConnectionPacket){
            ServerManager.send(this.clientId, new ConfirmConnectionPacket(this.clientId));
        }

    }
}
