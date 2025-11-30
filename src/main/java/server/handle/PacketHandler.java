package server.handle;

import packets.Packet;
import packets.shared.PreGamePacket;
import server.ServerManager;
import packets.shared.ConnectionPacket;

public class PacketHandler {
    private final int clientId;
    private final UserConnectionHandler userConnectionHandler;
    private PreGameHandler preGameHandler;
    private InGameHandler inGameHandler;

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
            this.preGameHandler.handlePacket(preGamePacket);
        }else if (preGameHandler.isInGame() && packet instanceof InGameHandler){
            if(this.inGameHandler == null){
                this.inGameHandler = this.preGameHandler.getInGameHandler();
            }
            inGameHandler.handlePacket(packet);
        }
    }
}
