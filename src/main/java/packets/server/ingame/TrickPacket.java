package packets.server.ingame;

import java.util.HashMap;
import java.util.Map;

import packets.shared.InGamePacket;

public class TrickPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;

    public final String winnerName;
    public final Map<String, Integer> scores;

    public TrickPacket(String winnerName, Map<String, Integer> scores) {
        this.winnerName = winnerName;
        this.scores = scores == null ? new HashMap<>() : new HashMap<>(scores);
    }
}
