package packets;

import java.io.Serializable;

public class StartGamePacket implements Serializable{
    private static final long serialVersionUID = 1L;
    private int playersCount;

    public StartGamePacket(int playersCount){
        this.playersCount = playersCount;
    }

    public int getPlayersCount(){
        return playersCount;
    }
}
