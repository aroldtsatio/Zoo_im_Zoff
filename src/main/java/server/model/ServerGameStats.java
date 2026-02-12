package server.model;

import shared.Deck;

import java.sql.Array;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class ServerGameStats {

    private final Map<String, List<Integer>> wonCards = new HashMap<>(); //für Löwe/Igel Auswertung bei Teamregeln
    private final Map<String, Integer> playerPoints = new HashMap<>();
    private List<Integer> pointStack = new ArrayList<>();
    private final java.util.Set<Integer> finishedPlayers = new java.util.HashSet<>();


    public void addPlayer(String playerName) {
        wonCards.putIfAbsent(playerName, new ArrayList<>()); //putIfAbsent als fix?, bei put Fehler
        playerPoints.putIfAbsent(playerName, 0);
    }

    public void addWonCards(String playerName, List<Integer> cardIds) {
        if (!wonCards.containsKey(playerName)) {
            addPlayer(playerName);
        }
        wonCards.get(playerName).addAll(cardIds);
    }

    public void addPoints(String playerName, int points) {
        playerPoints.put(
                playerName,
                playerPoints.getOrDefault(playerName, 0) + points
        );
    }

    public int calculateFinalRoundScore(String playerName, List<Integer> handCards) {
        List<Integer> stack = wonCards.getOrDefault(playerName, new ArrayList<>());

        int calculatedPoints = playerPoints.getOrDefault(playerName, 0);
        int lionCount = 0;
        boolean hasHedgehog = false;

        for (int cardId : stack) {
            if (cardId == Deck.LOEWE) lionCount ++;
            if (cardId == Deck.IGEL) hasHedgehog = true;
        }

        // >= 2 Löwen im Tierstapel TeamRegel
        if (lionCount >= 2) {
            calculatedPoints += lionCount;
        }

        // kein Igel im Tierstapel Teamregel
        if (!hasHedgehog) {
            calculatedPoints -= 1;
        }

        // Löwen auf Hand Teamregel
        if (handCards != null && !handCards.isEmpty()) {
            for (int cardId : handCards) {
                if (cardId == Deck.LOEWE) {
                    calculatedPoints -= 1;
                }
            }
        }

        playerPoints.put(playerName, calculatedPoints);

        return calculatedPoints;
    }

    public int getPoints(String playerName) {
        return playerPoints.getOrDefault(playerName, 0);
    }

    public Map<String, Integer> getAllPoints() {
        return Collections.unmodifiableMap(playerPoints);
    }

    public void prepareNextRound() {
        for (List<Integer> stack: wonCards.values()) {
            stack.clear();
        }

        playerPoints.replaceAll((n, v) -> 0);
    }
    public void setupPointStack() {
        pointStack.clear();
        pointStack.addAll(List.of(5, 5, 4, 4, 3, 3, 2, 2));
    }

    public void distributePointCards(String playerName, String partnerName, boolean isSolo) {
        if (pointStack.size() < 2) return;

        //Nimm die zwei höchsten Karten
        int starCard = pointStack.remove(0);
        int noStarCard = pointStack.remove(0);

        //Spieler bekommt immer die Sternchen-Karte
        addPoints(playerName, starCard);

        if (isSolo) {
            //Einzelmücke: Zweite Karte zählt immer 4
            addPoints(playerName, 4);
        } else if (partnerName != null) {
            //Partner bekommt die Karte ohne Sternchen
            addPoints(partnerName, noStarCard);
        }
    }
}
