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
import org.lwjgl.openal.AL10;
import org.lwjgl.system.MemoryUtil;

/** Microphone bridge. Configure compatible speech endpoints in nebula-voice.json. */
public final class NebulaVoice {
    private static final Gson JSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    private static final ExecutorService AUDIO = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r,"Nebula-Voice"); t.setDaemon(true); return t; });
    private static volatile boolean speaking;
    public enum VoiceState { OFF, LISTENING, TRANSCRIBING, THINKING, SPEAKING, ERROR }
    private static volatile VoiceState state = VoiceState.OFF;
    private static volatile String lastError = "none";
    private static final java.util.concurrent.atomic.AtomicInteger pending = new java.util.concurrent.atomic.AtomicInteger();
    public static void requestStarted() { pending.incrementAndGet(); }
    public static void requestFinished() { pending.updateAndGet(n -> Math.max(0, n - 1)); }
    public static VoiceState state() {
        if (!NebulaAi.isEnabled()) return VoiceState.OFF;
        if (speaking) return VoiceState.SPEAKING;
        if (pending.get() > 0) return VoiceState.THINKING;
        return state;
    }
    private static volatile String subtitle = "";
    private static volatile long subtitleUntil, subtitleSession;
    public static void showSubtitle(String text) {
        if (!NebulaAi.isEnabled() || text == null) return;
        subtitle = text;
        subtitleSession = NebulaAi.sessionId();
        subtitleUntil = System.currentTimeMillis() + Math.min(20000, Math.max(4000, text.length() * 65L));
    }
    public static String subtitle() {
        return NebulaAi.isEnabled() && subtitleSession == NebulaAi.sessionId()
            && System.currentTimeMillis() < subtitleUntil ? subtitle : "";
    }
    /** Local diagnostics only; never expose credentials. */
    public static String diagnostics() {
        return "state=" + state() + " | STT=" + (ready() ? "configured" : "missing")
            + " | TTS=" + (speechReady() ? "configured" : "missing")
            + " | language=" + (language.isBlank() ? "auto" : language)
            + " | AI=" + (NebulaAi.isEnabled() ? "ON" : "OFF") + " | error=" + lastError;
    }

    private static final ExecutorService SPEECH = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r,"Nebula-Speech"); t.setDaemon(true); return t; });
    private static String ttsBase="", ttsKey="", language="id";
    private static long wakeUntil;
    private static volatile boolean initialized;
    private static boolean listenerStarted;
    private static String base="", key="", stt="", tts="", voice="alloy", provider="fish", fishVoice="";
    private NebulaVoice() {}
    public static synchronized void initialize() {
        if (initialized) return;
        initialized=true;
        reload();
    }
    /** Reload configuration when no microphone worker is running. */
    public static synchronized String reload() {
        if (listenerStarted) return "Listener already running; restart game to reload audio settings.";
        try {
            Path p=FabricLoader.getInstance().getConfigDir().resolve("nebula-voice.json");
            if (!Files.exists(p)) {
                JsonObject o=new JsonObject();
                o.addProperty("provider","fish"); o.addProperty("fishVoiceId",""); o.addProperty("baseUrl","https://api.fish.audio/v1"); o.addProperty("apiKey",""); o.addProperty("transcriptionModel",""); o.addProperty("speechModel",""); o.addProperty("voice","alloy"); o.addProperty("ttsBaseUrl",""); o.addProperty("ttsApiKey",""); o.addProperty("language","id");
                Files.writeString(p, new GsonBuilder().setPrettyPrinting().create().toJson(o));
            }
            JsonObject o=JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            lastError="none";
            provider=get(o,"provider","fish"); fishVoice=get(o,"fishVoiceId","");
            provider=get(o,"provider","fish"); fishVoice=get(o,"fishVoiceId","");
            base=get(o,"baseUrl","").replaceAll("/+$",""); key=get(o,"apiKey",""); stt=get(o,"transcriptionModel",""); tts=get(o,"speechModel",""); voice=get(o,"voice","alloy");
            ttsBase=get(o,"ttsBaseUrl","").replaceAll("/+$",""); ttsKey=get(o,"ttsApiKey",""); language=get(o,"language","id");
            if (fish()) { base="https://api.fish.audio/v1"; stt="transcribe-2-pro"; tts="s3-pro"; ttsBase=""; ttsKey=""; }
            if (fish()) { base="https://api.fish.audio/v1"; stt="transcribe-2-pro"; tts="s3-pro"; ttsBase=""; ttsKey=""; }
            if (language.equalsIgnoreCase("id-ID")) language="id";
            if (language.equalsIgnoreCase("auto")) language="";
            if (ready()) { AUDIO.execute(NebulaVoice::listen); listenerStarted=true; }
            else NebulaClient.LOGGER.warn("Nebula voice disabled: configure baseUrl, apiKey and transcriptionModel in nebula-voice.json");
        } catch(Exception e) { NebulaClient.LOGGER.warn("Voice configuration unavailable",e); return "Invalid voice configuration; check game log."; }
        return diagnostics();
    }
    private static String get(JsonObject o,String k,String d) { return o.has(k)?o.get(k).getAsString():d; }
    private static boolean fish() { return "fish".equalsIgnoreCase(provider); }
    private static boolean fish() { return "fish".equalsIgnoreCase(provider); }
    private static boolean ready() { return base.startsWith("https://") && !key.isBlank() && !stt.isBlank(); }
    private static boolean speechReady() { return !(tts.isBlank()) && (ttsBase.isBlank() ? base.startsWith("https://") : ttsBase.startsWith("https://")) && !(ttsKey.isBlank() && key.isBlank()); }
    private static HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(base+path)).timeout(Duration.ofSeconds(45)).header("Authorization","Bearer "+key);
    }
    private static void listen() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                if (!NebulaAi.isEnabled() || speaking) { if (!speaking) state=VoiceState.OFF; wakeUntil=0; Thread.sleep(250); continue; }
                try {
                    state=VoiceState.LISTENING;
                    long session = NebulaAi.sessionId();
                    byte[] pcm = captureUtterance();
                    if(pcm.length > 0 && NebulaAi.isEnabled() && session == NebulaAi.sessionId() && !speaking) {
                        state=VoiceState.TRANSCRIBING;
                        String text=transcribe(pcm);
                        if (!NebulaAi.isEnabled() || session != NebulaAi.sessionId() || speaking) { wakeUntil=0; continue; }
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
                                Minecraft.getInstance().execute(() -> {
                                    if (NebulaAi.isEnabled() && session == NebulaAi.sessionId()) NebulaAiBridge.submit(command);
                                });
                            }
                        }
                    }
                } catch(Exception e) { state=VoiceState.ERROR; lastError="input: " + e.getClass().getSimpleName(); NebulaClient.LOGGER.warn("Voice input unavailable",e); Thread.sleep(5000); }
            }
        } catch(InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    private static byte[] captureUtterance() throws Exception {
        long device = org.lwjgl.openal.ALC11.alcCaptureOpenDevice(
            (CharSequence) null, 16000, org.lwjgl.openal.AL10.AL_FORMAT_MONO16, 16000);
        if (device == 0L) throw new IOException("OpenAL microphone unavailable");
        java.nio.ByteBuffer buf = org.lwjgl.system.MemoryUtil.memAlloc(3200)
            .order(java.nio.ByteOrder.nativeOrder());
        ByteArrayOutputStream pcm = new ByteArrayOutputStream();
        boolean started = false;
        int quiet = 0;
        try {
            org.lwjgl.openal.ALC11.alcCaptureStart(device);
            while (NebulaAi.isEnabled() && !speaking && pcm.size() < 320000) {
                int available = org.lwjgl.openal.ALC10.alcGetInteger(device, org.lwjgl.openal.ALC11.ALC_CAPTURE_SAMPLES);
                if (available < 1600) { Thread.sleep(20); continue; }
                buf.clear();
                org.lwjgl.openal.ALC11.alcCaptureSamples(device, buf, 1600);
                int peak = 0;
                for (int i = 0; i < 3200; i += 2) peak = Math.max(peak, Math.abs((int)buf.getShort(i)));
                if (peak > 700) { started = true; quiet = 0; } else if (started) quiet++;
                if (started) {
                    for (int i = 0; i < 3200; i += 2) {
                        short v = buf.getShort(i); pcm.write(v & 255); pcm.write((v >>> 8) & 255);
                    }
                }
                if (started && quiet >= 8) break;
            }
        } finally {
            org.lwjgl.openal.ALC11.alcCaptureStop(device);
            org.lwjgl.openal.ALC11.alcCaptureCloseDevice(device);
            org.lwjgl.system.MemoryUtil.memFree(buf);
        }
        return pcm.toByteArray();
    }
    private static String transcribe(byte[] pcm) throws Exception {
        ByteArrayOutputStream wav=new ByteArrayOutputStream();
        // Encode PCM as a standard little-endian WAV without Java Sound.
        // Android runtimes may lack the desktop AudioSystem WAV provider.
        java.nio.ByteBuffer header=java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        header.put(new byte[]{'R','I','F','F'}).putInt(36+pcm.length);
        header.put(new byte[]{'W','A','V','E','f','m','t',' '}).putInt(16);
        header.putShort((short)1).putShort((short)1).putInt(16000).putInt(32000);
        header.putShort((short)2).putShort((short)16);
        header.put(new byte[]{'d','a','t','a'}).putInt(pcm.length);
        wav.write(header.array()); wav.write(pcm);
        String boundary="NebulaVoiceBoundary";
        ByteArrayOutputStream body=new ByteArrayOutputStream();
        String languageField = language.isBlank() ? "" : "--"+boundary+"\r\nContent-Disposition: form-data; name=\"language\"\r\n\r\n"+language+"\r\n";
        body.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"model\"\r\n\r\n"+stt+"\r\n"+languageField+"--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\"speech.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        wav.writeTo(body); body.write(("\r\n--"+boundary+"--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        if (fish()) {
            body.reset();
            body.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"audio\"; filename=\"speech.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
            wav.writeTo(body);
            body.write(("\r\n--"+boundary+"--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        HttpRequest.Builder req=request(fish()?"/asr":"/audio/transcriptions").header("Content-Type","multipart/form-data; boundary="+boundary);
        if (fish()) req.header("model",stt);
        HttpResponse<String> r=HTTP.send(req.POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build(),HttpResponse.BodyHandlers.ofString());
        if(r.statusCode()/100!=2) throw new IOException("Speech recognition HTTP "+r.statusCode());
        return JsonParser.parseString(r.body()).getAsJsonObject().get("text").getAsString();
    }
    /** Play PCM WAV through the game's OpenAL context (no desktop Java Sound). */
    private static void playWave(byte[] wav, long session) throws Exception {
        java.nio.ByteBuffer b=java.nio.ByteBuffer.wrap(wav).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        if (wav.length<44 || b.getInt(0)!=0x46464952 || b.getInt(8)!=0x45564157)
            throw new IOException("Expected RIFF WAV");
        int rate=0, channels=0, bits=0, format=0, offset=-1, length=0;
        for (int p=12; p<=wav.length-8;) {
            int tag=b.getInt(p), n=b.getInt(p+4);
            if (n<0 || n>wav.length-p-8) throw new IOException("Invalid WAV chunk");
            int start=p+8;
            if (tag==0x20746d66 && n>=16) {
                format=Short.toUnsignedInt(b.getShort(start));
                channels=Short.toUnsignedInt(b.getShort(start+2));
                rate=b.getInt(start+4); bits=Short.toUnsignedInt(b.getShort(start+14));
            } else if (tag==0x61746164) { offset=start; length=n; }
            long next=(long)start+n+(n&1);
            if (next>wav.length) break;
            p=(int)next;
        }
        if (format!=1 || bits!=16 || (channels!=1 && channels!=2) || rate<8000 || rate>192000 || offset<0 || length<=0 || length%(channels*2)!=0)
            throw new IOException("Unsupported WAV; expected PCM 16-bit mono/stereo");
        java.nio.ByteBuffer pcm=MemoryUtil.memAlloc(length);
        int source=0, buffer=0;
        try {
            pcm.put(wav,offset,length).flip();
            source=AL10.alGenSources(); buffer=AL10.alGenBuffers();
            if (source==0 || buffer==0) throw new IOException("OpenAL unavailable");
            AL10.alBufferData(buffer,channels==1?AL10.AL_FORMAT_MONO16:AL10.AL_FORMAT_STEREO16,pcm,rate);
            AL10.alSourcei(source,AL10.AL_BUFFER,buffer);
            AL10.alSourcei(source,AL10.AL_SOURCE_RELATIVE,AL10.AL_TRUE);
            AL10.alSourcePlay(source);
            if (AL10.alGetError()!=AL10.AL_NO_ERROR) throw new IOException("OpenAL playback failed");
            while (AL10.alGetSourcei(source,AL10.AL_SOURCE_STATE)==AL10.AL_PLAYING && NebulaAi.isEnabled() && session==NebulaAi.sessionId())
                Thread.sleep(50);
        } finally {
            if (source!=0) { AL10.alSourceStop(source); AL10.alSourcei(source,AL10.AL_BUFFER,0); AL10.alDeleteSources(source); }
            if (buffer!=0) AL10.alDeleteBuffers(buffer);
            MemoryUtil.memFree(pcm);
        }
    }
    public static void speak(String text) {
        if(!speechReady() || !NebulaAi.isEnabled()) return;
        long session = NebulaAi.sessionId();
        SPEECH.execute(() -> {
            if (!NebulaAi.isEnabled() || session != NebulaAi.sessionId()) return;
            speaking=true;
            state=VoiceState.SPEAKING;
            try {
                JsonObject o=new JsonObject();
                if (fish()) {
                    o.addProperty("text",text); o.addProperty("format","wav");
                    if (!fishVoice.isBlank()) o.addProperty("reference_id",fishVoice);
                } else {
                    o.addProperty("model",tts); o.addProperty("voice",voice); o.addProperty("input",text); o.addProperty("response_format","wav");
                }
                String endpoint=ttsBase.isBlank()?base:ttsBase;
                String auth=ttsKey.isBlank()?key:ttsKey;
                if(!endpoint.startsWith("https://")) throw new IOException("Invalid speech endpoint");
                HttpRequest.Builder speechRequest=HttpRequest.newBuilder(URI.create(endpoint+(fish()?"/tts":"/audio/speech")));
                if (fish()) speechRequest.header("model",tts);
                HttpResponse<byte[]> r=HTTP.send(speechRequest
                    .timeout(Duration.ofSeconds(45)).header("Authorization","Bearer "+auth)
                    .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(o))).build(),HttpResponse.BodyHandlers.ofByteArray());
                if(r.statusCode()/100!=2) throw new IOException("Speech output HTTP "+r.statusCode());
                playWave(r.body(), session);
            } catch(Exception e) { lastError="output: " + e.getClass().getSimpleName(); NebulaClient.LOGGER.warn("Voice output unavailable",e); }
            finally { speaking=false; state=NebulaAi.isEnabled()?VoiceState.LISTENING:VoiceState.OFF; }
        });
    }
}
