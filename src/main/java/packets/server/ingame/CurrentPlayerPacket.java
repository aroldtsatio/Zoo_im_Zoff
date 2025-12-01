package packets.server.ingame;

import packets.shared.InGamePacket;

public class CurrentPlayerPacket implements InGamePacket {
    private static final long serialVersionUID = 2L;
    public final String name;

    public CurrentPlayerPacket(String playerName) {
        this.name = playerName;
    }
}
