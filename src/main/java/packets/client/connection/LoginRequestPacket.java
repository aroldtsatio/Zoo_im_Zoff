package packets.client.connection;

import packets.shared.ConnectionPacket;

public class LoginRequestPacket implements ConnectionPacket{
    private static final long serialVersionUID = 1L;
    public final String username;
    public final String password;

    public LoginRequestPacket(String username, String password) {
        this.username = username;
        this.password = password;
    }

}
