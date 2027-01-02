package dev.nebulamusicmusic.streambridge.integration;

public enum BridgeStatus {
   DISCONNECTED("Disconnected"),
   CONNECTING("Connecting..."),
   CONNECTED("Connected"),
   RECONNECTING("Reconnecting..."),
   ERROR("Error");

   public final String label;

   BridgeStatus(String nullxx) {
      this.label = nullxx;
   }
}
