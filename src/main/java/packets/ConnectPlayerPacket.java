package zoff_im_zoo.src.main.java.packets;

import java.io.Serializable;

public class ConnectPlayerPacket implements Serializable
{
    private static final long UID = 0L;

    public int    id;
    public String name;
}
