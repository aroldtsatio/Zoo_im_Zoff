package packets.client.ingame;

import packets.shared.InGamePacket;

import java.util.ArrayList;
import java.util.List;

public class ExchangeCardsPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;

    public final ArrayList<Integer> cardIds;

    public ExchangeCardsPacket(List<Integer> cardIds) {
        this.cardIds = new ArrayList<>(cardIds);
    }
}
