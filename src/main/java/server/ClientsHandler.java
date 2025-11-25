package server;

import assets.Card;
import assets.Deck;
import packets.CurrentPlayerPacket;
import packets.PlayCardPacket;
import packets.RemovePlayedCards;
import packets.TrickPacket;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientsHandler {
    private int id = 0;
    // Concurrent is for managing concurrent modification.
    private final Map<Integer, ClientHandler> clients = new ConcurrentHashMap<>();
    private Card currentCenterCard = null;
    private int currentPlayerId;
    private int lastPlayedPlayer;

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
        currentPlayerId = 0;
    }

    public boolean canPlayCard(int playerId, int cardId) {
        ClientHandler client = clients.get(playerId);

        boolean hasCard = client.getHand().containsCard(cardId);
        System.out.println("Client " + client.getName() + " has card " + hasCard);
        if (!hasCard)
            return false;

        if (currentCenterCard == null || currentCenterCard.getEnemies().contains(cardId)){
            return true;
        }

        return false;
    }

    private boolean canPlayAnyCard(int playerId){
        ClientHandler client = clients.get(playerId);
        for (Card card : client.getHand().getCards()){
            if (canPlayCard(playerId, card.getId())){
                System.out.println("Client " + client.getName() + " can play card: " + card.getName());
                return true;
            }
        }
        return false;
    }

    public void setCurrentPlayerId(int id){
        currentPlayerId = id;
    }

    public int getCurrentPlayerId(){
        return currentPlayerId;
    }

    public void nextPlayer(){
        currentPlayerId = (currentPlayerId + 1) % getClientCount();
        ClientHandler client = clients.get(currentPlayerId);
        if (currentPlayerId == lastPlayedPlayer){
            client.send(new TrickPacket());
            broadcast(new RemovePlayedCards());
            currentCenterCard = null;
        }
        if (canPlayAnyCard(currentPlayerId)){
            System.out.println("Player " + currentPlayerId + " is playing");
            client.send(new CurrentPlayerPacket(currentPlayerId));
        }else{
            nextPlayer();
        }
    }

    public void setLastPlayedPlayer(int id){
        lastPlayedPlayer = id;
    }

    public void setCurrentCenterCard(int cardId){
        currentCenterCard = Deck.getCard(cardId);
    }
}

