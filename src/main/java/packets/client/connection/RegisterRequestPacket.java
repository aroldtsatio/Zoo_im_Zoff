package packets.client.connection;

import packets.shared.ConnectionPacket;

public class RegisterRequestPacket implements ConnectionPacket {
    private static final long serialVersionUID = 1L;
    public final String username;
    public final String password; // erstmal ohne hash

    public RegisterRequestPacket(String username, String password) {
        this.username = username;
        this.password = password;
    }
}