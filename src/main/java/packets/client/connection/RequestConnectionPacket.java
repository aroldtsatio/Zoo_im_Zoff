package packets.client.connection;

import packets.shared.ConnectionPacket;

public class RequestConnectionPacket implements ConnectionPacket
{
    private static final long serialVersionUID = 1L;

    public final String name;

    public RequestConnectionPacket(String name){
        this.name = name;
    }
}
