package packets.server.connection;

import packets.shared.ConnectionPacket;

public class ConfirmLoggingPacket implements ConnectionPacket
{
    private static final long serialVersionUID = 1L;

    public final String name;

    public ConfirmLoggingPacket(String name){
        this.name = name;
    }
}