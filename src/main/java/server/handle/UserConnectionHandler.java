package server.handle;

import packets.connection.ConfirmConnectionPacket;
import server.networking.Server;

public class UserConnectionHandler {

    private int ClientId;

    public UserConnectionHandler(int ClientId){
        this.ClientId = ClientId;
        Server.send(ClientId, new ConfirmConnectionPacket(ClientId));
    }

    public PreGameHandler handle(Connection connection, Packet packet){

    }
}
