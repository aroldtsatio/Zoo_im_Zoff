package server.model;

public class ServerGameStats {
    private int points = 0;

    public void addPoints(int points) {
        this.points += points;
    }

    public int getPoints() {
        return points;
    }

}
