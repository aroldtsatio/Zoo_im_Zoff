package shared;

import java.io.Serializable;

public class LobbyData implements Serializable{

    public String lobbyName;
    public int playerCount;
    public int size;
    public String adminName;

    public LobbyData(String lobbyName, int playerCount, int size, String adminName) {
        this.lobbyName = lobbyName;
        this.playerCount = playerCount;
        this.size = size;
        this.adminName = adminName;
    }
}
