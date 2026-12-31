package dev.nebulamusicmusic.streambridge.integration;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.pipeline.ChatMessagePipeline;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;
import dev.nebulamusicmusic.streambridge.pipeline.StreamAlertEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamLiveMetrics;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SaweriaBridge implements StreamBridgeConnector, dev.nebulamusicmusic.streambridge.integration.BridgeView {
   public static final int DEFAULT_PORT = 21214;
   private static final String WS_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
   private static final int MAX_BODY_BYTES = 131072;
   private final ChatMessagePipeline pipeline;
   private volatile int port = 21214;
   private volatile String streamKey = "";
   private volatile boolean running;
   private volatile BridgeStatus status = BridgeStatus.DISCONNECTED;
   private volatile String statusMessage = "Nonaktif";
   private volatile ServerSocket serverSocket;
   private volatile Thread acceptThread;
   private volatile ExecutorService clientPool;
   private final Set<Socket> activeSockets = ConcurrentHashMap.newKeySet();

   public SaweriaBridge(ChatMessagePipeline var1) {
      this.pipeline = var1;
   }

   public void setPort(int var1) {
      if (var1 >= 1024 && var1 <= 65535) {
         this.port = var1;
      }
   }

   public int getPort() {
      return this.port;
   }

   public void setStreamKey(String var1) {
      this.streamKey = var1 == null ? "" : var1.trim();
   }

   public String getStreamKey() {
      return this.streamKey;
   }

   public String getWebhookUrl() {
      return "http://localhost:" + this.port + "/saweria";
   }

   @Override
   public StreamPlatform platform() {
      return StreamPlatform.SAWERIA;
   }

   @Override
   public synchronized void start() {
      if (!this.running) {
         this.running = true;
         this.status = BridgeStatus.CONNECTING;
         this.statusMessage = "Connecting... (membuka port " + this.port + ")";
         Nebula.LOG.info("[Nebula-Bridge] [Saweria] Starting webhook server on 0.0.0.0:{}", this.port);
         this.clientPool = Executors.newCachedThreadPool(var0 -> {
            Thread var1 = new Thread(var0, "Nebula-SaweriaClient");
            var1.setDaemon(true);
            return var1;
         });
         this.acceptThread = new Thread(this::acceptLoop, "Nebula-SaweriaAccept");
         this.acceptThread.setDaemon(true);
         this.acceptThread.start();
      }
   }

   @Override
   public synchronized void stop() {
      this.running = false;
      this.status = BridgeStatus.DISCONNECTED;
      this.statusMessage = "Disconnected";
      ServerSocket var1 = this.serverSocket;
      this.serverSocket = null;
      if (var1 != null) {
         try {
            var1.close();
         } catch (IOException var6) {
         }
      }

      for (Socket var3 : this.activeSockets) {
         try {
            var3.close();
         } catch (IOException var5) {
         }
      }

      this.activeSockets.clear();
      Thread var7 = this.acceptThread;
      this.acceptThread = null;
      if (var7 != null) {
         var7.interrupt();
      }

      ExecutorService var8 = this.clientPool;
      this.clientPool = null;
      if (var8 != null) {
         var8.shutdownNow();
      }
   }

   @Override
   public boolean isRunning() {
      return this.running;
   }

   @Override
   public BridgeStatus status() {
      return this.status;
   }

   @Override
   public String statusMessage() {
      return this.statusMessage;
   }

   private void acceptLoop() {
      try (ServerSocket var1 = new ServerSocket()) {
         var1.setReuseAddress(true);
         var1.bind(new InetSocketAddress(this.port));
         this.serverSocket = var1;
         this.status = BridgeStatus.CONNECTED;
         this.statusMessage = "Connected (http://localhost:" + this.port + "/saweria)";
         Nebula.LOG.info("[Nebula-Bridge] [Saweria] Webhook active at http://127.0.0.1:{}/saweria", this.port);

         while (this.running && !var1.isClosed()) {
            Socket var2 = var1.accept();
            if (!this.running) {
               closeQuiet(var2);
               break;
            }

            this.activeSockets.add(var2);
            ExecutorService var3 = this.clientPool;
            if (var3 != null && !var3.isShutdown()) {
               var3.execute(() -> this.handleConnection(var2));
            } else {
               closeQuiet(var2);
            }
         }
      } catch (SocketException var12) {
         if (this.running) {
            this.status = BridgeStatus.ERROR;
            this.statusMessage = "Port " + this.port + " gagal dibuka: " + var12.getMessage();
            Nebula.LOG.warn("[Nebula-Bridge] [Saweria] Socket error on port {}", new Object[]{this.port, var12});
         }
      } catch (Throwable var13) {
         if (this.running) {
            this.status = BridgeStatus.ERROR;
            this.statusMessage = "Error listener: " + var13.getMessage();
            Nebula.LOG.warn("[Nebula-Bridge] [Saweria] Accept loop failure", var13);
         }
      } finally {
         this.running = false;
         this.serverSocket = null;
         if (this.status != BridgeStatus.ERROR) {
            this.status = BridgeStatus.DISCONNECTED;
         }
      }
   }

   private void handleConnection(Socket var1) {
      try {
         var1.setSoTimeout(15000);
         InputStream var2 = var1.getInputStream();
         OutputStream var3 = var1.getOutputStream();
         String var4 = readAsciiLine(var2);
         if (var4 == null || var4.isEmpty()) {
            return;
         }

         String[] var5 = var4.split("\\s+");
         String var6 = var5.length > 0 ? var5[0].toUpperCase(Locale.ROOT) : "GET";
         String var7 = var5.length > 1 ? var5[1] : "/";
         int var8 = var7.indexOf(63);
         String var9 = var8 >= 0 ? var7.substring(0, var8) : var7;
         HashMap var10 = new HashMap();

         String var11;
         while ((var11 = readAsciiLine(var2)) != null && !var11.isEmpty()) {
            int var12 = var11.indexOf(58);
            if (var12 > 0) {
               var10.put(var11.substring(0, var12).trim().toLowerCase(Locale.ROOT), var11.substring(var12 + 1).trim());
            }
         }

         if ("websocket".equalsIgnoreCase((String)var10.get("upgrade"))) {
            this.handleWebSocketSession(var1, var2, var3, var10);
            return;
         }

         if ("OPTIONS".equals(var6)) {
            writeHttpResponse(var3, 204, "No Content", "application/json", "");
            return;
         }

         if ("GET".equals(var6) && ("/health".equals(var9) || "/saweria".equals(var9) || "/".equals(var9))) {
            String var25 = "{\"ok\":true,\"service\":\"Nebula-SaweriaBridge\",\"port\":" + this.port + "}";
            writeHttpResponse(var3, 200, "OK", "application/json", var25);
            return;
         }

         if (!"POST".equals(var6) || !"/saweria".equals(var9) && !"/".equals(var9) && !"/webhook".equals(var9)) {
            writeHttpResponse(var3, 404, "Not Found", "application/json", "{\"error\":\"not_found\"}");
            return;
         }

         int var24 = 0;
         String var13 = (String)var10.get("content-length");
         if (var13 != null) {
            try {
               var24 = Math.max(0, Math.min(131072, Integer.parseInt(var13.trim())));
            } catch (NumberFormatException var21) {
            }
         }

         byte[] var14 = readExactBytes(var2, var24);
         String var15 = new String(var14, StandardCharsets.UTF_8);
         boolean var16 = this.processDonationPayload(var15);
         Nebula.LOG.info("[Nebula-Bridge] [Saweria] POST {} bytes={} parsed={}", new Object[]{var9, var14.length, var16});
         if (var16) {
            writeHttpResponse(var3, 200, "OK", "application/json", "{\"status\":\"received\"}");
         } else {
            writeHttpResponse(var3, 400, "Bad Request", "application/json", "{\"status\":\"invalid_payload\"}");
         }
      } catch (Throwable var22) {
         return;
      } finally {
         this.activeSockets.remove(var1);
         closeQuiet(var1);
      }
   }

   private void handleWebSocketSession(Socket var1, InputStream var2, OutputStream var3, Map<String, String> var4) throws Exception {
      String var5 = (String)var4.get("sec-websocket-key");
      if (var5 != null && !var5.isEmpty()) {
         MessageDigest var6 = MessageDigest.getInstance("SHA-1");
         byte[] var7 = var6.digest((var5.trim() + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.US_ASCII));
         String var8 = Base64.getEncoder().encodeToString(var7);
         String var9 = "HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: " + var8 + "\r\n\r\n";
         var3.write(var9.getBytes(StandardCharsets.US_ASCII));
         var3.flush();
         var1.setSoTimeout(0);

         while (this.running && !var1.isClosed()) {
            int var10 = var2.read();
            if (var10 < 0) {
               break;
            }

            int var11 = var2.read();
            if (var11 < 0) {
               break;
            }

            int var12 = var10 & 15;
            boolean var13 = (var11 & 128) != 0;
            long var14 = var11 & 127;
            if (var14 == 126L) {
               int var16 = var2.read();
               int var17 = var2.read();
               if (var16 < 0 || var17 < 0) {
                  break;
               }

               var14 = (var16 & 0xFF) << 8 | var17 & 0xFF;
            } else if (var14 == 127L) {
               byte[] var19 = readExactBytes(var2, 8);
               var14 = 0L;

               for (int var21 = 0; var21 < 8; var21++) {
                  var14 = var14 << 8 | var19[var21] & 255L;
               }
            }

            if (var14 < 0L || var14 > 131072L) {
               break;
            }

            byte[] var20 = var13 ? readExactBytes(var2, 4) : null;
            byte[] var22 = readExactBytes(var2, (int)var14);
            if (var13 && var20 != null) {
               for (int var18 = 0; var18 < var22.length; var18++) {
                  var22[var18] ^= var20[var18 % 4];
               }
            }

            if (var12 == 8) {
               break;
            }

            if (var12 == 9) {
               var3.write(138);
               var3.write(0);
               var3.flush();
            } else if (var12 == 1 || var12 == 0) {
               this.processDonationPayload(new String(var22, StandardCharsets.UTF_8));
            }
         }
      } else {
         writeHttpResponse(var3, 400, "Bad Request", "text/plain", "Missing Sec-WebSocket-Key");
      }
   }

   public boolean processDonationPayload(String var1) {
      if (var1 != null && !var1.trim().isEmpty()) {
         try {
            JsonElement var2 = JsonParser.parseString(var1);
            if (!var2.isJsonObject()) {
               return false;
            }

            JsonObject var3 = var2.getAsJsonObject();
            if (var3.has("data") && var3.get("data").isJsonObject()) {
               var3 = var3.getAsJsonObject("data");
            }

            String var4 = firstNonEmpty(var3, "donator_name", "donator", "donor", "sender", "name", "author_name");
            if (var4.isEmpty()) {
               var4 = "Sultan Saweria";
            }

            String var5 = firstNonEmpty(var3, "avatar", "avatar_url", "avatarUrl", "profile_picture", "picture", "donator_avatar");
            long var6 = firstPositiveLong(var3, "amount_raw", "amount", "nominal", "value", "total");
            String var8 = firstNonEmpty(var3, "message", "pesan", "comment", "note", "text");
            String var9 = firstNonEmpty(var3, "id", "donation_id", "transaction_id");
            if (var9.isEmpty()) {
               var9 = "sw-" + UUID.randomUUID();
            }

            String var10 = StreamLiveMetrics.formatRupiah(var6);
            if (var6 > 0L) {
               this.pipeline.metrics().addDonationIdr(var6);
            }

            StreamAlertEvent var11 = new StreamAlertEvent(
               var9, StreamAlertEvent.AlertKind.SAWERIA_DONATION, StreamPlatform.SAWERIA, var4, var10, var6, "IDR", "", 1, var8, System.currentTimeMillis()
            );
            this.pipeline.submitAlert(var11);
            String var12 = var8.isEmpty() ? "Mengirim dukungan " + var10 : "[" + var10 + "] " + var8;
            IncomingChatMessage var13 = new IncomingChatMessage(
               "chat-" + var9,
               StreamPlatform.SAWERIA,
               var4,
               var4,
               var12,
               var12,
               PlatformRoleKind.DONOR,
               "SAWERIA",
               System.currentTimeMillis(),
               var10,
               var6,
               "IDR",
               var5
            );
            this.pipeline.submitChat(var13);
            StreamBridgeManager.get().processChatCommand(var13);
            return true;
         } catch (Throwable var14) {
            Nebula.LOG.warn("[SaweriaBridge] Failed to parse payload", var14);
            return false;
         }
      } else {
         return false;
      }
   }

   private static String firstNonEmpty(JsonObject var0, String... var1) {
      for (String var5 : var1) {
         if (var0.has(var5)) {
            JsonElement var6 = var0.get(var5);
            if (var6 != null && var6.isJsonPrimitive()) {
               String var7 = var6.getAsString();
               if (var7 != null && !var7.trim().isEmpty()) {
                  return var7.trim();
               }
            }
         }
      }

      return "";
   }

   private static long firstPositiveLong(JsonObject var0, String... var1) {
      for (String var5 : var1) {
         if (var0.has(var5)) {
            JsonElement var6 = var0.get(var5);
            if (var6 != null && var6.isJsonPrimitive()) {
               try {
                  if (var6.getAsJsonPrimitive().isNumber()) {
                     long var7 = Math.round(var6.getAsDouble());
                     if (var7 > 0L) {
                        return var7;
                     }
                  } else {
                     String var11 = var6.getAsString().replaceAll("[^0-9]", "");
                     if (!var11.isEmpty()) {
                        long var8 = Long.parseLong(var11);
                        if (var8 > 0L) {
                           return var8;
                        }
                     }
                  }
               } catch (Throwable var10) {
               }
            }
         }
      }

      return 0L;
   }

   private static void writeHttpResponse(OutputStream var0, int var1, String var2, String var3, String var4) throws IOException {
      byte[] var5 = var4 == null ? new byte[0] : var4.getBytes(StandardCharsets.UTF_8);
      String var6 = "HTTP/1.1 "
         + var1
         + " "
         + var2
         + "\r\nContent-Type: "
         + var3
         + "; charset=utf-8\r\nAccess-Control-Allow-Origin: *\r\nAccess-Control-Allow-Methods: GET, POST, OPTIONS\r\nAccess-Control-Allow-Headers: Content-Type\r\nContent-Length: "
         + var5.length
         + "\r\nConnection: close\r\n\r\n";
      var0.write(var6.getBytes(StandardCharsets.US_ASCII));
      if (var5.length > 0) {
         var0.write(var5);
      }

      var0.flush();
   }

   private static String readAsciiLine(InputStream var0) throws IOException {
      ByteArrayOutputStream var1 = new ByteArrayOutputStream(128);

      int var2;
      while ((var2 = var0.read()) != -1 && var2 != 10) {
         if (var2 != 13) {
            var1.write(var2);
            if (var1.size() > 8192) {
               break;
            }
         }
      }

      return var2 == -1 && var1.size() == 0 ? null : var1.toString(StandardCharsets.US_ASCII);
   }

   private static byte[] readExactBytes(InputStream var0, int var1) throws IOException {
      if (var1 <= 0) {
         return new byte[0];
      }

      byte[] var2 = new byte[var1];
      int var3 = 0;

      while (var3 < var1) {
         int var4 = var0.read(var2, var3, var1 - var3);
         if (var4 < 0) {
            throw new EOFException("Unexpected EOF");
         }

         var3 += var4;
      }

      return var2;
   }

   private static void closeQuiet(Socket var0) {
      if (var0 != null) {
         try {
            var0.close();
         } catch (IOException var2) {
         }
      }
   }
}
