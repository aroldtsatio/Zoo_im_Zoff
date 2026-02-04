package packets.server.ingame;

import packets.shared.InGamePacket;

import java.util.ArrayList;

public class UpdateHandPacket implements InGamePacket { //implementiere mit CardId (wie bereits schon in CardPlayedPacket, nicht mit den Card Objekten an sich)
    private static final long serialVersionUID = 1L;

    public final ArrayList<Integer> cards;

    public UpdateHandPacket(ArrayList<Integer> cards) {
        this.cards = cards;
    }
}
