package packets.server.pregame;

import packets.shared.PreGamePacket;

public class JoinedLobbyPacket implements PreGamePacket{
    private static final long serialVersionUID = 1L;
    public int lobbyId;

    public JoinedLobbyPacket (int id){
        this.lobbyId = id;
    }
}
