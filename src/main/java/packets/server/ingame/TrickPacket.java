package packets.server.ingame;

import packets.shared.InGamePacket;

import java.util.Map;

public class TrickPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;

    public Map<String, Integer> playerPoints;


    public TrickPacket(Map<String, Integer> playerPoints) {
        this.playerPoints = playerPoints;
    }

}
