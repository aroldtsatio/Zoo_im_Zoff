package packets.client.connection;

import java.io.Serializable;

public class DisconnectPlayerPacket implements Serializable
{
    private static final long serialVersionUID = 1L;

    public final int id;

    public DisconnectPlayerPacket(int id){
        this.id = id;
    }
}
