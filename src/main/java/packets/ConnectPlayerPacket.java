package packets;

import java.io.Serializable;

public class ConnectPlayerPacket implements Serializable
{
    private static final long serialVersionUID = 1L;

    public int    id;
    public String name;


    public ConnectPlayerPacket(String name){
        this.name = name;
    }
    public ConnectPlayerPacket(int id, String name){
        this.id = id;
        this.name = name;
    }
}


