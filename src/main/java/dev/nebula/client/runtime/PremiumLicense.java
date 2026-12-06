package dev.nebula.client.runtime;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/** Cloudflare-backed Premium entitlement; the server is authoritative. */
public final class PremiumLicense {
    private static final String BASE_URL="https://zoynebulav1.zoyynebula.workers.dev";
    private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private static final AtomicBoolean IN_FLIGHT=new AtomicBoolean(false);
    private static volatile boolean active;
    private static volatile String status="Not activated";
    private static volatile long lastAttemptAt;
    private PremiumLicense(){}
    public static void initialize(){
        NebulaConfig cfg=NebulaConfig.get();
        if(cfg.premiumDeviceId==null||cfg.premiumDeviceId.isBlank()){
            cfg.premiumDeviceId=UUID.randomUUID().toString().replace("-","");
            NebulaConfig.save();
        }
        if(cfg.premiumLicenseId!=null&&!cfg.premiumLicenseId.isBlank()){status="Checking license...";validateNow();}
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            NebulaConfig c=NebulaConfig.get();
            if(c.premiumLicenseId!=null&&!c.premiumLicenseId.isBlank()
                    &&System.currentTimeMillis()-lastAttemptAt>5*60_000L)validateNow();
        });
    }
    public static boolean isActive(){return active;}
    public static String status(){return status;}
    public static long expiresAt(){return NebulaConfig.get().premiumExpiresAt;}
    public static boolean requiresPremium(String id){
        return "god_mode".equals(id)||"auto_farm".equals(id)||"bowaimbot".equals(id)||"aimassist".equals(id);
    }
    public static void activate(String rawKey){
        String key=rawKey==null?"":rawKey.trim().toUpperCase(java.util.Locale.ROOT);
        if(!key.matches("ZN-[A-Z2-9]{4}(?:-[A-Z2-9]{4}){3}")){status="Invalid key format";active=false;return;}
        if(!IN_FLIGHT.compareAndSet(false,true))return;
        status="Activating...";active=false;
        JsonObject body=new JsonObject();body.addProperty("key",key);body.addProperty("deviceId",NebulaConfig.get().premiumDeviceId);
        send("/api/activate",body,true);
    }
    public static void validateNow(){
        NebulaConfig c=NebulaConfig.get();
        if(c.premiumLicenseId==null||c.premiumLicenseId.isBlank()||c.premiumDeviceId==null||c.premiumDeviceId.isBlank()){
            active=false;status="Not activated";return;
        }
        if(!IN_FLIGHT.compareAndSet(false,true))return;
        status="Checking license...";
        JsonObject body=new JsonObject();body.addProperty("licenseId",c.premiumLicenseId);body.addProperty("deviceId",c.premiumDeviceId);
        send("/api/validate",body,false);
    }
    private static void send(String path,JsonObject body,boolean activation){
        lastAttemptAt=System.currentTimeMillis();
        HttpRequest req=HttpRequest.newBuilder(URI.create(BASE_URL+path)).timeout(Duration.ofSeconds(15))
                .header("Content-Type","application/json").header("Accept","application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(),StandardCharsets.UTF_8)).build();
        HTTP.sendAsync(req,HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).whenComplete((res,failure)->{
            try{
                if(failure!=null){active=false;status="Connection error";NebulaClient.LOGGER.warn("Nebula Premium license request failed",failure);return;}
                JsonObject json;
                try{json=JsonParser.parseString(res.body()).getAsJsonObject();}
                catch(Exception ex){active=false;status="Invalid server response";NebulaClient.LOGGER.warn("Nebula Premium server returned invalid JSON");return;}
                boolean ok=json.has("ok")&&json.get("ok").getAsBoolean();
                String state=json.has("status")&&!json.get("status").isJsonNull()?json.get("status").getAsString():"";
                if(res.statusCode()>=200&&res.statusCode()<300&&ok&&"ACTIVE".equalsIgnoreCase(state)){
                    NebulaConfig c=NebulaConfig.get();
                    if(activation&&json.has("licenseId"))c.premiumLicenseId=json.get("licenseId").getAsString();
                    if(json.has("expiresAt"))c.premiumExpiresAt=json.get("expiresAt").getAsLong();
                    NebulaConfig.save();active=true;status="ACTIVE";
                }else{
                    active=false;String error=json.has("error")&&!json.get("error").isJsonNull()?json.get("error").getAsString():state;
                    status=error==null||error.isBlank()?"License validation failed ("+res.statusCode()+")":error;
                }
            }finally{IN_FLIGHT.set(false);}
        });
    }
}