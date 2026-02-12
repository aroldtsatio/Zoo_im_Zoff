package packets.server.ingame;


import packets.shared.InGamePacket;

//! Für Meldung von z.B. ob Tausch funktioniert hat. @Arold fragen, ob wirklich benötigt mit seiner Client / UI implementierung
//abfangen bei Handler einfach und dann z.B. Meldung?
public class GameMessagePacket implements InGamePacket {
   private static final long serialVersionUID = 1L;

   public final String message;
   public final boolean isError;

   public GameMessagePacket(String message, boolean isError) {
       this.message = message;
       this.isError = isError;
   }
}
