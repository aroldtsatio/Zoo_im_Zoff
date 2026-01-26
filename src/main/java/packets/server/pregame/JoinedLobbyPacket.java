
package packets.server.pregame;
import packets.shared.PreGamePacket;

public class JoinedLobbyPacket implements PreGamePacket{
    private static final long serialVersionUID = 1L;
    public String lobbyName;

    public JoinedLobbyPacket (String lobbyName){
        this.lobbyName = lobbyName;
    }
}
