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
import java.util.concurrent.atomic.*;
import org.lwjgl.openal.AL10;
import org.lwjgl.system.MemoryUtil;

public final class NebulaVoice {
    private static final Gson JSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    private static final ExecutorService AUDIO = Executors.newSingleThreadExecutor(r -> { Thread t=new Thread(r,"Nebula-Voice"); t.setDaemon(true); return t; });
    private static final ExecutorService SPEECH = Executors.newSingleThreadExecutor(r -> { Thread t=new Thread(r,"Nebula-Speech"); t.setDaemon(true); return t; });
    private static volatile boolean speaking, initialized, listenerStarted;
    private static final AtomicBoolean armed = new AtomicBoolean();
    private static volatile boolean wakeEnabled;
    public static String wakeSetup() {
        if (!NebulaAi.isEnabled() || !listenerStarted || isBusy()) return "Aktifkan AI dan tunggu voice idle dulu.";
        wakeEnabled=false; LocalWakeWord.enroll(); armed.set(true);
        return "Rekam 3 kali: ucapkan Hey Nebula, beri jeda tiap kali.";
    }
    public static String wakeToggle(boolean on) {
        if (on && !LocalWakeWord.ready()) return "Jalankan /nebulaai wake setup dulu.";
        if (!on && LocalWakeWord.enrolling()) { LocalWakeWord.cancelEnrollment(); armed.set(false); }
        wakeEnabled=on; return "Wake word " + (on ? "ON" : "OFF");
    }
    private static final AtomicInteger pending = new AtomicInteger(), speechJobs = new AtomicInteger();
    public enum VoiceState { OFF, LISTENING, TRANSCRIBING, THINKING, SPEAKING, ERROR }
    private static volatile VoiceState state=VoiceState.OFF;
    private static volatile String lastError="none", subtitle="";
    private static volatile long subtitleUntil, subtitleSession, sttMs=-1, aiMs=-1, ttsMs=-1;
    // Copy your existing API keys here from the old file before building.
    static String groqApiKey() { return GROQ_API_KEY; }
    private static final String GROQ_API_KEY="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";
    private static final String FISH_API_KEY="sk-fish-6gtxvZWhuTqbz12WvArWn1gnFBnkLJMVeoVYIaBh37U2KUk5t";
    private static final String base="https://api.fish.audio/v1", key=FISH_API_KEY;
    private static final String sttBase="https://api.groq.com/openai/v1", sttKey=GROQ_API_KEY;
    private static final String stt="whisper-large-v3-turbo", tts="s2.1-pro-free";
    private static final String ttsBase="", ttsKey="", language="", voice="alloy", provider="fish";
    private static volatile String fishVoice="3164d8be94bf48c3a815a89d62351d6a";
    public static final String VOICE_MALE="a003f93264534ec1aeafb1d07dcc5d59";
    public static final String VOICE_FEMALE="bf5634e34ee5489991fe687ad0d202c5";
    private NebulaVoice() {}
    public static void requestStarted() { pending.incrementAndGet(); }
    public static void requestFinished() { pending.updateAndGet(n -> Math.max(0,n-1)); }
    public static VoiceState state() {
        if(!NebulaAi.isEnabled()) return VoiceState.OFF;
        if(speaking) return VoiceState.SPEAKING;
        if(pending.get()>0) return VoiceState.THINKING;
        return state;
    }
    public static void showSubtitle(String text) {
        if(!NebulaAi.isEnabled() || text==null) return;
        NebulaExpression.update(text);
        subtitle=text; subtitleSession=NebulaAi.sessionId();
        subtitleUntil=System.currentTimeMillis()+Math.max(6000L, text.length()*85L);
    }
    public static String subtitle() { return NebulaAi.isEnabled() && subtitleSession==NebulaAi.sessionId() && System.currentTimeMillis()<subtitleUntil ? subtitle : ""; }
    static long latencyStart() { return System.nanoTime(); }
    static void recordLatency(String stage,long start) {
        long ms=TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);
        switch(stage) { case "STT" -> sttMs=ms; case "AI" -> aiMs=ms; case "TTS" -> ttsMs=ms; default -> { return; } }
        NebulaClient.LOGGER.info("Nebula latency {}: {} ms",stage,ms);
    }
    private static String latency(long ms) { return ms<0?"-":ms+" ms"; }
    public static String diagnostics() { return "state="+state()+" | STT="+(ready()?"configured":"missing")+" | TTS="+(speechReady()?"configured":"missing")+" | AI="+(NebulaAi.isEnabled()?"ON":"OFF")+" | error="+lastError+" | latency STT="+latency(sttMs)+" AI="+latency(aiMs)+" TTS="+latency(ttsMs); }
    public static String selectedVoice() { return fishVoice; }
    private static Path voicePreference() { return FabricLoader.getInstance().getConfigDir().resolve("nebula-voice-selection.properties"); }
    public static synchronized void selectVoice(String id) {
        if(!VOICE_MALE.equals(id) && !VOICE_FEMALE.equals(id)) return;
        fishVoice=id;
        try { Files.writeString(voicePreference(),id); } catch(Exception e) { NebulaClient.LOGGER.warn("Could not save voice selection",e); }
    }
    public static synchronized void initialize() { if(initialized) return; initialized=true; reload(); }
    public static synchronized String reload() {
        if(listenerStarted) return diagnostics();
        try { if(Files.exists(voicePreference())) { String id=Files.readString(voicePreference()).trim(); if(VOICE_MALE.equals(id)||VOICE_FEMALE.equals(id)) fishVoice=id; } }
        catch(Exception e) { NebulaClient.LOGGER.warn("Could not load voice selection",e); }
        lastError="none";
        LocalWakeWord.load(); wakeEnabled=LocalWakeWord.ready();
        if(ready() && !AUDIO.isShutdown()) { listenerStarted=true; AUDIO.execute(NebulaVoice::listen); }
        else NebulaClient.LOGGER.warn("Set GROQ_API_KEY in NebulaVoice.java");
        return diagnostics();
    }
    public static void shutdown() { armed.set(false); AUDIO.shutdownNow(); SPEECH.shutdownNow(); }
    public static boolean isBusy() {
        return armed.get() || speaking || pending.get()>0 || speechJobs.get()>0
            || state==VoiceState.TRANSCRIBING;
    }
    public static void startTalk() {
        if(!NebulaAi.isEnabled() || !listenerStarted || armed.get()) return;
        // Pressing V during a reply interrupts it. The listener waits for old
        // audio and requests to drain before opening the microphone.
        if(speaking || pending.get()>0 || speechJobs.get()>0) NebulaAi.interrupt();
        if(armed.compareAndSet(false,true)) { lastError="none"; state=VoiceState.LISTENING; }
    }
    private static final class SpeechRejected extends IOException {
        final int status;
        SpeechRejected(int status) { super("Speech recognition HTTP "+status); this.status=status; }
    }
    private static boolean fish() { return "fish".equalsIgnoreCase(provider); }
    private static boolean ready() { return sttBase.startsWith("https://") && !sttKey.isBlank() && !sttKey.startsWith("ISI_") && !stt.isBlank(); }
    private static boolean speechReady() { return !tts.isBlank() && (ttsBase.isBlank()?base:ttsBase).startsWith("https://") && !(ttsKey.isBlank() && (key.isBlank() || key.startsWith("ISI_"))); }
    private static HttpRequest.Builder request(String path) { return HttpRequest.newBuilder(URI.create(sttBase+path)).timeout(Duration.ofSeconds(45)).header("Authorization","Bearer "+sttKey); }
    private static void listen() {
        try {
            while(!Thread.currentThread().isInterrupted()) {
                boolean wakeListen = !armed.get() && wakeEnabled && LocalWakeWord.ready() && !LocalWakeWord.enrolling();
                if((!armed.get() && !wakeListen) || !NebulaAi.isEnabled() || speaking || pending.get()>0 || speechJobs.get()>0) {
                    if(!NebulaAi.isEnabled()) armed.set(false);
                    if(!speaking && state!=VoiceState.ERROR) state=VoiceState.OFF;
                    Thread.sleep(20); continue;
                }
                try {
                    state=VoiceState.LISTENING; long session=NebulaAi.sessionId();
                    byte[] pcm=captureUtterance(session, wakeListen);
                    if (wakeListen) {
                        if (pcm.length>0 && wakeEnabled && !armed.get() && NebulaAi.isEnabled() && session==NebulaAi.sessionId() && LocalWakeWord.matches(pcm)) armed.set(true);
                        continue;
                    }
                    if (LocalWakeWord.enrolling()) {
                        if (pcm.length>0 && NebulaAi.isEnabled() && session==NebulaAi.sessionId()) {
                            int count=LocalWakeWord.sample(pcm);
                            if (count==3) { wakeEnabled=LocalWakeWord.ready(); armed.set(false); }
                            final String msg=count<0 ? "Sampel terlalu pendek, ulangi." : count==3 ? "Wake word siap." : "Sampel "+count+"/3, ulangi Hey Nebula.";
                            Minecraft.getInstance().execute(() -> { var p=Minecraft.getInstance().player; if(p!=null) p.displayClientMessage(net.minecraft.network.chat.Component.literal("[Nebula] "+msg),false); });
                        } else if (!NebulaAi.isEnabled()) { armed.set(false); LocalWakeWord.cancelEnrollment(); }
                        continue;
                    }
                    armed.set(false);
                    if(pcm.length>0 && NebulaAi.isEnabled() && session==NebulaAi.sessionId() && !speaking) {
                        state=VoiceState.TRANSCRIBING; long start=latencyStart(); String text;
                        try { text=transcribe(pcm); } finally { recordLatency("STT",start); }
                        if(!NebulaAi.isEnabled() || session!=NebulaAi.sessionId() || speaking) continue;
                        String command=text.trim();
                        if(!command.isEmpty()) Minecraft.getInstance().execute(() -> {
                            if(NebulaAi.isEnabled() && session==NebulaAi.sessionId()) NebulaAiBridge.submit(command);
                        });
                    }
                    state=VoiceState.OFF;
                } catch(InterruptedException e) { throw e;
                } catch(SpeechRejected e) {
                    armed.set(false); state=VoiceState.ERROR; lastError="input: HTTP "+e.status;
                    NebulaClient.LOGGER.warn("Voice input rejected: {}",e.getMessage());
                } catch(Exception e) {
                    armed.set(false); state=VoiceState.ERROR; lastError="input: "+e.getClass().getSimpleName();
                    NebulaClient.LOGGER.warn("Voice input unavailable",e);
                }
            }
        } catch(InterruptedException e) { Thread.currentThread().interrupt(); }
        finally { armed.set(false); listenerStarted=false; state=VoiceState.OFF; }
    }
    private static byte[] captureUtterance(long session, boolean wakeListen) throws Exception {
        long device=org.lwjgl.openal.ALC11.alcCaptureOpenDevice((CharSequence)null,16000,AL10.AL_FORMAT_MONO16,16000);
        if(device==0L) throw new IOException("OpenAL microphone unavailable");
        final int chunk=320, maxBytes=320000, silenceFrames=35, preFrames=10;
        java.nio.ByteBuffer buf=MemoryUtil.memAlloc(chunk*2).order(java.nio.ByteOrder.nativeOrder());
        ByteArrayOutputStream pcm=new ByteArrayOutputStream();
        java.util.ArrayDeque<byte[]> pre=new java.util.ArrayDeque<>();
        boolean active=false; int quiet=0, voiced=0, onset=0;
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(15);
        try {
            org.lwjgl.openal.ALC11.alcCaptureStart(device);
            while((wakeListen ? wakeEnabled && !armed.get() : armed.get()) && NebulaAi.isEnabled() && session==NebulaAi.sessionId() && !speaking && pending.get()==0 && pcm.size()<maxBytes && System.nanoTime()<deadline) {
                int available=org.lwjgl.openal.ALC10.alcGetInteger(device,org.lwjgl.openal.ALC11.ALC_CAPTURE_SAMPLES);
                if(available<chunk) { Thread.sleep(5); continue; }
                ByteArrayOutputStream frame=new ByteArrayOutputStream(chunk*2);
                readSamples(device,buf,frame,chunk); byte[] bytes=frame.toByteArray(); double energy=0;
                for(int i=0;i<bytes.length;i+=2) { short v=(short)((bytes[i]&255)|(bytes[i+1]<<8)); energy+=(double)v*v; }
                boolean voice=Math.sqrt(energy/chunk)>=450;
                if(!active) {
                    pre.addLast(bytes); if(pre.size()>preFrames) pre.removeFirst(); onset=voice?onset+1:0;
                    if(onset>=3) { active=true; for(byte[] f:pre) pcm.write(f); pre.clear(); voiced=onset; }
                } else {
                    pcm.write(bytes); if(voice) { voiced++; quiet=0; } else quiet++;
                    if(quiet>=silenceFrames) break;
                }
            }
        } finally { org.lwjgl.openal.ALC11.alcCaptureStop(device); org.lwjgl.openal.ALC11.alcCaptureCloseDevice(device); MemoryUtil.memFree(buf); }
        return active && voiced>=10 && pcm.size()>=9600 && (wakeListen ? wakeEnabled && !armed.get() : armed.get()) && NebulaAi.isEnabled() && session==NebulaAi.sessionId() && !speaking && pending.get()==0 ? pcm.toByteArray():new byte[0];
    }
    private static void readSamples(long device,java.nio.ByteBuffer buf,ByteArrayOutputStream pcm,int n) {
        buf.clear(); org.lwjgl.openal.ALC11.alcCaptureSamples(device,buf,n);
        for(int i=0;i<n*2;i+=2) { short v=buf.getShort(i); pcm.write(v&255); pcm.write((v>>>8)&255); }
    }
    private static String transcribe(byte[] pcm) throws Exception {
        ByteArrayOutputStream wav=new ByteArrayOutputStream();
        java.nio.ByteBuffer h=java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        h.put(new byte[]{'R','I','F','F'}).putInt(36+pcm.length); h.put(new byte[]{'W','A','V','E','f','m','t',' '}).putInt(16);
        h.putShort((short)1).putShort((short)1).putInt(16000).putInt(32000).putShort((short)2).putShort((short)16);
        h.put(new byte[]{'d','a','t','a'}).putInt(pcm.length); wav.write(h.array()); wav.write(pcm);
        String boundary="NebulaVoiceBoundary"; ByteArrayOutputStream body=new ByteArrayOutputStream();
        String lang=language.isBlank()?"":"--"+boundary+"\r\nContent-Disposition: form-data; name=\"language\"\r\n\r\n"+language+"\r\n";
        body.write(("--"+boundary+"\r\nContent-Disposition: form-data; name=\"model\"\r\n\r\n"+stt+"\r\n"+lang+"--"+boundary+"\r\nContent-Disposition: form-data; name=\"file\"; filename=\"speech.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        wav.writeTo(body); body.write(("\r\n--"+boundary+"--\r\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        HttpResponse<String> r=HTTP.send(request("/audio/transcriptions").header("Content-Type","multipart/form-data; boundary="+boundary).POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray())).build(),HttpResponse.BodyHandlers.ofString());
        int code=r.statusCode(); if(code==401 || code==402 || code==403) throw new SpeechRejected(code);
        if(code/100!=2) throw new IOException("Speech recognition HTTP "+code);
        return JsonParser.parseString(r.body()).getAsJsonObject().get("text").getAsString();
    }
    private static void playWave(byte[] wav,long session) throws Exception {
        java.nio.ByteBuffer b=java.nio.ByteBuffer.wrap(wav).order(java.nio.ByteOrder.LITTLE_ENDIAN);
        if(wav.length<44 || b.getInt(0)!=0x46464952 || b.getInt(8)!=0x45564157) throw new IOException("Expected RIFF WAV");
        int rate=0,channels=0,bits=0,format=0,offset=-1,length=0;
        for(int p=12;p<=wav.length-8;) {
            int tag=b.getInt(p),n=b.getInt(p+4),start=p+8;
            if(n<0 || n>wav.length-start) { if(tag!=0x61746164) throw new IOException("Invalid WAV chunk"); n=wav.length-start; }
            if(tag==0x20746d66 && n>=16) { format=Short.toUnsignedInt(b.getShort(start)); channels=Short.toUnsignedInt(b.getShort(start+2)); rate=b.getInt(start+4); bits=Short.toUnsignedInt(b.getShort(start+14)); }
            else if(tag==0x61746164) { offset=start; length=n; }
            long next=(long)start+n+(n&1); if(next>wav.length) break; p=(int)next;
        }
        if(channels>0 && length>0) length-=length%(channels*2);
        if(format!=1 || bits!=16 || (channels!=1 && channels!=2) || rate<8000 || rate>192000 || offset<0 || length<=0) throw new IOException("Unsupported WAV");
        java.nio.ByteBuffer pcm=MemoryUtil.memAlloc(length); int source=0,buffer=0;
        try {
            pcm.put(wav,offset,length).flip(); source=AL10.alGenSources(); buffer=AL10.alGenBuffers();
            if(source==0 || buffer==0) throw new IOException("OpenAL unavailable");
            AL10.alBufferData(buffer,channels==1?AL10.AL_FORMAT_MONO16:AL10.AL_FORMAT_STEREO16,pcm,rate);
            AL10.alSourcei(source,AL10.AL_BUFFER,buffer); AL10.alSourcei(source,AL10.AL_SOURCE_RELATIVE,AL10.AL_TRUE); AL10.alSourcePlay(source);
            if(AL10.alGetError()!=AL10.AL_NO_ERROR) throw new IOException("OpenAL playback failed");
            while(AL10.alGetSourcei(source,AL10.AL_SOURCE_STATE)==AL10.AL_PLAYING && NebulaAi.isEnabled() && session==NebulaAi.sessionId()) {
                if (subtitleSession == session && !subtitle.isEmpty())
                    subtitleUntil = Math.max(subtitleUntil, System.currentTimeMillis() + 2500L);
                Thread.sleep(50);
            }
        } finally {
            if(source!=0) { AL10.alSourceStop(source); AL10.alSourcei(source,AL10.AL_BUFFER,0); AL10.alDeleteSources(source); }
            if(buffer!=0) AL10.alDeleteBuffers(buffer); MemoryUtil.memFree(pcm);
        }
    }
    public static void speak(String text) {
        if(!speechReady() || !NebulaAi.isEnabled() || SPEECH.isShutdown()) return;
        long session=NebulaAi.sessionId();
        speechJobs.incrementAndGet();
        try { SPEECH.execute(() -> {
            try {
                if(!NebulaAi.isEnabled() || session!=NebulaAi.sessionId()) return;
                speaking=true; state=VoiceState.SPEAKING;
                JsonObject o=new JsonObject();
                if(fish()) { o.addProperty("text",text); o.addProperty("format","wav"); if(fishVoice.isBlank()) throw new IOException("Fish voice ID missing"); o.addProperty("reference_id",fishVoice); }
                else { o.addProperty("model",tts); o.addProperty("voice",voice); o.addProperty("input",text); o.addProperty("response_format","wav"); }
                String endpoint=ttsBase.isBlank()?base:ttsBase,auth=ttsKey.isBlank()?key:ttsKey;
                HttpRequest.Builder req=HttpRequest.newBuilder(URI.create(endpoint+(fish()?"/tts":"/audio/speech")));
                if(fish()) req.header("model",tts);
                long start=latencyStart();
                HttpResponse<byte[]> r=HTTP.send(req.timeout(Duration.ofSeconds(45)).header("Authorization","Bearer "+auth).header("Content-Type","application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(o))).build(),HttpResponse.BodyHandlers.ofByteArray());
                recordLatency("TTS",start); if(r.statusCode()/100!=2) throw new IOException("Speech output HTTP "+r.statusCode());
                playWave(r.body(),session);
            } catch(Exception e) { lastError="output: "+e.getClass().getSimpleName(); state=VoiceState.ERROR; NebulaClient.LOGGER.warn("Voice output unavailable",e); }
            finally { speaking=false; if(state!=VoiceState.ERROR) state=VoiceState.OFF; speechJobs.decrementAndGet(); }
        }); } catch(RejectedExecutionException e) { speechJobs.decrementAndGet(); }
    }
}
