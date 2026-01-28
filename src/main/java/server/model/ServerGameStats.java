package server.model;

import java.util.HashMap;
import java.util.Map;

public class ServerGameStats {
    private int points = 0;

    private Map<String, Integer> playerPoints = new HashMap<>();
    private final java.util.Set<Integer> finishedPlayers = new java.util.HashSet<>();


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
        return new HashMap<>(playerPoints);
    }


}
