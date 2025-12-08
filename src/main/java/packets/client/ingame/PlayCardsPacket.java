package packets.client.ingame;

import java.util.ArrayList;

import packets.shared.InGamePacket;

public class PlayCardsPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;
    public final ArrayList<Integer> cardIds;

    public PlayCardsPacket(ArrayList<Integer> cardIds) {
        this.cardIds = new ArrayList<>(cardIds);
    }
}
