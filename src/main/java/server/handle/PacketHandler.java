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
        this.preGameHandler = new PreGameHandler(this.player);
    }

    public void handlePacket(Packet packet)
    {
        if (!player.isConnected){
            if (packet instanceof ConnectionPacket connectionPacket)
            {
                this.userConnectionHandler.handlePacket(connectionPacket);
            }else
            {
                player.loginFailed();
            }

        }else if (!player.isInGame)
        {
            if (packet instanceof PreGamePacket preGamePacket)
            {
                this.preGameHandler.handlePacket(preGamePacket);
            }else
            {
                player.gameFailed();
            }
        }
        else if (packet instanceof InGameHandler)
        {
            if(this.inGameHandler == null)
            {
                this.inGameHandler = this.player.getGameSession().getInGameHandler();
            }
            inGameHandler.handlePacketFromPlayer(packet, this.player);
        }
        
    }
}
