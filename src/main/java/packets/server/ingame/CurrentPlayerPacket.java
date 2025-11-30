package packets.server.ingame;

import java.io.Serializable;

public class CurrentPlayerPacket implements Serializable {
    private static final long serialVersionUID = 2L;
    public final int    id;
    public final String name;

    public CurrentPlayerPacket(int playerId, String playerName) {
        this.id   = playerId;
        this.name = playerName;
    }
}
