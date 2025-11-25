package server;

import assets.Card;
import assets.Deck;
import assets.GameRules;
import packets.CurrentPlayerPacket;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientsHandler {
    private int id = 0;
    // Concurrent is for managing concurrent modification.
    private final Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();
    private Card currentCenterCard = null;
    private int currentPlayer;


    public int addClient(ClientHandler clientHandler){
        System.out.println("Client " + clientHandler.getIP() + " with id (" + id + ") joined chat");
        int assignedId = id;
        clients.put(id++, clientHandler);
        return assignedId;

    }

    public ArrayList<String> getClientsName(){
        ArrayList<String> names = new ArrayList<>();
        for(ClientHandler client : clients.values()){
            names.add(client.getName());
        }
        return names;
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
        ArrayList<ArrayList<Integer>> cardsInHands = Deck.dealCards(playersCount);
        System.out.println("Starting game with " + playersCount + " players");
        int i = 0;
        for(ClientHandler client : clients.values()){
            client.setCardsInHand(cardsInHands.get(i));
            i++;
        }
        currentPlayer = 0;
    }

    public boolean canPlayCard(int playerId, int cardId) {
        ClientHandler client = clients.get(playerId);

        boolean hasCard = client.getHand().containsCard(cardId);

        if (!hasCard)
            return false;

        if (currentCenterCard == null || currentCenterCard.getEnemies().contains(cardId)){
            currentCenterCard = Deck.getCard(cardId);
            return true;
        }

        return false;
    }

    public void setCurrentPlayer(int id){
        currentPlayer = id;
    }

    public int getCurrentPlayer(){
        return currentPlayer;
    }

    public void nextPlayer(){
        currentPlayer = (currentPlayer + 1) % getClientCount();
        clients.get(currentPlayer).send(new CurrentPlayerPacket());
    }
}

