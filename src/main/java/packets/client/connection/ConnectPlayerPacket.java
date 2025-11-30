package packets.client.connection;

import packets.shared.ConnectionPacket;

public class ConnectPlayerPacket implements ConnectionPacket
{
    private static final long serialVersionUID = 2L;

    public final int    id;
    public final String name;

    public ConnectPlayerPacket(int id,String name){
        this.id   = id;
        this.name = name;
    }
}
