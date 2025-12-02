package packets.server.connection;

import packets.shared.ConnectionPacket;

public class ConnectionErrorPacket implements ConnectionPacket {
    private static final long serialVersionUID = 1L;
    public final String error;

    public ConnectionErrorPacket(String error) {
        this.error = error;
    }
}
