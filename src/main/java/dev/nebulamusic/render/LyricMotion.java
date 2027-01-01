package dev.nebulamusicmusic.render;

/**
 * Gerak kata/huruf untuk tiap style lirik, dipakai renderer dan pratinjau di menu.
 * dx/dy dalam satuan tinggi huruf (dy positif = ke bawah), rot dalam derajat.
 */
public final class LyricMotion {
   public float dx;
   public float dy;
   public float rot;
   public float sx = 1.0F;
   public float sy = 1.0F;

   private static final float[][] COLLAGE_FROM = {{-4.0F, 0.0F}, {0.0F, -3.5F}, {4.0F, 0.0F}, {0.0F, 3.5F}};

   private LyricMotion reset() {
      this.dx = this.dy = this.rot = 0.0F;
      this.sx = this.sy = 1.0F;
      return this;
   }

   public static float clamp01(float v) {
      return v < 0.0F ? 0.0F : v > 1.0F ? 1.0F : v;
   }

   public static float outCubic(float v) {
      float u = 1.0F - clamp01(v);
      return 1.0F - u * u * u;
   }

   public static float inOut(float v) {
      float t = clamp01(v);
      if (t < 0.5F) {
         return 4.0F * t * t * t;
      }

      float u = -2.0F * t + 2.0F;
      return 1.0F - u * u * u / 2.0F;
   }

   public static float backOut(float v) {
      float u = clamp01(v) - 1.0F;
      return 1.0F + 2.4F * u * u * u + 1.4F * u * u;
   }

   /** Collage Pop: tiap kata terbang dari sisi berbeda sambil berputar, lalu melayang. */
   public LyricMotion collage(int index, float age, float seconds) {
      reset();
      int i = Math.floorMod(index, 4);
      float g = outCubic(age / 0.46F);
      this.dx = COLLAGE_FROM[i][0] * (1.0F - g);
      this.dy = COLLAGE_FROM[i][1] * (1.0F - g) + (float)Math.sin(seconds * 2.6F + index * 1.7F) * 0.09F * g;
      this.rot = (1.0F - g) * (i % 2 == 1 ? 50.0F : -50.0F);
      return this;
   }

   /** Sticker Pulse: stiker jatuh, menempel, lalu bergoyang kenyal. */
   public LyricMotion sticker(float age) {
      reset();
      float a = Math.max(0.0F, age) / 0.34F;
      if (a < 0.45F) {
         float g = a / 0.45F;
         this.sx = this.sy = 2.1F - 1.1F * g * g;
         this.dy = -(1.0F - g * g) * 1.4F;
         this.rot = (1.0F - g) * -18.0F;
      } else {
         float h = (a - 0.45F) * 0.62F;
         float wobble = h >= 1.0F ? 0.0F : (float)(Math.exp(-h * 4.4F) * Math.sin(h * 24.0F)) * (1.0F - h);
         this.sx = 1.0F + wobble * 0.34F;
         this.sy = 1.0F - wobble * 0.34F;
         this.rot = wobble * 10.0F;
      }

      return this;
   }

   /** Sparkle Drift: huruf masuk melengkung dari kiri lalu terus bergelombang. */
   public LyricMotion sparkle(int index, float age, float seconds) {
      reset();
      float g = outCubic(age / 0.46F);
      this.dx = -(1.0F - g) * 3.4F;
      this.dy = (float)Math.sin((1.0F - g) * 5.0F) * 1.1F + (float)Math.sin(seconds * 4.2F - index * 0.45F) * 0.13F * g;
      return this;
   }

   /** Floating: kata naik dari bawah dengan sedikit miring. */
   public LyricMotion floating(int index, float age) {
      reset();
      float g = outCubic(age / 0.5F);
      this.dy = (1.0F - g) * 1.25F;
      this.rot = (1.0F - g) * (index % 2 == 0 ? -11.0F : 11.0F);
      this.sx = this.sy = 0.86F + 0.14F * backOut(age / 0.5F);
      return this;
   }

   /** Kinetic: 0..1, seberapa "aktif" sebuah kata, halus saat masuk maupun keluar. */
   public static float kineticBoost(long now, long revealMs, long endMs) {
      if (now < revealMs) {
         return 0.0F;
      }

      return backOut((now - revealMs) / 240.0F) * (1.0F - inOut((now - endMs) / 280.0F));
   }

   /** World 3D: sudut "pintu" (radian) saat kata berayun masuk, plus goyangan pelan. */
   public static float doorAngle(int index, float age, float seconds) {
      float g = inOut(age / 0.5F);
      return (1.0F - g) * 1.5F + (float)Math.sin(seconds * 1.6F + index * 0.8F) * 0.16F * g;
   }
}
