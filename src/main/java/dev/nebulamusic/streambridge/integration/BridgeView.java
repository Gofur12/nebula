package dev.nebulamusicmusic.streambridge.integration;

/** What the Stream Bridge screen needs to know about a connector. */
public interface BridgeView {
   BridgeStatus status();

   String statusMessage();

   boolean isRunning();
}
