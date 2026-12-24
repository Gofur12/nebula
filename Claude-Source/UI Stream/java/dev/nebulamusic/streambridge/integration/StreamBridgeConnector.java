package dev.nebulamusicmusic.streambridge.integration;

import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;

public interface StreamBridgeConnector {
   StreamPlatform platform();

   void start();

   void stop();

   boolean isRunning();

   BridgeStatus status();

   String statusMessage();
}
