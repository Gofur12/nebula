package Dev.lyricszymu.streambridge.integration;

import Dev.lyricszymu.streambridge.pipeline.StreamPlatform;

public interface StreamBridgeConnector {
   StreamPlatform platform();

   void start();

   void stop();

   boolean isRunning();

   BridgeStatus status();

   String statusMessage();
}
