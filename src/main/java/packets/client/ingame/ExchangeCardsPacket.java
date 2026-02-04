package packets.client.ingame;

import packets.shared.InGamePacket;

import java.util.ArrayList;

public class ExchangeCardsPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;

    public final ArrayList<Integer> cardIds;

    public ExchangeCardsPacket(ArrayList<Integer> cardIds) {
        this.cardIds = cardIds;
    }
}
