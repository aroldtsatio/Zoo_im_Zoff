package packets;

import java.io.Serializable;

public class ConnectionErrorPacket implements Serializable {
    private static final long serialVersionUID = 1L;
    private String error;

    public ConnectionErrorPacket(String error) {
        this.error = error;
    }
}
