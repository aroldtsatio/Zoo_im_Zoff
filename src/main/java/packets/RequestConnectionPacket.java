package packets;

import java.io.Serializable;

public class RequestConnectionPacket implements Serializable
{
    private static final long serialVersionUID = 1L;

    public String name;

    public RequestConnectionPacket(String name){
        this.name = name;
    }
}
