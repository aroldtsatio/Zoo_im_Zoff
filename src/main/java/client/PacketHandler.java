package client;

import packets.client.connection.DisconnectPlayerPacket;
import packets.server.connection.ConfirmConnectionPacket;
import packets.server.connection.ConnectPlayerPacket;
import packets.server.connection.ConnectionErrorPacket;
import packets.server.ingame.CardPlayedPacket;
import packets.server.ingame.CurrentPlayerPacket;
import packets.server.ingame.InitialHandPacket;
import packets.server.ingame.InvalidCardPacket;
import packets.server.ingame.RemovePlayedCards;
import packets.server.ingame.TrickPacket;
import packets.server.ingame.TurnSkippedPacket;
import shared.Deck;
public class PacketHandler
{
    public Gametable gametable;

    public void receivePacket(Object packet)
    {
        if(packet instanceof ConnectPlayerPacket conn)
        {
            System.out.println("A new player has joined your lobby:");
            System.out.println("\t" + conn.name + " with id: " + conn.id + " is now connected.");
        }
        else if(packet instanceof ConfirmConnectionPacket confirm)
        {
            System.out.println("connected successfully");
            gametable.setPlayer(confirm.id);
        }
        else if(packet instanceof DisconnectPlayerPacket disc)
        {
            // TODO: (@Fede) handle player disconnect in lobby
        }
        else if(packet instanceof ConnectionErrorPacket err){
            System.out.println(err.error);
        }
        else if(packet instanceof InitialHandPacket initialHandPacket){
            gametable.initCards(initialHandPacket.cards);
        }
        else if(packet instanceof CurrentPlayerPacket current){
            System.out.println("It's now " + current.name + "'s turn.");
            gametable.setActivePlayer(current.name);
        }
        else if(packet instanceof InvalidCardPacket){
            gametable.printInvalidMove();
            gametable.setIsActive(true);
        }
        else if(packet instanceof CardPlayedPacket playPacket) {
            gametable.cardWasPlayed(Deck.getCard(playPacket.cardId));
        }
        else if(packet instanceof TurnSkippedPacket) {
            gametable.turnWasSkipped();
        }
        else if(packet instanceof TrickPacket trickPacket){
            // TODO
        }
        else if(packet instanceof RemovePlayedCards){
            gametable.removePlayedCards();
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
