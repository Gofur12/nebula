package dev.nebula.client.visual.cosmetic;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Local cosmetic movement trail. This is a client visual and never sends gameplay packets. */
public final class CosmeticTrail {
    private static int ticks;

    private CosmeticTrail() {}

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) return;
        NebulaConfig config = NebulaConfig.get();
        if (!config.cosmeticTrailEnabled || client.player.isSpectator()
                || client.player.getDeltaMovement().horizontalDistanceSqr() < 0.0025) return;
        if (++ticks % 3 != 0) return;

        Player player = client.player;
        Vec3 origin = player.position().add(0, 0.08, 0);
        double yaw = Math.toRadians(player.getYRot());
        double forwardX = -Math.sin(yaw), forwardZ = Math.cos(yaw);
        double sideX = Math.cos(yaw), sideZ = Math.sin(yaw);
        List<double[]> points = points(config.cosmeticTrailShape, config.cosmeticTrailCustom, ticks);
        for (double[] point : points) {
            double side = point[0] * 0.42;
            double up = point[1] * 0.55;
            double back = point.length > 2 ? point[2] * 0.35 : 0.0;
            double x = origin.x + sideX * side - forwardX * back;
            double y = origin.y + up;
            double z = origin.z + sideZ * side - forwardZ * back;
            int color = color(config.cosmeticTrailColorMode, config.cosmeticTrailColor, ticks, points.indexOf(point));
            float red = ((color >> 16) & 0xFF) / 255.0f;
            float green = ((color >> 8) & 0xFF) / 255.0f;
            float blue = (color & 0xFF) / 255.0f;
            client.level.addParticle(new DustParticleOptions(color, 1.0f),
                    x, y, z, 0, 0.012, 0);
        }
    }

    private static int color(String mode, int custom, int tick, int index) {
        String selected = mode == null ? "NEBULA" : mode;
        if ("CUSTOM".equals(selected)) return custom & 0xFFFFFF;
        if ("RGB".equals(selected)) {
            float hue = (tick * 0.012f + index * 0.035f) % 1.0f;
            return net.minecraft.util.Mth.hsvToRgb(hue, 0.9f, 1.0f) & 0xFFFFFF;
        }
        if ("RAINBOW".equals(selected)) {
            float hue = (index / 24.0f + tick * 0.004f) % 1.0f;
            return net.minecraft.util.Mth.hsvToRgb(hue, 1.0f, 1.0f) & 0xFFFFFF;
        }
        int[] palette = {0x8B5CF6, 0x3B82F6, 0x22D3EE, 0xEC4899};
        float phase = (tick * 0.006f + index * 0.045f) % palette.length;
        int first = (int) phase;
        float blend = phase - first;
        int a = palette[first], b = palette[(first + 1) % palette.length];
        int r = Math.round(((a >> 16) & 255) * (1 - blend) + ((b >> 16) & 255) * blend);
        int g = Math.round(((a >> 8) & 255) * (1 - blend) + ((b >> 8) & 255) * blend);
        int bl = Math.round((a & 255) * (1 - blend) + (b & 255) * blend);
        return (r << 16) | (g << 8) | bl;
    }

    private static List<double[]> points(String shape, String custom, int tick) {
        List<double[]> result = new ArrayList<>();
        switch (shape == null ? "SPIRAL" : shape) {
            case "RING" -> {
                for (int i = 0; i < 10; i++) {
                    double a = Math.PI * 2 * i / 10.0 + tick * 0.08;
                    result.add(new double[]{Math.cos(a), 0.45 + Math.sin(a) * 0.35, 0});
                }
            }
            case "WINGS" -> {
                for (int i = 0; i < 7; i++) {
                    double f = i / 6.0;
                    result.add(new double[]{-1.0 + f * 0.75, 0.25 + f * 1.0, 0});
                    result.add(new double[]{1.0 - f * 0.75, 0.25 + f * 1.0, 0});
                }
            }
            case "HEART" -> {
                for (int i = 0; i < 12; i++) {
                    double a = Math.PI * 2 * i / 12.0;
                    double x = 16 * Math.pow(Math.sin(a), 3) / 17.0;
                    double y = (13 * Math.cos(a) - 5 * Math.cos(2*a) - 2 * Math.cos(3*a) - Math.cos(4*a)) / 17.0;
                    result.add(new double[]{x, 0.55 + y * 0.55, 0});
                }
            }
            case "CUSTOM" -> {
                if (custom != null) for (String pair : custom.split(";")) {
                    String[] values = pair.trim().split(",");
                    if (values.length < 2) continue;
                    try {
                        double x = Double.parseDouble(values[0].trim());
                        double y = Double.parseDouble(values[1].trim());
                        if (Double.isFinite(x) && Double.isFinite(y)
                                && Math.abs(x) <= 3 && Math.abs(y) <= 3) {
                            result.add(new double[]{x, y, 0});
                        }
                    } catch (NumberFormatException ignored) {}
                    if (result.size() >= 24) break;
                }
                if (result.isEmpty()) result.add(new double[]{0, 0.5, 0});
            }
            default -> {
                for (int i = 0; i < 8; i++) {
                    double a = tick * 0.12 + i * Math.PI / 4.0;
                    result.add(new double[]{Math.cos(a), 0.25 + i * 0.13, 0});
                }
            }
        }
        return result;
    }
}
