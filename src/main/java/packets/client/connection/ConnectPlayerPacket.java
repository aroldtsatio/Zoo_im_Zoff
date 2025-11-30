package packets.client.connection;

import java.io.Serializable;

public class ConnectPlayerPacket implements Serializable
{
    private static final long serialVersionUID = 2L;

    public final int    id;
    public final String name;

    public ConnectPlayerPacket(int id,String name){
        this.id   = id;
        this.name = name;
    }
}
