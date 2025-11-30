package packets.client.pregame;

import packets.shared.PreGamePacket;

public class StartGamePacket implements PreGamePacket{
    private static final long serialVersionUID = 1L;
    public final int playersCount;

    public StartGamePacket(int playersCount){
        this.playersCount = playersCount;
    }
}
