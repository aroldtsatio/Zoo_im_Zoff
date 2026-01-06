package client.controller;

public interface GameListener {
    void onHandReceived(List<Card> cards);
    void onTurnStarted(String playerName);
}