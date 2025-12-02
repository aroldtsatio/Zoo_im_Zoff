package packets.server;

import packets.Packet;

public class ErrorPacket implements Packet{
    private static final long serialVersionUID = 1L;
    public final String error;

    public ErrorPacket(String error){
        this.error = error;
    }
}
