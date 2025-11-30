package server.handle;

import packets.Packet;
import packets.shared.PreGamePacket;
import packets.shared.ConnectionPacket;

public class PacketHandler {
    private final int clientId;
    private final UserConnectionHandler userConnectionHandler;
    private final PreGameHandler preGameHandler;

    public PacketHandler(int clientId){
        this.clientId = clientId;
        this.userConnectionHandler = new UserConnectionHandler(clientId);
        this.preGameHandler = new PreGameHandler(clientId);
    }

    public void handlePacket(Packet packet)
    {
        if (packet instanceof ConnectionPacket connectionPacket)
        {
            userConnectionHandler.handlePacket(connectionPacket);
        }
        if (packet instanceof PreGamePacket PreGamePacket)
        {
            preGameHandler.handlePacket(preGameHandler);
        }
    }
}
