package packets.server.pregame;

import packets.shared.PreGamePacket;

public class PlayerJoinedLobbyPacket implements PreGamePacket{
    private static final long serialVersionUID = 1L;
    public String playerName;

    public PlayerJoinedLobbyPacket (String playerName){
        this.playerName = playerName;
    }
}
