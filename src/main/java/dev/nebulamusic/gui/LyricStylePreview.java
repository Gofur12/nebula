package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.render.LyricMotion;
import dev.nebulamusicmusic.util.Col;
import net.minecraft.class_332;
import org.joml.Matrix3x2fStack;

/** Contoh animasi style lirik terpilih di menu, memakai gerak yang sama dengan di dalam game. */
final class LyricStylePreview {
   static final float HEIGHT = 84.0F;
   private static final String[] WORDS = {"malam", "ini", "kita", "terbang"};
   private static final int[] COLORS = {0xFFFFFF, 0xFFB7D5, 0x9EE4FF, 0xFFD98E};
   private static final LyricMotion MOTION = new LyricMotion();
   private static final long LOOP_MS = 3600L;
   private static final long STEP_MS = 520L;

   private LyricStylePreview() {
   }

   /** style: urutan sama dengan tombol pilihan (floating, 3d, kinetic, collage, sticker, sparkle). */
   static void draw(class_332 g, float x, float y, float w, int style, float alpha) {
      Gfx.round(g, x, y, w, HEIGHT, 6.0F, Col.alpha(0xFF141020, alpha));
      long now = System.currentTimeMillis() % LOOP_MS;
      float seconds = (System.currentTimeMillis() % 600000L) / 1000.0F;
      float fade = alpha * (1.0F - LyricMotion.clamp01((now - (LOOP_MS - 380L)) / 380.0F));
      float size = Math.min(13.0F, w / 20.0F);
      float[] widths = new float[WORDS.length];
      float total = 0.0F;

      for (int i = 0; i < WORDS.length; i++) {
         widths[i] = Gfx.textWidth(WORDS[i], Ui.FB, size);
         total += widths[i] + size * 0.55F;
      }

      float cx = x + w * 0.5F;
      float cy = y + HEIGHT * 0.5F;
      float left = cx - (total - size * 0.55F) * 0.5F;
      int letters = 0;

      for (int i = 0; i < WORDS.length; i++) {
         long reveal = 150L + i * STEP_MS;
         float age = (now - reveal) / 1000.0F;
         float px = left + widths[i] * 0.5F;
         left += widths[i] + size * 0.55F;
         if (style == 5) {
            float lx = px - widths[i] * 0.5F;

            for (int c = 0; c < WORDS[i].length(); c++, letters++) {
               String ch = WORDS[i].substring(c, c + 1);
               float cw = Gfx.textWidth(ch, Ui.FB, size);
               float a = (now - 150L - letters * 75L) / 1000.0F;
               if (a >= 0.0F) {
                  MOTION.sparkle(letters, a, seconds);
                  word(g, ch, lx + cw * 0.5F + MOTION.dx * size, cy + MOTION.dy * size, 0.0F, 1.0F, 1.0F, size, 0xFFFFFF,
                        fade * LyricMotion.clamp01(a / 0.115F));
               }

               lx += cw;
            }

            continue;
         }

         if (age < 0.0F) {
            continue;
         }

         float a = fade * LyricMotion.clamp01(age / 0.14F);
         switch (style) {
            case 0 -> {
               // satu kata besar, kata lama mundur jadi jejak
               float gone = LyricMotion.inOut((age - STEP_MS / 1000.0F) / 0.5F);
               if (i == WORDS.length - 1) {
                  gone = 0.0F;
               }

               MOTION.floating(i, age);
               float big = size * 2.0F * MOTION.sx * (1.0F - 0.5F * gone);
               word(g, WORDS[i], cx + (i % 2 == 0 ? -1 : 1) * w * 0.24F * gone, cy + MOTION.dy * size * 2.0F - gone * 24.0F,
                     MOTION.rot, 1.0F, 1.0F, big, gone > 0.0F ? 0x9DDCFC : 0xFFFFFF, a * (1.0F - 0.65F * gone));
            }
            case 1 -> {
               float turn = (float)Math.cos(LyricMotion.doorAngle(i, age, seconds));
               float wx = i == 0 ? cx : cx + (i - 2) * w * 0.25F;
               float wy = i == 0 ? cy - 14.0F : cy + 18.0F;
               float s = i == 0 ? size * 2.2F : size * 1.05F;
               word(g, WORDS[i], wx + 2.0F * turn, wy + 2.0F, 0.0F, turn, 1.0F, s, 0x1D6B96, a);
               word(g, WORDS[i], wx, wy, 0.0F, turn, 1.0F, s, 0xD8F3FF, a);
            }
            case 2 -> {
               float t = now / 1000.0F;
               float boost = LyricMotion.kineticBoost(now, reveal, reveal + STEP_MS);
               float push = 0.0F;

               for (int o = 0; o < WORDS.length; o++) {
                  if (o != i) {
                     float other = widths[o] * 0.25F * LyricMotion.kineticBoost(now, 150L + o * STEP_MS, 150L + (o + 1) * STEP_MS);
                     push += o < i ? other : -other;
                  }
               }

               float enter = 1.0F - LyricMotion.outCubic((t - i * 0.05F) / 0.32F);
               word(g, WORDS[i], px + push, cy + enter * 18.0F, 0.0F, 1.0F, 1.0F, size * (1.0F + 0.5F * boost),
                     boost > 0.1F ? 0xFFFFFF : 0xB4C6FC, a);
            }
            case 3 -> {
               MOTION.collage(i, age, seconds);
               float s = size * (i % 2 == 0 ? 1.9F : 1.25F);
               float wx = cx + (i % 2 == 0 ? -1 : 1) * w * 0.17F;
               float wy = cy + (i < 2 ? -15.0F : 17.0F);
               float mx = wx + MOTION.dx * s;
               float my = wy + MOTION.dy * s;
               word(g, WORDS[i].toUpperCase(), mx + 2.0F, my + 2.0F, MOTION.rot, 1.0F, 1.0F, s, 0x1E1826, a);
               word(g, WORDS[i].toUpperCase(), mx, my, MOTION.rot, 1.0F, 1.0F, s, COLORS[i], a);
            }
            default -> {
               MOTION.sticker(age);
               float s = size * 1.45F;
               float wx = cx + (i % 2 == 0 ? -1 : 1) * w * 0.17F;
               float wy = cy + (i < 2 ? -15.0F : 17.0F) + MOTION.dy * s;

               for (int o = 0; o < 4; o++) {
                  word(g, WORDS[i], wx + (o < 2 ? (o * 2 - 1) * 1.6F : 0.0F), wy + (o >= 2 ? (o * 2 - 5) * 1.6F : 0.0F),
                        MOTION.rot, MOTION.sx, MOTION.sy, s, 0x101016, a);
               }

               word(g, WORDS[i], wx, wy, MOTION.rot, MOTION.sx, MOTION.sy, s, 0xFFFFFF, a);
            }
         }
      }
   }

   private static void word(class_332 g, String text, float cx, float cy, float rot, float sx, float sy, float size, int rgb, float alpha) {
      if (alpha < 0.03F) {
         return;
      }

      Matrix3x2fStack pose = g.method_51448();
      pose.pushMatrix();
      pose.translate(cx, cy);
      pose.rotate((float)Math.toRadians(rot));
      pose.scale(Math.max(0.03F, sx), Math.max(0.03F, sy));
      Gfx.textCentered(g, text, Ui.FB, 0.0F, -size * 0.5F, size, Col.alpha(0xFF000000 | rgb, Math.min(1.0F, alpha)));
      pose.popMatrix();
   }
}
