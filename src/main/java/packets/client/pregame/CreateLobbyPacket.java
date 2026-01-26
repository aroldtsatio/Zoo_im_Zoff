package packets.client.pregame;

import packets.shared.PreGamePacket;

public class CreateLobbyPacket implements PreGamePacket{
    private static final long serialVersionUID = 1L;
    public String lobbyName;
    public int lobbySize;

    public CreateLobbyPacket(String lobbyName, int lobbySize) {
        this.lobbyName = lobbyName;
        this.lobbySize = lobbySize;
    }
}
