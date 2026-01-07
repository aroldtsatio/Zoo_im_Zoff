package packets.server.pregame;

import packets.shared.PreGamePacket;

public class LobbyCreatedPacket implements PreGamePacket {
    private static final long serialVersionUID = 1L;
    public int lobbyId;

    public LobbyCreatedPacket (int id){
        this.lobbyId = id;
    }
}
