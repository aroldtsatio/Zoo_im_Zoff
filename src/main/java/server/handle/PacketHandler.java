package server.handle;

import packets.Packet;
import packets.shared.PreGamePacket;
import server.ServerManager;
import server.model.ServerPlayer;
import packets.shared.ConnectionPacket;

public class PacketHandler {
    private final ServerPlayer player;
    private final UserConnectionHandler userConnectionHandler;
    private PreGameHandler preGameHandler;
    private InGameHandler inGameHandler;

    public PacketHandler(ServerPlayer player){
        this.player = player;
        this.userConnectionHandler = new UserConnectionHandler(this.player);
    }

    public void handlePacket(Packet packet)
    {
        if (packet instanceof ConnectionPacket connectionPacket)
        {
            this.userConnectionHandler.handlePacket(connectionPacket);
            if (!player.isConnected()){
                this.preGameHandler = new PreGameHandler(this.player);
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
