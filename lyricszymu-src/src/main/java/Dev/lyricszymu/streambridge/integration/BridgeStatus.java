package Dev.lyricszymu.streambridge.integration;

public enum BridgeStatus {
   DISCONNECTED("Disconnected"),
   CONNECTING("Connecting..."),
   CONNECTED("Connected"),
   RECONNECTING("Reconnecting..."),
   ERROR("Error");

   public final String label;

   private BridgeStatus(String nullxx) {
      this.label = nullxx;
   }
}
