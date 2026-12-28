package dev.nebula.client.ai;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Comparator;

/** Local, read-only visual context for explicit player requests. */
public final class NebulaVision {
    private NebulaVision() {}
    public static String handle(String input) {
        if (input == null) return null;
        String q = input.toLowerCase(Locale.ROOT).trim();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return null;
        if (q.matches(".*(entity sekitar|entitas sekitar|mob sekitar|monster sekitar|ada apa di sekitar|siapa di sekitar|nearby entities|nearby mobs).*")) {
            var player = mc.player;
            boolean hostileOnly = q.contains("monster");
            var nearby = mc.level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(12),
                e -> e != player && e.isAlive() && (!hostileOnly || e instanceof net.minecraft.world.entity.monster.Monster));
            nearby.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));
            if (nearby.isEmpty()) return "Tidak ada entity yang cocok dalam radius sekitar 12 blok.";
            ArrayList<String> results = new ArrayList<>();
            for (int i = 0; i < Math.min(5, nearby.size()); i++) {
                var e = nearby.get(i);
                results.add(e.getName().getString() + " sekitar " + Math.round(e.distanceTo(player)) + " blok");
            }
            return "Terdeteksi " + nearby.size() + " entity: " + String.join(", ", results) + ".";
        }
        if (q.matches(".*(apa yang gua lihat|apa yang aku lihat|apa yang saya lihat|analisis yang dilihat|what am i looking at|jelaskan yang dilihat).*")) {
            if (mc.hitResult instanceof EntityHitResult hit) {
                var e = hit.getEntity();
                String detail = e instanceof LivingEntity living ? ", HP " + Math.round(living.getHealth()) : "";
                return "Kamu melihat " + e.getName().getString() + detail + ".";
            }
            if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                var pos = hit.getBlockPos();
                var state = mc.level.getBlockState(pos);
                return "Kamu melihat " + state.getBlock().getName().getString() + " pada " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ".";
            }
            return "Kamu sedang melihat udara.";
        }
        return null;
    }
}
