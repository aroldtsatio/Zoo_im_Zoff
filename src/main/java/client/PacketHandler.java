package zoff_im_zoo.src.main.java.client;

import zoff_im_zoo.src.main.java.packets.*;

public class PacketHandler
{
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
    }
}
