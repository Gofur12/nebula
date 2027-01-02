package dev.nebula.client.cosmetic;

import com.google.gson.*;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.PremiumLicense;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Multiplayer presence. Only IDs are shared; model assets must exist on both clients. */
public final class CosmeticPresence {
    private static final String BASE="https://nebula-cosmetics.zoyynebula.workers.dev";
    private static final HttpClient HTTP=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private static final AtomicBoolean BUSY=new AtomicBoolean();
    private static volatile Map<UUID,List<Remote>> remote=Map.of();
    private static String session="";
    private static long next;
    private CosmeticPresence(){}
    public static void initialize(){ClientTickEvents.END_CLIENT_TICK.register(CosmeticPresence::tick);}
    public record Remote(String id, CosmeticTransform transform) {}
    public static List<Remote> entries(UUID id){return remote.getOrDefault(id,List.of());}
    private static String hash(String s){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));}
        catch(Exception e){throw new IllegalStateException(e);}
    }
    private static String hashedIp="",hashedAddress="";
    private static void tick(Minecraft mc){
        var cfg=NebulaConfig.get();
        var server=mc.getCurrentServer();
        if(mc.player==null||mc.level==null||server==null||!PremiumLicense.isActive()||!cfg.cosmeticsEnabled){
            if(!session.isEmpty()){session="";remote=Map.of();}return;
        }
        if(!server.ip.equals(hashedIp)){hashedIp=server.ip;hashedAddress=hash(server.ip.trim().toLowerCase(Locale.ROOT));}
        String address=hashedAddress;
        UUID self=mc.player.getUUID();
        String current=address+":"+self+":"+cfg.premiumLicenseId;
        if(!current.equals(session)){session=current;remote=Map.of();next=0;}
        long now=System.currentTimeMillis();
        if(now<next||!BUSY.compareAndSet(false,true))return;
        next=now+15000;
        JsonObject common=new JsonObject();
        common.addProperty("licenseId",cfg.premiumLicenseId);
        common.addProperty("deviceId",cfg.premiumDeviceId);
        common.addProperty("uuid",self.toString());
        common.addProperty("server",address);
        JsonArray cosmetics=new JsonArray();
        for(var cat:CosmeticCategory.values()){
            var m=CosmeticManager.enabledModel(cat);
            if(m!=null){JsonObject item=new JsonObject();item.addProperty("id",m.id());item.add("transform",new Gson().toJsonTree(CosmeticManager.transformOf(m.id())));cosmetics.add(item);}
        }
        JsonArray uuids=new JsonArray();
        for(var p:mc.level.players())if(!p.getUUID().equals(self)&&uuids.size()<100)uuids.add(p.getUUID().toString());
        JsonObject publish=common.deepCopy();publish.add("cosmetics",cosmetics);
        JsonObject query=common.deepCopy();query.add("uuids",uuids);
        post("/api/cosmetics/publish",publish).thenCompose(ok->post("/api/cosmetics/query",query))
            .whenComplete((json,error)->{
                try{
                    if(error!=null||json==null||!json.has("players"))return;
                    Map<UUID,List<Remote>> result=new HashMap<>();
                    for(JsonElement el:json.getAsJsonArray("players")){
                        try{
                            JsonObject p=el.getAsJsonObject();UUID id=UUID.fromString(p.get("uuid").getAsString());
                            List<Remote> ids=new ArrayList<>();
                            for(JsonElement item:p.getAsJsonArray("cosmetics")){
                                JsonObject obj=item.getAsJsonObject();
                                String name=obj.get("id").getAsString();
                                CosmeticTransform t=obj.has("transform")?new Gson().fromJson(obj.get("transform"),CosmeticTransform.class):null;
                                if(t!=null)t.sanitize(1f);
                                ids.add(new Remote(name,t));
                            }
                            result.put(id,List.copyOf(ids));
                        }catch(RuntimeException ignored){}
                    }
                    mc.execute(()->{if(current.equals(session))remote=Map.copyOf(result);});
                }finally{BUSY.set(false);}
            });
    }
    private static java.util.concurrent.CompletableFuture<JsonObject> post(String path,JsonObject data){
        var req=HttpRequest.newBuilder(URI.create(BASE+path)).timeout(Duration.ofSeconds(10))
            .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(data.toString())).build();
        return HTTP.sendAsync(req,HttpResponse.BodyHandlers.ofString()).thenApply(r->{
            if(r.statusCode()!=200)throw new IllegalStateException("Cosmetic sync: "+r.statusCode());
            return JsonParser.parseString(r.body()).getAsJsonObject();
        });
    }
}
