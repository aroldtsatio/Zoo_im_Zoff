package client;

import packets.*;

public class PacketHandler
{
    private Gametable gametable;

    public void receivePacket(Object packet)
    {
        if(packet instanceof ConnectPlayerPacket)
        {
            ConnectPlayerPacket connPack = (ConnectPlayerPacket)packet;
            //TODO: (@Fede) handle connection of other players to lobby
        }
        else if(packet instanceof DisconnectPlayerPacket)
        {
            DisconnectPlayerPacket removePack = (DisconnectPlayerPacket)packet;
            //TODO: (@Fede) handle player disconnect in lobby
        }
        else if(packet instanceof InitialHandPacket initialHandPacket){
            //PlayerHand var = new PlayerHand(initialHandPacket.getCards());
            //gametable.updateCards(var.getCards());
            gametable.updateCards(initialHandPacket.getCards());
        }
        else if(packet instanceof InvalidCardPacket){
            // TODO
        }
        else if(packet instanceof PlayCardPacket playPacket) {
            gametable.cardWasPlayed(playPacket.getCardName());
        }


    }

    public void setGametable(Gametable gametable){
        this.gametable = gametable;
    }
}
