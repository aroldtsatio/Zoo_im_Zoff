package server.handle;

import server.ServerManager;

import packets.shared.ConnectionPacket;

import packets.client.connection.ConnectPlayerPacket;

import packets.server.connection.ConfirmConnectionPacket;



public class UserConnectionHandler {

    private int clientId;

    public UserConnectionHandler(int ClientId){
        this.clientId = clientId;
    }

    public void handlePacket(ConnectionPacket connectionPacket){
        if(connectionPacket instanceof ConnectPlayerPacket connectPlayerPacket){
            ServerManager.send(this.clientId, new ConfirmConnectionPacket());
        }

    }
}
