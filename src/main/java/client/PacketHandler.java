package client;

import client.controller.GameListener;
import client.gui.screens.GameTableScreen;
import client.gui.screens.LoginScreen;
import packets.client.connection.DisconnectPlayerPacket;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConnectPlayerPacket;
import packets.server.connection.ConnectionErrorPacket;
import packets.server.ingame.CardPlayedPacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.server.ingame.InitialHandPacket;
import packets.server.ingame.InvalidCardPacket;
import packets.server.ingame.StartedNewStackPacket;
import packets.server.ingame.TrickPacket;
import packets.server.ingame.TurnPassedPacket;
import shared.CardsOnTable;
import shared.Deck;
import javax.swing.*;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConnectionErrorPacket;

public class PacketHandler
{
    public Gametable gametable;
    public JFrame loginFrame;

    private LoginScreen login;
    private GameTableScreen gameTable;

    public void setLoginScreen(LoginScreen login){
        this.login = login;
    }

    public void setGameTableScreen(GameTableScreen gameTable){
        this.gameTable = gameTable;
    }

    public void receivePacket(Object packet)
    {
        if(packet instanceof ConnectPlayerPacket conn)
        {
            System.out.println("A new player has joined your lobby:");
            System.out.println("\t" + conn.name + " with id: " + conn.id + " is now connected.");
        }
        else if(packet instanceof ConfirmConnectionPacket confirm)
        {
            gameTable.setPlayer(confirm.name);
            System.out.println("connected successfully");

            if (gametable != null) {
                gametable.setPlayer(confirm.id);
                gametable.setVisible(true);
                if (loginFrame != null) {
                    loginFrame.dispose();
                }
            }
        }
        else if(packet instanceof DisconnectPlayerPacket disc)
        {
            // TODO: (@Fede) handle player disconnect in lobby
        }
        else if(packet instanceof ConnectionErrorPacket err){
            System.out.println(err.error);
        }
        else if(packet instanceof InitialHandPacket initialHandPacket){
            gameTable.initCards(initialHandPacket.cards);
        }
        else if(packet instanceof CurrentPlayerPacket current){
            System.out.println("It's now " + current.name + "'s turn.");
            gameTable.setActivePlayer(current.name);
        }
        else if(packet instanceof InvalidCardPacket){
            gameTable.printInvalidMove();
            gameTable.setIsActive(true);
        }
        else if(packet instanceof CardPlayedPacket playPacket) {
            CardsOnTable cardsOnTable = new CardsOnTable();
            cardsOnTable.set(
                    playPacket.cardId,
                    playPacket.numCards,
                    playPacket.numChameleons,
                    playPacket.numMosquitos);
            gameTable.cardWasPlayed(cardsOnTable);
        }
        else if(packet instanceof TurnPassedPacket) {
            gameTable.turnWasPassed();
        }
        else if(packet instanceof TrickPacket trickPacket){
            // TODO
        }
        else if(packet instanceof StartedNewStackPacket){
            System.out.println("Started new stack");
            gameTable.removePlayedCards();
        }
        else if(packet instanceof String msg)
        {
            System.out.println("received: " + msg);
        }
        else
        {
            System.out.println("[ClientPacketHandler] Unknown packet type: " + packet.getClass());
        }
    }
}
