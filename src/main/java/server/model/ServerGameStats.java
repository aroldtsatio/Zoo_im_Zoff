package server.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class ServerGameStats {

    private final Map<String, Integer> playerPoints = new HashMap<>();

    public void addPlayer(String playerName) {
        playerPoints.put(playerName, 0);
    }

    public void addPoints(String playerName, int points) {
        playerPoints.put(
                playerName,
                playerPoints.getOrDefault(playerName, 0) + points
        );
    }

    public int getPoints(String playerName) {
        return playerPoints.getOrDefault(playerName, 0);
    }

    public Map<String, Integer> getAllPoints() {
        return Collections.unmodifiableMap(playerPoints);
    }
}
