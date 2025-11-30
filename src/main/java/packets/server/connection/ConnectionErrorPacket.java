package packets.server.connection;

import packets.shared.ConnectionPacket;

public class ConnectionErrorPacket implements ConnectionPacket {
    private static final long serialVersionUID = 1L;
    public final String message;

    public ConnectionErrorPacket(String error) {
        this.message = error;
    }
}
