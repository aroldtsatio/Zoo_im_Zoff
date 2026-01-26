package packets.server.pregame;

import packets.shared.PreGamePacket;

public class LobbyCreatedPacket implements PreGamePacket {
    private static final long serialVersionUID = 1L;
    public String lobbyName;

    public LobbyCreatedPacket (String lobbyName){
        this.lobbyName =  lobbyName;
    }
}
