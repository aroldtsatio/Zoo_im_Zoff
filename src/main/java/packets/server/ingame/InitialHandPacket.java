package packets.server.ingame;

import packets.shared.InGamePacket;

import java.util.ArrayList;

public class InitialHandPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;

    public final ArrayList<Integer> cards;

    public InitialHandPacket(ArrayList<Integer> cards) {
        this.cards = cards;
    }
}
