package dev.nebula.client.ai;

import com.google.gson.*;
import dev.nebula.client.NebulaClient;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import java.nio.file.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.io.*;
import java.util.concurrent.*;
import javax.sound.sampled.*;

/** Optional desktop microphone bridge. Speech endpoints must be configured explicitly. */
public final class NebulaVoice {
    private static final Gson JSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    private static final ExecutorService AUDIO = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r,"Nebula-Voice"); t.setDaemon(true); return t; });
    private static volatile boolean speaking;
    private static long wakeUntil;
    private static volatile TargetDataLine mic;
    private static volatile boolean initialized;
    private static String base="", key="", stt="", tts="", voice="alloy";
    private static final AudioFormat FORMAT = new AudioFormat(16000,16,1,true,false);
    private NebulaVoice() {}
    public static synchronized void initialize() {
        if (initialized) return;
        initialized=true;
        try {
            Path p=FabricLoader.getInstance().getConfigDir().resolve("nebula-voice.json");
            if (!Files.exists(p)) {
                JsonObject o=new JsonObject();
                o.addProperty("baseUrl",""); o.addProperty("apiKey",""); o.addProperty("transcriptionModel",""); o.addProperty("speechModel",""); o.addProperty("voice","alloy");
                Files.writeString(p, new GsonBuilder().setPrettyPrinting().create().toJson(o));
            }
            JsonObject o=JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            base=get(o,"baseUrl","").replaceAll("/+$",""); key=get(o,"apiKey",""); stt=get(o,"transcriptionModel",""); tts=get(o,"speechModel",""); voice=get(o,"voice","alloy");
            if (ready()) AUDIO.execute(NebulaVoice::listen);
            else NebulaClient.LOGGER.warn("Nebula voice disabled: configure baseUrl, apiKey and transcriptionModel in nebula-voice.json");
        } catch(Exception e) { NebulaClient.LOGGER.warn("Voice configuration unavailable",e); }
    }
    private static String get(JsonObject o,String k,String d) { return o.has(k)?o.get(k).getAsString():d; }
    private static boolean ready() { return base.startsWith("https://") && !key.isBlank() && !stt.isBlank(); }
    private static HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(base+path)).timeout(Duration.ofSeconds(45)).header("Authorization","Bearer "+key);
    }
    private static void listen() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                if (!NebulaAi.isEnabled() || speaking) { Thread.sleep(250); continue; }
                try (TargetDataLine line=AudioSystem.getTargetDataLine(FORMAT)) {
                    mic=line; line.open(FORMAT); line.start();
                    ByteArrayOutputStream pcm=new ByteArrayOutputStream();
                    byte[] buf=new byte[3200]; int quiet=0; boolean started=false;
                    while (NebulaAi.isEnabled() && !speaking && pcm.size()<320000) {
                        int n=line.read(buf,0,buf.length); if(n<=0) break;
                        int peak=0; for(int i=0;i+1<n;i+=2) { int v=(short)((buf[i]&255)|(buf[i+1]<<8)); peak=Math.max(peak,Math.abs(v)); }
                        if(peak>700) { started=true; quiet=0; } else if(started) quiet++;
                        if(started) pcm.write(buf,0,n);
                        if(started && quiet>=8) break;
                    }
                    line.stop(); mic=null;
                    if(started && NebulaAi.isEnabled() && !speaking) {
                        String text=transcribe(pcm.toByteArray());
                        String lower=text.toLowerCase(java.util.Locale.ROOT);
                        java.util.regex.Matcher wake=java.util.regex.Pattern.compile("\\b(?:hey|hei|hai)\\s+nebula\\b").matcher(lower);
                        int pos=wake.find() ? wake.start() : -1;
                        int end=pos>=0 ? wake.end() : -1;
                        if(pos>=0 || System.currentTimeMillis()<wakeUntil) {
                            String command=(pos>=0 ? text.substring(end) : text).replaceFirst("^[\\s,.:!?-]+","").trim();
                            if(command.isEmpty()) {
                                wakeUntil=System.currentTimeMillis()+12000;
                                Minecraft.getInstance().execute(() -> {
                                    Minecraft c=Minecraft.getInstance();
                                    if(c.player!=null) c.player.displayClientMessage(net.minecraft.network.chat.Component.literal("[Nebula AI] Mendengarkan..."),false);
                                });
                            } else {
                                wakeUntil=0;
                                Minecraft.getInstance().execute(() -> NebulaAiBridge.submit(command));
                            }
                        }
                    }
                } catch(Exception e) { mic=null; NebulaClient.LOGGER.warn("Voice input unavailable",e); Thread.sleep(5000); }
            }
        } catch(InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    private static String transcribe(byte[] pcm) throws Exception {
        ByteArrayOutputStream wav=new ByteArrayOutputStream();
        try(AudioInputStream in=new AudioInputStream(new ByteArrayInputStream(pcm),FORMAT,pcm.length/2)) { AudioSystem.write(in,AudioFileFormat.Type.WAVE,wav); }
        String boundary="NebulaVoiceBoundary";
        ByteArrayOutputStream body=new ByteArrayOutputStream();
        body.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"model\"\r\n\r\n"+stt+"\r\n--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\"speech.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        wav.writeTo(body); body.write(("\r\n--"+boundary+"--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        HttpResponse<String> r=HTTP.send(request("/audio/transcriptions").header("Content-Type","multipart/form-data; boundary="+boundary).POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build(),HttpResponse.BodyHandlers.ofString());
        if(r.statusCode()/100!=2) throw new IOException("Speech recognition HTTP "+r.statusCode());
        return JsonParser.parseString(r.body()).getAsJsonObject().get("text").getAsString();
    }
    public static void speak(String text) {
        if(!ready() || tts.isBlank() || !NebulaAi.isEnabled()) return;
        CompletableFuture.runAsync(() -> {
            speaking=true;
            try {
                JsonObject o=new JsonObject(); o.addProperty("model",tts); o.addProperty("voice",voice); o.addProperty("input",text); o.addProperty("response_format","wav");
                HttpResponse<byte[]> r=HTTP.send(request("/audio/speech").header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(o))).build(),HttpResponse.BodyHandlers.ofByteArray());
                if(r.statusCode()/100!=2) throw new IOException("Speech output HTTP "+r.statusCode());
                try(AudioInputStream in=AudioSystem.getAudioInputStream(new ByteArrayInputStream(r.body())); Clip clip=AudioSystem.getClip()) {
                    clip.open(in); clip.start(); while(clip.isRunning() && NebulaAi.isEnabled()) Thread.sleep(100);
                    clip.stop();
                }
            } catch(Exception e) { NebulaClient.LOGGER.warn("Voice output unavailable",e); }
            finally { speaking=false; }
        });
    }
}
