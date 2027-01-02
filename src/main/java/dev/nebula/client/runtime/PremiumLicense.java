package dev.nebula.client.runtime;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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
    private static Path licensePath(){return FabricLoader.getInstance().getConfigDir().resolve("nebula").resolve("premium-license.json");}
    /** Keep entitlement identifiers outside the general settings/profile file so JAR updates and resets do not overwrite them. */
    private static synchronized void loadPersistentLicense(){
        NebulaConfig cfg=NebulaConfig.get();
        Path file=licensePath();
        String configLicense=cfg.premiumLicenseId==null?"":cfg.premiumLicenseId.trim();
        String configDevice=cfg.premiumDeviceId==null?"":cfg.premiumDeviceId.trim();
        long configExpiry=cfg.premiumExpiresAt;
        long configUpdated=cfg.premiumUpdatedAt;
        if(Files.isRegularFile(file)){
            try(var reader=Files.newBufferedReader(file,StandardCharsets.UTF_8)){
                JsonObject saved=JsonParser.parseReader(reader).getAsJsonObject();
                String savedLicense=saved.has("licenseId")&&!saved.get("licenseId").isJsonNull()?saved.get("licenseId").getAsString().trim():"";
                String savedDevice=saved.has("deviceId")&&!saved.get("deviceId").isJsonNull()?saved.get("deviceId").getAsString().trim():"";
                long savedExpiry=saved.has("expiresAt")&&!saved.get("expiresAt").isJsonNull()?saved.get("expiresAt").getAsLong():0L;
                long savedUpdated=saved.has("updatedAt")&&!saved.get("updatedAt").isJsonNull()?saved.get("updatedAt").getAsLong():0L;
                // Prefer the newest committed store; legacy sidecars without timestamps never
                // override populated values in the established config.
                boolean backupIsNewer=savedUpdated>0L&&savedUpdated>configUpdated;
                cfg.premiumLicenseId=backupIsNewer&&!savedLicense.isBlank()?savedLicense:(!configLicense.isBlank()?configLicense:savedLicense);
                cfg.premiumDeviceId=backupIsNewer&&!savedDevice.isBlank()?savedDevice:(!configDevice.isBlank()?configDevice:savedDevice);
                cfg.premiumExpiresAt=backupIsNewer?savedExpiry:(configExpiry>0L?configExpiry:savedExpiry);
                cfg.premiumUpdatedAt=Math.max(configUpdated,savedUpdated);
            }catch(Exception ex){
                NebulaClient.LOGGER.warn("Could not read Nebula Premium backup; preserving legacy config values",ex);
                cfg.premiumLicenseId=configLicense;
                cfg.premiumDeviceId=configDevice;
                cfg.premiumExpiresAt=configExpiry;
                cfg.premiumUpdatedAt=configUpdated;
            }
        }
        // Persist the merged result so both stores stay aligned for every subsequent JAR update.
        if((cfg.premiumLicenseId!=null&&!cfg.premiumLicenseId.isBlank())||(cfg.premiumDeviceId!=null&&!cfg.premiumDeviceId.isBlank())) savePersistentLicense();
    }
    private static synchronized void savePersistentLicense(){
        NebulaConfig cfg=NebulaConfig.get();
        Path file=licensePath();
        try{
            if(cfg.premiumUpdatedAt<=0L)cfg.premiumUpdatedAt=System.currentTimeMillis();
            NebulaConfig.save();
            Files.createDirectories(file.getParent());
            JsonObject saved=new JsonObject();
            saved.addProperty("licenseId",cfg.premiumLicenseId==null?"":cfg.premiumLicenseId);
            saved.addProperty("deviceId",cfg.premiumDeviceId==null?"":cfg.premiumDeviceId);
            saved.addProperty("expiresAt",cfg.premiumExpiresAt);
            saved.addProperty("updatedAt",cfg.premiumUpdatedAt);
            Path tmp=file.resolveSibling(file.getFileName()+".tmp");
            Files.writeString(tmp,saved.toString(),StandardCharsets.UTF_8);
            try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(java.nio.file.AtomicMoveNotSupportedException ignored){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
        }catch(IOException ex){NebulaClient.LOGGER.warn("Could not persist Nebula Premium license data",ex);}
    }
    private PremiumLicense(){}
    public static void initialize(){
        // Restore the per-installation backup before generating any new device identity.
        loadPersistentLicense();
        NebulaConfig cfg=NebulaConfig.get();
        if(cfg.premiumDeviceId==null||cfg.premiumDeviceId.isBlank()){
            cfg.premiumDeviceId=UUID.randomUUID().toString().replace("-","");
            NebulaConfig.save();
            savePersistentLicense();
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
        return id != null && switch (id) {
            case "god_mode", "auto_farm", "auto_mining", "trigger_bot", "bowaimbot", "aimassist",
                 "nebula_status_bars",
                 "health_hud",
                 "absorption_hud",
                 "armor_hud",
                 "hunger_hud",
                 "saturation_display",
                 "experience_hud",
                 "level_display",
                 "coordinates",
                 "biome_display",
                 "dimension_display",
                 "facing_direction",
                 "player_speed",
                 "ping_display",
                 "fps_display",
                 "playtime_display",
                 "player_information_hud",
                 "inventory_status",
                 "totem_counter",
                 "golden_apple_counter",
                 "potion_counter",
                 "selected_item_display" -> true;
            default -> false;
        };
    }
    public static void activate(String rawKey){
        String key=rawKey==null?"":rawKey.trim().toUpperCase(java.util.Locale.ROOT);
        if(!key.matches("ZN-[A-Z2-9]{4}(?:-[A-Z2-9]{4}){3}")){status="Invalid key format";return;}
        if(!IN_FLIGHT.compareAndSet(false,true))return;
        status="Activating...";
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
        try{
            HTTP.sendAsync(req,HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).whenComplete((res,failure)->{
                try{
                    // A transport failure is not proof that the server revoked an entitlement.
                    // Retain the last server-confirmed state and retry on the normal validation cycle.
                    if(failure!=null){
                        status="Connection error — retrying";
                        NebulaClient.LOGGER.warn("Nebula Premium license request failed",failure);
                        return;
                    }
                    if(res.statusCode()==429||res.statusCode()>=500){
                        status="License server temporarily unavailable";
                        return;
                    }
                    JsonObject json;
                    try{json=JsonParser.parseString(res.body()).getAsJsonObject();}
                    catch(Exception ex){
                        status="Invalid server response — retrying";
                        NebulaClient.LOGGER.warn("Nebula Premium server returned invalid JSON");
                        return;
                    }
                    boolean ok=json.has("ok")&&!json.get("ok").isJsonNull()&&json.get("ok").getAsBoolean();
                    String state=json.has("status")&&!json.get("status").isJsonNull()?json.get("status").getAsString():"";
                    if(res.statusCode()>=200&&res.statusCode()<300&&ok&&"ACTIVE".equalsIgnoreCase(state)){
                        NebulaConfig c=NebulaConfig.get();
                        String returnedId=json.has("licenseId")&&!json.get("licenseId").isJsonNull()
                                ?json.get("licenseId").getAsString().trim():"";
                        if(returnedId.isBlank()){
                            status="Server response missing License ID — retrying";
                            return;
                        }
                        if(!activation&&!returnedId.equals(c.premiumLicenseId)){
                            active=false;
                            status="License identity mismatch";
                            NebulaClient.LOGGER.error("Nebula Premium server returned a different License ID for this installation");
                            return;
                        }
                        if(activation)c.premiumLicenseId=returnedId;
                        if(json.has("expiresAt")&&!json.get("expiresAt").isJsonNull())c.premiumExpiresAt=json.get("expiresAt").getAsLong();
                        c.premiumUpdatedAt=System.currentTimeMillis();
                        NebulaConfig.save();savePersistentLicense();active=true;status="ACTIVE";
                    }else{
                        String error=json.has("error")&&!json.get("error").isJsonNull()?json.get("error").getAsString():state;
                        // Only explicit entitlement decisions from the authority revoke the cached
                        // active state. Generic client/server errors remain retryable.
                        boolean definitive="REVOKED".equalsIgnoreCase(state)
                                ||"EXPIRED".equalsIgnoreCase(state)
                                ||"DEVICE_MISMATCH".equalsIgnoreCase(state)
                                ||"INVALID".equalsIgnoreCase(state)
                                ||"REVOKED".equalsIgnoreCase(error)
                                ||"EXPIRED".equalsIgnoreCase(error)
                                ||"DEVICE_MISMATCH".equalsIgnoreCase(error);
                        if(definitive)active=false;
                        status=error==null||error.isBlank()?"License validation failed ("+res.statusCode()+")":error;
                    }
                }finally{IN_FLIGHT.set(false);}
            });
        }catch(Exception ex){
            IN_FLIGHT.set(false);
            status="Connection error — retrying";
            NebulaClient.LOGGER.warn("Could not start Nebula Premium license request",ex);
        }
    }
}