package server;

import assets.Card;
import assets.Deck;
import packets.*;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ClientHandler implements Runnable{
    private final ClientsHandler clientsHandler;
    private Socket clientSocket;
    private ObjectInputStream inStream;
    private ObjectOutputStream outStream;
    private int id;
    private String name;
    private Boolean inGame = false;
    private final ArrayList<Integer> hand = new ArrayList<>();

    public ClientHandler(Socket socket, ClientsHandler clientsHandler){
        this.clientSocket = socket;
        this.clientsHandler = clientsHandler;
        this.id = clientsHandler.addClient(this);
    }

    @Override
    public void run(){
        try {
            outStream = new ObjectOutputStream(clientSocket.getOutputStream());
            inStream = new ObjectInputStream(clientSocket.getInputStream());

            Object objReceived;
            while((objReceived = inStream.readObject()) != null){
                if(objReceived instanceof String textReceived){
                    System.out.println("Received text: " + textReceived);
                    send(objReceived);
                }
                else if(objReceived instanceof ConnectPlayerPacket connectPlayerPacket){
                    name = connectPlayerPacket.name;
                }
                else if(objReceived instanceof StartGamePacket startGamePacket){
                    System.out.println("Game has started");
                    inGame = true;
                    clientsHandler.startGame(startGamePacket.getPlayersCount());
                }
                else if(objReceived instanceof PlayCardPacket playPacket) {
                    int cardId = playPacket.getCardId();
                    String cardName = Deck.getCard(cardId).getName();
                    System.out.println("Player " + id + " played: " + cardName);

                    if(clientsHandler.getCurrentPlayer() != id){
                        System.out.println("Player " + id + " tried to play not on his turn");
                    }else if(!clientsHandler.canPlayCard(id, cardId)){
                        System.out.println("Invalid move from player " + id);
                        send(new InvalidCardPacket());
                    }else{
                        System.out.println("Card accepted: " + cardName);
                        hand.remove(cardId);
                        clientsHandler.nextPlayer();
                        clientsHandler.broadcast(playPacket);
                    }
                }
                else if(objReceived instanceof DisconnectPlayerPacket p){
                    clientsHandler.removeClient(this.id);
                }
            }
        } catch (EOFException e) {
            clientsHandler.removeClient(this.id);
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try { clientSocket.close(); } catch (IOException ignored) {}
        }
    }

    public void send(Object obj){
        try{
            outStream.writeObject(obj);
            outStream.flush();
        }catch(IOException e){
            System.out.println("could not send message to Client " + id);
            e.printStackTrace();
        }
    }

    public String getIP(){
        return clientSocket.getInetAddress().getHostAddress();
    }

    public void setCardsInHand(ArrayList<Integer> cardsInHand){
        hand.clear();
        hand.addAll(cardsInHand);
        send(new InitialHandPacket(hand));
        System.out.println("Sent to Player " + name + ": " + getCardsInHandNames());
    }

    public ArrayList<String> getCardsInHandNames(){
        ArrayList<String> names = new ArrayList<>();
        for(Integer i : hand){
            names.add(Deck.getCard(i).getName());
        }
        return names;
    }

    public ArrayList<Integer> getCardsInHandIds(){
        return hand;
    }
}
