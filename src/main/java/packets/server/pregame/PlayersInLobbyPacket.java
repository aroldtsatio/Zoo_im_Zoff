package packets.server.pregame;

import packets.shared.PreGamePacket;

public class PlayersInLobbyPacket implements PreGamePacket {
    private static final long serialVersionUID = 1L;
    
    public String[] playerNames;
    public String adminName;

    public PlayersInLobbyPacket(String[] playerNames, String adminName) {
        this.playerNames = playerNames;
        this.adminName = adminName;
    }
}
