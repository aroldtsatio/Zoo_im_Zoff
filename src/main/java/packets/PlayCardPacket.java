package packets;

import java.io.Serializable;

public class PlayCardPacket implements Serializable {
    private static final long serialVersionUID = 1L;
    private String cardName;

    public PlayCardPacket(String cardName) {
        this.cardName = cardName;
    }

    public String getCardName(){
        return cardName;
    }

    @Override
    public String toString() {
        return "PlayCardPacket{ cardName='" + cardName + "'}";
    }

}
