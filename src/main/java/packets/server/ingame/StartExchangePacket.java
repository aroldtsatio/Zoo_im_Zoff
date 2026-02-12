package packets.server.ingame;

import packets.shared.InGamePacket;

public class StartExchangePacket implements InGamePacket{
    private static final long serialVersionUID = 1L;

    public final String partnerName;
    public final boolean amISender; //Idee: True = ich muss karte abgeben, false = ich muss warten

    public StartExchangePacket(String partnerName, boolean amISender) {
        this.partnerName = partnerName;
        this.amISender = amISender;
    }
}
