package packets.client.pregame;

import packets.shared.PreGamePacket;

public class JoinLobbyPacket implements PreGamePacket{
    private static final long serialVersionUID = 1L;
    public int lobbyId;
    
    public JoinLobbyPacket(int lobbyId) {
        this.lobbyId = lobbyId;
    }
}
