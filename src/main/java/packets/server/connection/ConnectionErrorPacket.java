package packets.server.connection;

import java.io.Serializable;

public class ConnectionErrorPacket implements Serializable {
    private static final long serialVersionUID = 1L;
    public final String message;

    public ConnectionErrorPacket(String error) {
        this.message = error;
    }
}
