package client;

import server.*;

public class PacketHandler
{
    public void receivePacket(Object packet)
    {
        if(packet instanceof ConnectPlayerPacket)
        {
            ConnectPlayerPacket connPack = (ConnectPlayerPacket)packet;
        }
        else if(packet instanceof DisconnectPlayerPacket)
        {
            DisconnectPlayerPacket removePack = (DisconnectPlayerPacket)packet;
        }
    }
}
