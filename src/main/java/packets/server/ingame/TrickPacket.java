package packets.server.ingame;

import packets.shared.InGamePacket;

public class TrickPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;

    private int points;
    public int getPoints() { return points; }

    public TrickPacket(int points) {
        this.points = points;
    }

}
