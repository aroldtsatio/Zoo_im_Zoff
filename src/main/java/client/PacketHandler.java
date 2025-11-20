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
            //TODO: handle player connection via PlayerHandler
        }
        else if(packet instanceof DisconnectPlayerPacket)
        {
            DisconnectPlayerPacket removePack = (DisconnectPlayerPacket)packet;
            //TODO: handle player disconnect via PlayerHandler
        }
        else if(packet instanceof InitialHandPacket initialHandPacket){
            //PlayerHand var = new PlayerHand(initialHandPacket.getCards());
            //gametable.updateCards(var.getCards());
            gametable.updateCards(initialHandPacket.getCards());
        }
        else if(packet instanceof PlayCardPacket playPacket) {
            gametable.cardWasPlayed(playPacket.getCardName());
        }


    }

    public void setGametable(Gametable gametable){
        this.gametable = gametable;
    }
}
