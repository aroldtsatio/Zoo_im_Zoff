package packets.server.pregame;

import packets.shared.PreGamePacket;

public class PlayersInLobbyPacket implements PreGamePacket {
    private static final long serialVersionUID = 1L;
    
    public String[] playerNames;

    public PlayersInLobbyPacket(String[] playerNames) {
        this.playerNames = playerNames;
    }
}
