package packets.server.pregame;
import packets.shared.PreGamePacket;
import shared.LobbyData;

public class ActiveLobbiesPacket implements PreGamePacket{
    private static final long serialVersionUID = 1L;
    public LobbyData[] lobbies;

    public ActiveLobbiesPacket (LobbyData[] lobbies){
        this.lobbies = lobbies;
    }
}

