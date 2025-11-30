package server;

import assets.Deck;
import assets.Hand;
import packets.*;
import packets.client.connection.RequestConnectionPacket;
import packets.client.ingame.PlayCardPacket;
import packets.client.pregame.StartGamePacket;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConnectPlayerPacket;
import packets.server.connection.ConnectionErrorPacket;
import packets.server.connection.DisconnectPlayerPacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.server.ingame.InitialHandPacket;
import packets.server.ingame.InvalidCardPacket;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

public class PacketInterpreter implements Runnable{
    private final ClientsHandler clientsHandler;
    private Socket clientSocket;
    private ObjectInputStream  inStream;
    private ObjectOutputStream outStream;
    private int     playerId;
    private String  playerName;
    private Boolean inGame = false;
    private Hand    hand;

    public PacketInterpreter(Socket socket, ClientsHandler clientsHandler){
        this.clientSocket   = socket;
        this.clientsHandler = clientsHandler;
    }

    @Override
    public void run(){
        try {
            outStream = new ObjectOutputStream(clientSocket.getOutputStream());
            inStream  = new ObjectInputStream(clientSocket.getInputStream());

            Object objReceived;
            while((objReceived = inStream.readObject()) != null){
                if(objReceived instanceof String textReceived){
                    System.out.println("Received text: " + textReceived);
                    send(objReceived);
                }
                else if(objReceived instanceof RequestConnectionPacket request){

                    // FIXME: (@Fede): duplicate names
                    if(clientsHandler.getClientNames().contains(request.name)){
                        send(new ConnectionErrorPacket("Name '"  + request.name + "' is already in use. Please choose a different name." ));
                        continue;
                    }

                    this.playerId   = clientsHandler.addClient(this);
                    this.playerName = request.name;

                    send(new ConfirmConnectionPacket(playerId, playerName));
                    clientsHandler.broadcast(new ConnectPlayerPacket(playerId, playerName));
                }
                else if(objReceived instanceof StartGamePacket startGamePacket){
                    System.out.println("Game has started.");
                    inGame = true;
                    clientsHandler.startGame(startGamePacket.playersCount);
                    clientsHandler.setCurrentPlayerId(playerId);
                    clientsHandler.broadcast(new CurrentPlayerPacket(playerId, playerName));
                }
                else if(objReceived instanceof CurrentPlayerPacket current){
                    System.out.println("It's now " + current.name + "'s turn...");
                    clientsHandler.setCurrentPlayerId(playerId);
                }
                else if(objReceived instanceof PlayCardPacket playPacket) {
                    int cardId = playPacket.cardId;
                    String cardName = Deck.getCard(cardId).getName();
                    System.out.println("Player " + playerId + " played: " + cardName);

                    if(clientsHandler.getCurrentPlayerId() != playerId){
                        System.out.println("Player " + playerId + " tried to play not on his turn");
                    }
                    else if(!clientsHandler.canPlayCard(playerId, cardId)){
                        System.out.println("Invalid move from player " + playerId);
                        send(new InvalidCardPacket());
                    }
                    else{
                        clientsHandler.setCurrentCenterCard(cardId);
                        System.out.println("Card accepted: " + cardName);
                        hand.removeCard(cardId);
                        clientsHandler.broadcast(playPacket);
                        clientsHandler.setLastPlayedPlayer(playerId);
                        clientsHandler.nextPlayer();
                    }
                }
                else if(objReceived instanceof DisconnectPlayerPacket){
                    clientsHandler.removeClient(this.playerId);
                }
            }
        } catch (EOFException e) {
            clientsHandler.removeClient(this.playerId);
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
            System.out.println("could not send message to Client " + playerId);
            e.printStackTrace();
        }
    }

    public String getIP(){
        return clientSocket.getInetAddress().getHostAddress();
    }

    public String getName(){
        return playerName;
    }

    public void setCardsInHand(ArrayList<Integer> cardsInHand){
        hand = new Hand(cardsInHand);
        send(new InitialHandPacket(cardsInHand));
        System.out.println("Sent to Player " + playerName + ": " + hand.getCardsName());
    }

    public Hand getHand(){
        return hand;
    }
}
