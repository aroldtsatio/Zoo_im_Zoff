package packets.server.pregame;

import packets.shared.PreGamePacket;

public class PlayerLeftLobbyPacket implements PreGamePacket{
    private static final long serialVersionUID = 1L;
    public String playerName;

    public PlayerLeftLobbyPacket (String playerName){
        this.playerName = playerName;
    }
}
