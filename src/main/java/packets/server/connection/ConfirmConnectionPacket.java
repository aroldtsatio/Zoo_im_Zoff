package packets.server.connection;

import java.io.Serializable;

public class ConfirmConnectionPacket implements Serializable
{
    private static final long serialVersionUID = 1L;

    public final int id;

    public ConfirmConnectionPacket(int id){
        this.id   = id;
    }
}
