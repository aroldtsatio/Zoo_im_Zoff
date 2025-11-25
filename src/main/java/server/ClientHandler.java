package server;

import assets.Deck;
import assets.Hand;
import packets.*;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable{
    private final ClientsHandler clientsHandler;
    private Socket clientSocket;
    private ObjectInputStream inStream;
    private ObjectOutputStream outStream;
    private int id;
    private String name;
    private Boolean inGame = false;
    private Hand hand;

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
                    System.out.println("Received ConnectPlayerPacket: " + connectPlayerPacket);
                    name = connectPlayerPacket.name;
                    // TODO fix the following if statement
//                    if(clientsHandler.getClientsName().contains(name)){
//                        send(new ConnectionErrorPacket("Name <"  + name + "> is already in use" ));
//                    }
//                    else{
                        System.out.println("player " + name + " with id " + id + " is connected");
                        send(new ConnectPlayerPacket(id, name));
//                        clientsHandler.broadcast(PlayerConnectedPack);
//                    }
                }
                else if(objReceived instanceof StartGamePacket startGamePacket){
                    System.out.println("Game has started");
                    inGame = true;
                    clientsHandler.startGame(startGamePacket.getPlayersCount());
                    clientsHandler.setCurrentPlayerId(id);
                    clientsHandler.broadcast(new CurrentPlayerPacket(id));
                }
                else if(objReceived instanceof PlayCardPacket playPacket) {
                    int cardId = playPacket.getCardId();
                    String cardName = Deck.getCard(cardId).getName();
                    System.out.println("Player " + id + " played: " + cardName);

                    if(clientsHandler.getCurrentPlayerId() != id){
                        System.out.println("Player " + id + " tried to play not on his turn");
                    }else if(!clientsHandler.canPlayCard(id, cardId)){
                        System.out.println("Invalid move from player " + id);
                        send(new InvalidCardPacket());
                    }else{
                        clientsHandler.setCurrentCenterCard(cardId);
                        System.out.println("Card accepted: " + cardName);
                        hand.removeCard(cardId);
                        clientsHandler.broadcast(playPacket);
                        clientsHandler.setLastPlayedPlayer(id);
                        clientsHandler.nextPlayer();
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

    public String getName(){
        return name;
    }

    public void setCardsInHand(ArrayList<Integer> cardsInHand){
        hand = new Hand(cardsInHand);
        send(new InitialHandPacket(cardsInHand));
        System.out.println("Sent to Player " + name + ": " + hand.getCardsName());
    }

    public Hand getHand(){
        return hand;
    }
}
