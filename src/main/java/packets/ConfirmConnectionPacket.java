package packets;

import java.io.Serializable;

public class ConfirmConnectionPacket implements Serializable
{
    private static final long serialVersionUID = 1L;

    public final int    id;
    public final String name;

    public ConfirmConnectionPacket(int id, String name){
        this.id   = id;
        this.name = name;
    }
}
