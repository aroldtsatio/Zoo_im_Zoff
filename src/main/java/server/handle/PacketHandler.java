package server.handle;

import packets.Packet;
import packets.connection.ConnectionErrorPacket;

public class PacketHandler {

    public void receivePacket(Packet packet)
    {
        if (packet instanceof ConnectionErrorPacket)
        {

        }
//        else if ()
//        {
//
//        }
    }
}
