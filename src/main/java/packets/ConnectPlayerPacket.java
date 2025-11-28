package packets;

import java.io.Serializable;

public class ConnectPlayerPacket implements Serializable
{
    private static final long serialVersionUID = 2L;

    public int    id;
    public String name;

    public ConnectPlayerPacket(int id,String name){
        this.name = name;
    }
}
