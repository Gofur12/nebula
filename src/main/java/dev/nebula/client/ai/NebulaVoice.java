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
    // ===== ISI DI SINI (jangan push ke GitHub publik) =====
    private static final String FISH_API_KEY = "sk-fish-6gtxvZWhuTqbz12WvArWn1gnFBnkLJMVeoVYIaBh37U2KUk5t";
    private static final String CF_ACCOUNT_ID = "e902fc92e4ff9d6345d74194c771a125";
    private static final String CF_API_TOKEN = "cfut_qkDGl2cTaMXGH3Z8jVA94VZsvoOQkAXAVJqHJCzTbf7f0a32";
    private static final String STT_MODEL = "@cf/openai/whisper-large-v3-turbo";
    // =====================================================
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
    private static volatile long sttMs=-1, aiMs=-1, ttsMs=-1;
    static long latencyStart() { return System.nanoTime(); }
    static void recordLatency(String stage, long start) {
        long ms=TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);
        switch(stage) {
            case "STT" -> sttMs=ms;
            case "AI" -> aiMs=ms;
            case "TTS" -> ttsMs=ms;
            default -> { return; }
        }
        NebulaClient.LOGGER.info("Nebula latency {}: {} ms",stage,ms);
    }
    private static String latency(long ms) { return ms<0?"-":ms+" ms"; }
    /** Local diagnostics only; never expose credentials. */
    public static String diagnostics() {
        return "state=" + state() + " | STT=" + (ready() ? "configured" : "missing")
            + " | TTS=" + (speechReady() ? "configured" : "missing")
            + " | language=" + (language.isBlank() ? "auto" : language)
            + " | AI=" + (NebulaAi.isEnabled() ? "ON" : "OFF") + " | error=" + lastError
            + " | latency STT=" + latency(sttMs) + " AI=" + latency(aiMs) + " TTS=" + latency(ttsMs);
    }

    private static final ExecutorService SPEECH = Executors.newSingleThreadExecutor(r -> { Thread t = new Thread(r,"Nebula-Speech"); t.setDaemon(true); return t; });
    private static String ttsBase="", ttsKey="", language="";
    private static String sttBase="", sttKey="";
    private static volatile boolean talking;
    /** Diisi tiap tick dari keybind push-to-talk. */
    public static void setTalking(boolean down) { talking=down; }
    private static volatile boolean initialized;
    private static volatile boolean listenerStarted;
    private static String base="", key="", stt="", tts="", voice="alloy", provider="fish";
    private static volatile String fishVoice="";
    private NebulaVoice() {}
    public static synchronized void initialize() {
        if (initialized) return;
        initialized=true;
        reload();
    }
    public static final String VOICE_MALE="a003f93264534ec1aeafb1d07dcc5d59";
    public static final String VOICE_FEMALE="bf5634e34ee5489991fe687ad0d202c5";
    public static String selectedVoice() { return fishVoice; }
    public static synchronized void selectVoice(String id) {
        if (!VOICE_MALE.equals(id) && !VOICE_FEMALE.equals(id)) return;
        try {
            Path p=FabricLoader.getInstance().getConfigDir().resolve("nebula-voice.json");
            JsonObject o=Files.exists(p)?JsonParser.parseString(Files.readString(p)).getAsJsonObject():new JsonObject();
            o.addProperty("fishVoiceId",id);
            Files.writeString(p,new GsonBuilder().setPrettyPrinting().create().toJson(o));
            fishVoice=id;
        } catch(Exception e) { NebulaClient.LOGGER.warn("Could not save voice selection",e); }
    }
    /** Reload configuration when no microphone worker is running. */
    public static synchronized String reload() {
        if (listenerStarted) return "Listener already running; restart game to reload audio settings.";
        try {
            Path p=FabricLoader.getInstance().getConfigDir().resolve("nebula-voice.json");
            if (!Files.exists(p)) {
                JsonObject o=new JsonObject();
                o.addProperty("provider","fish"); o.addProperty("fishVoiceId","3164d8be94bf48c3a815a89d62351d6a"); o.addProperty("baseUrl","https://api.fish.audio/v1"); o.addProperty("apiKey",""); o.addProperty("transcriptionModel",""); o.addProperty("speechModel",""); o.addProperty("voice","alloy"); o.addProperty("ttsBaseUrl",""); o.addProperty("ttsApiKey",""); o.addProperty("language","auto"); o.addProperty("sttBaseUrl","https://api.groq.com/openai/v1"); o.addProperty("sttApiKey",""); o.addProperty("sttModel","whisper-large-v3-turbo");
                Files.writeString(p, new GsonBuilder().setPrettyPrinting().create().toJson(o));
            }
            JsonObject o=JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            lastError="none";
            provider=get(o,"provider","fish"); fishVoice=get(o,"fishVoiceId","3164d8be94bf48c3a815a89d62351d6a");
            base=get(o,"baseUrl","").replaceAll("/+$",""); key=pick(o,"apiKey",FISH_API_KEY); stt=get(o,"transcriptionModel",""); tts=get(o,"speechModel",""); voice=get(o,"voice","alloy");
            ttsBase=get(o,"ttsBaseUrl","").replaceAll("/+$",""); ttsKey=get(o,"ttsApiKey",""); language=get(o,"language","auto");
            // Use multilingual auto-detection for the legacy default.
            if (language.equalsIgnoreCase("id") || language.equalsIgnoreCase("id-ID")) language="auto";
            if (fish()) { base="https://api.fish.audio/v1"; stt="transcribe-2-pro"; tts=pick(o,"speechModel","s3-pro-free"); ttsBase=""; ttsKey=""; }
            // STT terpisah (mis. Groq); TTS tetap ikut "provider"
            sttBase="https://api.groq.com/openai/v1";
            sttKey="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";
            stt="whisper-large-v3-turbo";
            if (language.equalsIgnoreCase("id-ID")) language="id";
            if (language.equalsIgnoreCase("auto")) language="";
            if (ready()) { AUDIO.execute(NebulaVoice::listen); listenerStarted=true; }
            else NebulaClient.LOGGER.warn("Nebula voice disabled: configure apiKey (or sttBaseUrl, sttApiKey, sttModel) in nebula-voice.json");
        } catch(Exception e) { NebulaClient.LOGGER.warn("Voice configuration unavailable",e); return "Invalid voice configuration; check game log."; }
        return diagnostics();
    }
    /** Panggil saat client ditutup. */
    public static void shutdown() {
        AUDIO.shutdownNow();
        SPEECH.shutdownNow();
    }
    private static final class SpeechRejected extends IOException {
        final int status;
        SpeechRejected(int status) {
            super("Speech recognition HTTP "+status+" (cek API key / saldo)");
            this.status=status;
        }
    }
    private static String get(JsonObject o,String k,String d) { return o.has(k)?o.get(k).getAsString():d; }
    // Config boleh kosong: pakai nilai bawaan dari kode
    private static String pick(JsonObject o,String k,String d) { String v=get(o,k,"").trim(); return v.isEmpty()?d:v; }
    private static boolean fish() { return "fish".equalsIgnoreCase(provider); }
    private static boolean externalStt() { return !sttBase.isBlank(); }
    // Key Fish tidak pernah dikirim ke server STT lain
    private static boolean ready() {
        String url=externalStt()?sttBase:base, auth=externalStt()?sttKey:key;
        return url.startsWith("https://") && !auth.isBlank() && !stt.isBlank();
    }
    private static boolean speechReady() { return !(tts.isBlank()) && (ttsBase.isBlank() ? base.startsWith("https://") : ttsBase.startsWith("https://")) && !(ttsKey.isBlank() && key.isBlank()); }
    private static HttpRequest.Builder request(String path) {
        String url=externalStt()?sttBase:base, auth=externalStt()?sttKey:key;
        return HttpRequest.newBuilder(URI.create(url+path)).timeout(Duration.ofSeconds(45)).header("Authorization","Bearer "+auth);
    }
    private static void listen() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                if (!NebulaAi.isEnabled() || speaking || !talking) { if (!speaking) state=VoiceState.OFF; Thread.sleep(50); continue; }
                try {
                    state=VoiceState.LISTENING;
                    long session = NebulaAi.sessionId();
                    byte[] pcm = captureUtterance();
                    if(pcm.length > 0 && NebulaAi.isEnabled() && session == NebulaAi.sessionId() && !speaking) {
                        state=VoiceState.TRANSCRIBING;
                        long sttStart=latencyStart();
                        String text;
                        try { text=transcribe(pcm); } finally { recordLatency("STT",sttStart); }
                        if (!NebulaAi.isEnabled() || session != NebulaAi.sessionId() || speaking) continue;
                        String command=text.replaceFirst("(?i)^\\s*(?:hey|hei|hai)\\s+nebula\\b","")
                            .replaceFirst("^[\\s,.:!?-]+","").trim();
                        if(!command.isEmpty()) Minecraft.getInstance().execute(() -> {
                            if (NebulaAi.isEnabled() && session == NebulaAi.sessionId()) NebulaAiBridge.submit(command);
                        });
                    }
                } catch(InterruptedException e) { throw e;
                } catch(SpeechRejected e) {
                    // Key salah atau saldo habis: berhenti, jangan diulang terus
                    state=VoiceState.ERROR; lastError="input: HTTP "+e.status;
                    NebulaClient.LOGGER.warn("Voice input dimatikan: {}",e.getMessage());
                    listenerStarted=false;
                    return;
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
        try {
            org.lwjgl.openal.ALC11.alcCaptureStart(device);
            // Rekam selama tombol ditahan, maksimal 10 detik
            while (talking && NebulaAi.isEnabled() && !speaking && pcm.size() < 320000) {
                int available = org.lwjgl.openal.ALC10.alcGetInteger(device, org.lwjgl.openal.ALC11.ALC_CAPTURE_SAMPLES);
                if (available < 1600) { Thread.sleep(20); continue; }
                buf.clear();
                org.lwjgl.openal.ALC11.alcCaptureSamples(device, buf, 1600);
                for (int i = 0; i < 3200; i += 2) {
                    short v = buf.getShort(i); pcm.write(v & 255); pcm.write((v >>> 8) & 255);
                }
            }
            // Tunggu tombol dilepas supaya tidak langsung merekam ulang
            while (talking && pcm.size() >= 320000) Thread.sleep(50);
        } finally {
            org.lwjgl.openal.ALC11.alcCaptureStop(device);
            org.lwjgl.openal.ALC11.alcCaptureCloseDevice(device);
            org.lwjgl.system.MemoryUtil.memFree(buf);
        }
        return pcm.size() < 9600 ? new byte[0] : pcm.toByteArray(); // abaikan < 0,3 detik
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
        boolean fishStt=fish() && !externalStt();
        String boundary="NebulaVoiceBoundary";
        ByteArrayOutputStream body=new ByteArrayOutputStream();
        String languageField = language.isBlank() ? "" : "--"+boundary+"\r\nContent-Disposition: form-data; name=\"language\"\r\n\r\n"+language+"\r\n";
        body.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"model\"\r\n\r\n"+stt+"\r\n"+languageField+"--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\"speech.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        wav.writeTo(body); body.write(("\r\n--"+boundary+"--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        if (fishStt) {
            body.reset();
            body.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"audio\"; filename=\"speech.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
            wav.writeTo(body);
            body.write(("\r\n--"+boundary+"--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        // Cloudflare Workers AI: JSON + audio base64, bukan multipart
        if (externalStt() && sttBase.startsWith("https://api.cloudflare.com/")) {
            JsonObject in=new JsonObject();
            in.addProperty("audio",java.util.Base64.getEncoder().encodeToString(wav.toByteArray()));
            if (!language.isBlank()) in.addProperty("language",language);
            HttpResponse<String> cf=HTTP.send(request("/"+stt).header("Content-Type","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(in))).build(),HttpResponse.BodyHandlers.ofString());
            checkStt(cf.statusCode());
            return JsonParser.parseString(cf.body()).getAsJsonObject().getAsJsonObject("result").get("text").getAsString();
        }
        HttpRequest.Builder req=request(fishStt?"/asr":"/audio/transcriptions").header("Content-Type","multipart/form-data; boundary="+boundary);
        if (fishStt) req.header("model",stt);
        HttpResponse<String> r=HTTP.send(req.POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build(),HttpResponse.BodyHandlers.ofString());
        checkStt(r.statusCode());
        return JsonParser.parseString(r.body()).getAsJsonObject().get("text").getAsString();
    }
    private static void checkStt(int code) throws IOException {
        if(code==401 || code==402 || code==403) throw new SpeechRejected(code);
        if(code/100!=2) throw new IOException("Speech recognition HTTP "+code);
    }
    /** Play PCM WAV through the game's OpenAL context (no desktop Java Sound). */
    private static void playWave(byte[] wav, long session) throws Exception {
        java.nio.ByteBuffer b=java.nio.ByteBuffer.wrap(wav).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        if (wav.length<44 || b.getInt(0)!=0x46464952 || b.getInt(8)!=0x45564157)
            throw new IOException("Expected RIFF WAV");
        int rate=0, channels=0, bits=0, format=0, offset=-1, length=0;
        for (int p=12; p<=wav.length-8;) {
            int tag=b.getInt(p), n=b.getInt(p+4);
            int start=p+8;
            if (n<0 || n>wav.length-start) {
                // WAV hasil streaming sering menulis ukuran data -1 atau kebesaran
                if (tag!=0x61746164) throw new IOException("Invalid WAV chunk");
                n=wav.length-start;
            }
            if (tag==0x20746d66 && n>=16) {
                format=Short.toUnsignedInt(b.getShort(start));
                channels=Short.toUnsignedInt(b.getShort(start+2));
                rate=b.getInt(start+4); bits=Short.toUnsignedInt(b.getShort(start+14));
            } else if (tag==0x61746164) { offset=start; length=n; }
            long next=(long)start+n+(n&1);
            if (next>wav.length) break;
            p=(int)next;
        }
        if (channels>0 && length>0) length-=length%(channels*2);
        if (format!=1 || bits!=16 || (channels!=1 && channels!=2) || rate<8000 || rate>192000 || offset<0 || length<=0)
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
        if(!speechReady() || !NebulaAi.isEnabled() || SPEECH.isShutdown()) return;
        long session = NebulaAi.sessionId();
        SPEECH.execute(() -> {
            if (!NebulaAi.isEnabled() || session != NebulaAi.sessionId()) return;
            speaking=true;
            state=VoiceState.SPEAKING;
            try {
                JsonObject o=new JsonObject();
                if (fish()) {
                    o.addProperty("text",text); o.addProperty("format","wav");
                    String selected=fishVoice;
                    if (selected.isBlank()) throw new IOException("Fish voice ID missing");
                    o.addProperty("reference_id",selected);
                } else {
                    o.addProperty("model",tts); o.addProperty("voice",voice); o.addProperty("input",text); o.addProperty("response_format","wav");
                }
                String endpoint=ttsBase.isBlank()?base:ttsBase;
                String auth=ttsKey.isBlank()?key:ttsKey;
                if(!endpoint.startsWith("https://")) throw new IOException("Invalid speech endpoint");
                HttpRequest.Builder speechRequest=HttpRequest.newBuilder(URI.create(endpoint+(fish()?"/tts":"/audio/speech")));
                if (fish()) speechRequest.header("model",tts);
                long ttsStart=latencyStart();
                HttpResponse<byte[]> r=HTTP.send(speechRequest
                    .timeout(Duration.ofSeconds(45)).header("Authorization","Bearer "+auth)
                    .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(o))).build(),HttpResponse.BodyHandlers.ofByteArray());
                recordLatency("TTS",ttsStart);
                if(r.statusCode()/100!=2) throw new IOException("Speech output HTTP "+r.statusCode());
                playWave(r.body(), session);
            } catch(Exception e) { lastError="output: " + e.getClass().getSimpleName(); NebulaClient.LOGGER.warn("Voice output unavailable",e); }
            finally { speaking=false; state=NebulaAi.isEnabled()?VoiceState.LISTENING:VoiceState.OFF; }
        });
    }
}
