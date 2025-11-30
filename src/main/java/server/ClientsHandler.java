package server;

import assets.Card;
import assets.Deck;
import packets.client.ingame.PlayCardPacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.server.ingame.RemovePlayedCards;
import packets.server.ingame.TrickPacket;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientsHandler {
    private int id = 0;

    private Card currentCenterCard = null;
    private int  currentPlayerId;
    private int  lastPlayedPlayer;

    public int addClient(PacketInterpreter clientHandler){
        System.out.println("Client " + clientHandler.getIP() + " with id: " + id + " joined the game.");
        clients.put(id, clientHandler);
        return id++;
    }

    public ArrayList<String> getClientNames(){
        ArrayList<String> names = new ArrayList<>();
        for(PacketInterpreter client : clients.values()){
            names.add(client.getName());
        }
        return names;
    }
    public PacketInterpreter getLastClientHandler(){
        return clients.get(id-1);
    }

    public void sendMessage(Object message, int id){
        clients.get(id).send(message);
    }

    public void broadcast(Object message) {
        for(PacketInterpreter client : clients.values()){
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
        for(PacketInterpreter client : clients.values()){
            client.setCardsInHand(cardsInHands.get(i));
            i++;
        }
        currentPlayerId = 0;
    }

    public boolean canPlayCard(int playerId, int cardId) {
        PacketInterpreter client = clients.get(playerId);

        return (client.getHand().containsCard(cardId) &&
                    (currentCenterCard == null || currentCenterCard.getEnemies().contains(cardId)));
    }

    private boolean canPlayAnyCard(int playerId){
        PacketInterpreter client = clients.get(playerId);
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

    // TODO: (@Daniel || @Kumai): overhaul this logic to allow using the "pass" button.
    // no need to check for being able to play cards, you *have* to use the pass button.
    // if you can't play and it's magically somebody else's turn, the enemy has info about your hand... no good :P

    public void nextPlayer(){
        currentPlayerId = (currentPlayerId + 1) % getClientCount();
        PacketInterpreter client = clients.get(currentPlayerId);
        if(currentPlayerId == lastPlayedPlayer){
            client.send(new TrickPacket());
            broadcast(new RemovePlayedCards());
            currentCenterCard = null;
        }
        if(canPlayAnyCard(currentPlayerId)){
            broadcast(new CurrentPlayerPacket(currentPlayerId, client.getName()));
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
