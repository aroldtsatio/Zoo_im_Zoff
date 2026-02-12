package packets.server.ingame;

import packets.shared.InGamePacket;
import java.util.HashMap;
import java.util.Map;

public class TeamInfoPacket implements InGamePacket {
    private static final long serialVersionUID = 1L;

    public final String myTeam;
    public final String partnerName;
    public final Map<String, String> playerTeams; // playerName -> team

    public TeamInfoPacket(String myTeam, String partnerName, Map<String, String> playerTeams) {
        this.myTeam = myTeam;
        this.partnerName = partnerName;
        this.playerTeams = playerTeams == null ? new HashMap<>() : new HashMap<>(playerTeams);
    }
}
