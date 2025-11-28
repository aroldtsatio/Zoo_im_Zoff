package client;

import assets.Deck;
import packets.*;

public class PacketHandler
{
    private Gametable gametable;

    public void receivePacket(Object packet)
    {
        if(packet instanceof ConnectPlayerPacket connPack)
        {
            gametable.setPlayerId(connPack.id);
            // TODO: (@Fede) handle connection of other players to lobby
        }
        else if(packet instanceof DisconnectPlayerPacket)
        {
            DisconnectPlayerPacket removePack = (DisconnectPlayerPacket)packet;
            // TODO: (@Fede) handle player disconnect in lobby
        }
        else if(packet instanceof ConnectionErrorPacket errorPacket){
            // TODO
        }
        else if(packet instanceof InitialHandPacket initialHandPacket){
            gametable.initCards(initialHandPacket.getCardsId());
        }
        else if(packet instanceof CurrentPlayerPacket currentPlayerPacket){
            System.out.println(currentPlayerPacket.getPlayerId() + "'s turn");
            gametable.setActivePlayer(currentPlayerPacket.getPlayerId());
        }
        else if(packet instanceof InvalidCardPacket){
            gametable.printInvalidMove();
            gametable.setIsActive(true);
        }
        else if(packet instanceof PlayCardPacket playPacket) {
            gametable.cardWasPlayed(Deck.getCard(playPacket.getCardId()));
        }
        else if(packet instanceof TrickPacket trickPacket){
            // TODO
        }
        else if(packet instanceof RemovePlayedCards){
            gametable.removePlayedCards();
        }
        else
        {
            System.out.println("[PacketHandler] Unknown packet type: " + packet.getClass());
        }
    }

    public void setGametable(Gametable gametable){
        this.gametable = gametable;
    }
}
