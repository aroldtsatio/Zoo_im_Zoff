package packets;

import java.io.Serializable;

public class CurrentPlayerPacket implements Serializable {
    private static final long serialVersionUID = 1L;
    private int playerId;

    public CurrentPlayerPacket(int playerId) {
        this.playerId = playerId;
    }

    public int getPlayerId() {
        return playerId;
    }
}
