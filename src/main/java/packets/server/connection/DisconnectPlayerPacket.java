package packets.server.connection;

import packets.shared.ConnectionPacket;

public class DisconnectPlayerPacket implements ConnectionPacket
{
    private static final long serialVersionUID = 1L;

    public final int id;

    public DisconnectPlayerPacket(int id){
        this.id = id;
    }
}
