package packets.client.pregame;

import packets.shared.PreGamePacket;

public class JoinLobbyPacket implements PreGamePacket{
    private static final long serialVersionUID = 1L;
    public String lobbyName;
    
    public JoinLobbyPacket(String lobbyName) {
        this.lobbyName = lobbyName;
    }
}
