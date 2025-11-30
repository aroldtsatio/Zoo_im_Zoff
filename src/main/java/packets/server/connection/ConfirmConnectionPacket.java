package packets.server.connection;

import packets.shared.ConnectionPacket;

public class ConfirmConnectionPacket implements ConnectionPacket
{
    private static final long serialVersionUID = 1L;

    public final int id;

    public ConfirmConnectionPacket(int id){
        this.id   = id;
    }
}
