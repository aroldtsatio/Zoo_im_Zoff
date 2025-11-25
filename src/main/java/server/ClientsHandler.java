package server;

import assets.Card;
import assets.GameRules;
import client.PlayerHand;
import packets.InitialHandPacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientsHandler {
    private int id = 1;
    // Concurrent is for managing concurrent modification.
    private final Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();
    private final Map<Integer, Player> players = new HashMap<>();
    private Card currentCenterCard = null;


    public int addClient(ClientHandler clientHandler){
        System.out.println("Client " + clientHandler.getIP() + " with id (" + id + ") joined chat");
        int assignedId = id;
        clients.put(id++, clientHandler);
        return assignedId;

    }

    public void removeClient(int id){
        System.out.println("Client " + clients.get(id).getIP() + " left chat");
        clients.remove(id);
    }

    public ClientHandler getLastClientHandler(){
        return clients.get(id-1);
    }

    public void sendMessage(Object message, int id){
        clients.get(id).send(message);
    }

    public void broadcast(Object message) {
        for(ClientHandler client : clients.values()){
            client.send(message);
        }
    }

    public int getClientCount(){
        return clients.size();
    }

    public void startGame(int playersCount){
        // TODO: Handle playersCount > clients.size()
        Deck deck = new Deck();
        ArrayList<ArrayList<Card>> cardsInHand = deck.dealCards(playersCount);
        System.out.println("Starting game with " + playersCount + " players");
        System.out.println("test:" + clients.size() + " " + playersCount);
        int i = 0;
        for(ClientHandler client : clients.values()){
            client.send(new InitialHandPacket(cardsInHand.get(i)));
            System.out.println("Sent to client " + client.getIP() + ": " + cardsInHand.get(i));
            i++;
        }
    }

    public boolean canPlayCard(int playerId, String cardName) {

        Player player = players.get(playerId);

        boolean hasCard = player.getHand().stream()
                .anyMatch(c -> c.getName().equals(cardName));

        if (!hasCard)
            return false;

        Card current = this.currentCenterCard;

        if (current == null)
            return true;

        return GameRules.canBeat(cardName, current.getName());
    }


}

