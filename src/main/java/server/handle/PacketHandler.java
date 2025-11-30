package server.handle;

import packets.Packet;
import packets.shared.PreGamePacket;
import server.ServerManager;
import server.model.ServerGameSession;
import packets.shared.ConnectionPacket;

public class PacketHandler {
    private final int clientId;
    private final UserConnectionHandler userConnectionHandler;
    private PreGameHandler preGameHandler;

    public PacketHandler(int clientId){
        this.clientId = clientId;
        this.userConnectionHandler = new UserConnectionHandler(clientId);
    }

    public void handlePacket(Packet packet)
    {
        if (packet instanceof ConnectionPacket connectionPacket)
        {
            userConnectionHandler.handlePacket(connectionPacket);
            if (this.preGameHandler == null && userConnectionHandler.isConnected()){
                this.preGameHandler = new PreGameHandler(ServerManager.getPlayerName(clientId));
            }
        }
        else if (userConnectionHandler.isConnected() && packet instanceof PreGamePacket preGamePacket)
        {
            preGameHandler.handlePacket(preGamePacket);
        }else if (preGameHandler.isInGame() && packet instanceof InGameHandler){

        }
    }
}
