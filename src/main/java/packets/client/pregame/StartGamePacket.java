package packets.client.pregame;

import java.io.Serializable;

public class StartGamePacket implements Serializable{
    private static final long serialVersionUID = 1L;
    public final int playersCount;

    public StartGamePacket(int playersCount){
        this.playersCount = playersCount;
    }
}
