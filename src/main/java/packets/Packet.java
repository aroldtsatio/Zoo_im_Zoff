package packets;

import java.io.Serializable;

public interface Packet extends Serializable {
    default String getType(){
        return this.getClass().getSimpleName();
    }
}
