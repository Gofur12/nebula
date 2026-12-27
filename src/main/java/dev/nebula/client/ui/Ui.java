package dev.nebula.client.ui;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.sound.NebulaSounds;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.Icons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Immediate-mode UI context used by both layouts. All coordinates are LOGICAL units; the screen
 * applies the scale / translation to the pose stack and converts the mouse into logical units.
 */
public final class Ui {
    public static int TEXT = 0xFFF4EEFF;
    public static int DIM = 0xFFA99BC7;
    public static int ERROR = 0xFFFF6B8B;
    public static int OK = 0xFF7CF2B0;
    public static boolean LIGHT_MODE;

    public GuiGraphics g;
    public Font font;
    public Theme theme;
    public NebulaConfig cfg;
    public boolean glass;
    public boolean inputEnabled = true;

    public double mx, my;
    public boolean mouseDown;
    public long now;
    public float dt;

    private boolean clickPending;
    public boolean clickConsumed;
    private double clickX, clickY;
    private double wheel;
    private double horizontalWheel;
    public String activeId;

    private record ClipRect(int x0, int y0, int x1, int y1) {}
    private final Deque<ClipRect> clipStack = new ArrayDeque<>();

    private final Map<String, Float> anims = new HashMap<>();
    private final Map<String, float[]> springs = new HashMap<>();

    // Adaptive UI quality uses a smoothed frame time and hysteresis so effects
    // do not oscillate between quality levels on isolated slow frames.
    private float smoothedFrameTime;
    private int adaptiveQuality = -1;
    private int configuredQuality = -1;
    private int overBudgetFrames;
    private int recoveryFrames;
    private long lastSliderTick;
    private final Map<String, StringBuilder> texts = new HashMap<>();
    public String focusText;
    private final Map<String, float[]> scrolls = new HashMap<>(); // [offset, target, contentH]
    private String scrollDragId;
    private double scrollDragLastY;
    private int scrollDragHeight;

    // ------------------------------------------------------------------ frame

    public void begin(GuiGraphics graphics, double lx, double ly, long nowMs, float deltaSeconds) {
        this.g = graphics;
        this.font = Minecraft.getInstance().font;
        this.cfg = NebulaConfig.get();
        this.theme = ThemeManager.current();
        boolean lightMode = ThemeManager.LIGHT_ID.equals(this.theme.id());
        LIGHT_MODE = lightMode;
        TEXT = lightMode ? 0xFF171426 : 0xFFF4EEFF;
        DIM = lightMode ? 0xFF625D73 : 0xFFA99BC7;
        ERROR = lightMode ? 0xFFB42345 : 0xFFFF6B8B;
        OK = lightMode ? 0xFF16734A : 0xFF7CF2B0;
        this.glass = cfg.liquidGlass;
        this.mx = lx;
        this.my = ly;
        this.now = nowMs;
        float rawFrameTime = Math.max(0f, deltaSeconds);
        this.dt = Math.min(rawFrameTime, 0.05f);

        if (!cfg.adaptiveUi || cfg.quality <= 0) {
            adaptiveQuality = -1;
            configuredQuality = cfg.quality;
            smoothedFrameTime = rawFrameTime;
            overBudgetFrames = 0;
            recoveryFrames = 0;
            Draw.quality = cfg.quality;
        } else {
            if (configuredQuality != cfg.quality || smoothedFrameTime <= 0f) {
                configuredQuality = cfg.quality;
                smoothedFrameTime = rawFrameTime;
                adaptiveQuality = -1;
                overBudgetFrames = 0;
                recoveryFrames = 0;
            } else {
                // EMA filters single-frame spikes without hiding sustained slowdowns.
                smoothedFrameTime += (rawFrameTime - smoothedFrameTime) * 0.12f;
                float targetFrameTime = 1f / Math.max(30, cfg.targetUiFps);
                if (smoothedFrameTime > targetFrameTime * 1.12f) {
                    overBudgetFrames++;
                    recoveryFrames = 0;
                    if (overBudgetFrames >= 6) adaptiveQuality = Math.max(0, cfg.quality - 1);
                } else if (smoothedFrameTime < targetFrameTime * 0.88f) {
                    recoveryFrames++;
                    overBudgetFrames = 0;
                    if (recoveryFrames >= 36) adaptiveQuality = -1;
                } else {
                    // Hold the current level inside the hysteresis band.
                    overBudgetFrames = 0;
                    recoveryFrames = 0;
                }
            }
            Draw.quality = adaptiveQuality >= 0 ? adaptiveQuality : cfg.quality;
        }
        this.clickConsumed = false;
        if (!mouseDown) activeId = null;
    }

    public void end() {
        clickPending = false;
        wheel = 0;
        horizontalWheel = 0;
    }

    public void press(double lx, double ly) {
        clickPending = true;
        clickX = lx;
        clickY = ly;
        mouseDown = true;
        clickConsumed = false;
        focusText = null; // text fields re-acquire focus when they consume the click
    }

    public void release() {
        mouseDown = false;
        scrollDragId = null;
    }

    /** Updates touch/mouse drag scrolling for the scroll container where the gesture began. */
    public void drag(double logicalX, double logicalY) {
        if (!inputEnabled || !mouseDown || scrollDragId == null) return;
        // A control consumed the initial press (button, slider, text field), so it owns this gesture.
        if (clickConsumed || (activeId != null && !activeId.equals(scrollDragId))) {
            scrollDragId = null;
            return;
        }
        float[] state = scrolls.get(scrollDragId);
        if (state == null) {
            scrollDragId = null;
            return;
        }
        float max = Math.max(0f, state[2] - scrollDragHeight);
        state[1] = Math.max(0f, Math.min(max, state[1] + (float) (scrollDragLastY - logicalY)));
        scrollDragLastY = logicalY;
    }


    public void scroll(double amount) {
        wheel += amount;
    }

    /** Accumulates horizontal wheel / trackpad movement for horizontal controls. */
    public void scrollHorizontal(double amount) {
        horizontalWheel += amount;
    }

    /** Returns and clears horizontal movement when the pointer is inside the rect. */
    public double takeHorizontalWheel(int x, int y, int w, int h) {
        if (horizontalWheel != 0 && hover(x, y, w, h)) {
            double value = horizontalWheel;
            horizontalWheel = 0;
            return value;
        }
        return 0;
    }

    /** Returns and clears the pending wheel amount when the mouse is inside the rect. */
    public double takeWheel(int x, int y, int w, int h) {
        if (wheel != 0 && hover(x, y, w, h)) {
            double v = wheel;
            wheel = 0;
            return v;
        }
        return 0;
    }

    /** Text drawn with a pose scale, horizontally centred on cx. */
    public void textScaled(String s, int cx, int y, float scale, int color) {
        s = tr(s);
        g.pose().pushMatrix();
        g.pose().translate(cx, y);
        g.pose().scale(scale, scale);
        g.drawString(font, FontManager.styled(s), -tw(s) / 2, 0, Draw.col(color), false);
        g.pose().popMatrix();
    }

    public boolean hasUnconsumedClick() {
        return clickPending && !clickConsumed;
    }

    public double clickX() {
        return clickX;
    }

    public double clickY() {
        return clickY;
    }

    public void consumeClick() {
        clickConsumed = true;
    }

    // ------------------------------------------------------------------ hit testing

    private boolean inClip(double x, double y) {
        ClipRect clip = clipStack.peek();
        return clip == null || (x >= clip.x0 && x < clip.x1 && y >= clip.y0 && y < clip.y1);
    }

    public boolean hover(int x, int y, int w, int h) {
        return inputEnabled && mx >= x && mx < x + w && my >= y && my < y + h && inClip(mx, my);
    }

    /** True once if a fresh click landed inside the rect (and was not consumed by something above). */
    public boolean click(int x, int y, int w, int h) {
        boolean hit = rawClick(x, y, w, h);
        if (hit) NebulaSounds.play(NebulaSounds.Kind.CLICK, theme.id());
        return hit;
    }

    /** Click with a press "squish": call {@link #squish} before drawing and this for hit-testing. */
    public boolean tap(String id, int x, int y, int w, int h) {
        boolean hit = click(x, y, w, h);
        if (hit) springSet(id + ":pr", -1f);
        return hit;
    }

    /** Pixels to grow (+) / shrink (-) a pressed element; bounces back with overshoot. */
    public int squish(String id) {
        return Math.round(spring(id + ":pr", 0f, 320f, 11f) * 2.5f);
    }

    /** Same as {@link #click} but silent (the caller plays its own sound). */
    public boolean rawClick(int x, int y, int w, int h) {
        if (!inputEnabled || !clickPending || clickConsumed) return false;
        if (clickX >= x && clickX < x + w && clickY >= y && clickY < y + h && inClip(clickX, clickY)) {
            clickConsumed = true;
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ animation

    public float anim(String id, float target, float speed) {
        Float cur = anims.get(id);
        if (cur == null) cur = target;
        if (!cfg.animations) {
            cur = target;
        } else {
            float k = Math.min(1f, dt * speed * (cfg.animSpeed / 100f));
            cur += (target - cur) * k;
            if (Math.abs(target - cur) < 0.002f) cur = target;
        }
        anims.put(id, cur);
        return cur;
    }

    /** Damped spring (bouncy). Time-based with sub-steps, so it is smooth at any frame rate. */
    public float spring(String id, float target, float k, float c) {
        return spring(id, target, k, c, target);
    }

    public float spring(String id, float target, float k, float c, float initial) {
        float[] s = springs.computeIfAbsent(id, x -> new float[] {initial, 0f});
        if (!cfg.animations) {
            s[0] = target;
            s[1] = 0f;
            return s[0];
        }
        float rem = dt * (cfg.animSpeed / 100f);
        while (rem > 0f) {
            float h = Math.min(rem, 1f / 120f);
            rem -= h;
            s[1] += (k * (target - s[0]) - c * s[1]) * h;
            s[0] += s[1] * h;
        }
        if (Math.abs(target - s[0]) < 0.0008f && Math.abs(s[1]) < 0.01f) {
            s[0] = target;
            s[1] = 0f;
        }
        return s[0];
    }

    public void springSet(String id, float pos) {
        springs.put(id, new float[] {pos, 0f});
    }

    // ------------------------------------------------------------------ text

    public String tr(String value) {
        return LanguageManager.translate(cfg == null ? "en_us" : cfg.language, value);
    }

    private final Map<String, Integer> widthCache = new HashMap<>();
    private String widthCacheFont = "";
    private record WrapKey(String text, int maxWidth, String language, String font) {}
    private final Map<WrapKey, List<String>> wrapCache = new LinkedHashMap<>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<WrapKey, List<String>> eldest) {
            return size() > 512;
        }
    };

    public int tw(String s) {
        s = tr(s);
        String fid = cfg.font;
        if (!fid.equals(widthCacheFont)) {
            widthCache.clear();
            widthCacheFont = fid;
        }
        Integer w = widthCache.get(s);
        if (w == null) {
            if (widthCache.size() > 3000) widthCache.clear();
            w = font.width(FontManager.styled(s));
            widthCache.put(s, w);
        }
        return w;
    }

    public int th() {
        return font.lineHeight;
    }

    public void text(String s, int x, int y, int color) {
        s = tr(s);
        if (s == null || s.isEmpty() || Draw.culled(y, 10)) return;
        g.drawString(font, FontManager.styled(s), x, y, Draw.col(color), false);
    }

    public void textFont(String s, dev.nebula.client.font.NebulaFont f, int x, int y, int color) {
        s = tr(s);
        if (s == null || s.isEmpty() || Draw.culled(y, 10)) return;
        g.drawString(font, FontManager.styled(s, f), x, y, Draw.col(color), false);
    }

    public void textCentered(String s, int cx, int y, int color) {
        text(s, cx - tw(s) / 2, y, color);
    }

    public void textRight(String s, int right, int y, int color) {
        text(s, right - tw(s), y, color);
    }

    public String fit(String s, int maxW) {
        s = tr(s);
        if (s == null || s.isEmpty() || maxW <= 0) return "";
        if (tw(s) <= maxW) return s;
        String ell = "…";
        int end = s.length();
        while (end > 0 && tw(s.substring(0, end) + ell) > maxW) {
            end = s.offsetByCodePoints(end, -1);
        }
        return end == 0 && tw(ell) > maxW ? "" : s.substring(0, end) + ell;
    }

    public List<String> wrap(String s, int maxW) {
        s = tr(s);
        if (s == null || s.isBlank() || maxW <= 0) return List.of();
        WrapKey key = new WrapKey(s, maxW, cfg.language, cfg.font);
        List<String> cached = wrapCache.get(key);
        if (cached != null) return cached;

        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : s.trim().split("\\s+")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (tw(candidate) <= maxW) {
                line.setLength(0);
                line.append(candidate);
                continue;
            }
            if (line.length() > 0) {
                out.add(line.toString());
                line.setLength(0);
            }

            if (tw(word) <= maxW) {
                line.append(word);
                continue;
            }

            // Split long unbroken tokens (URLs, IDs and translated labels) safely.
            int offset = 0;
            while (offset < word.length()) {
                int end = offset;
                int next = offset;
                while (next < word.length()) {
                    int cp = word.codePointAt(next);
                    int after = next + Character.charCount(cp);
                    if (tw(word.substring(offset, after)) > maxW) break;
                    end = after;
                    next = after;
                }
                if (end == offset) end = offset + Character.charCount(word.codePointAt(offset));
                String part = word.substring(offset, end);
                offset = end;
                if (offset < word.length()) out.add(part);
                else line.append(part);
            }
        }
        if (line.length() > 0) out.add(line.toString());
        List<String> result = List.copyOf(out);
        wrapCache.put(key, result);
        return result;
    }

    /** Draws wrapped text, returns the y after the last line. */
    public int paragraph(String s, int x, int y, int maxW, int color) {
        for (String l : wrap(s, maxW)) {
            text(l, x, y, color);
            y += th() + 3;
        }
        return y;
    }

    // ------------------------------------------------------------------ colours

    public int accent() {
        return 0xFF000000 | theme.accent();
    }

    public int accentA(float a) {
        return Draw.argb(theme.accent(), a);
    }

    /** Keeps secondary copy readable on the bright Light surfaces while preserving dark-theme softness. */
    public static int dim(float alpha) {
        return Draw.argb(DIM & 0xFFFFFF, LIGHT_MODE ? Math.max(alpha, 0.92f) : alpha);
    }

    // ------------------------------------------------------------------ surfaces

    /** Maps authored component radii to the global square-to-rounded shape preference. */
    public int shapeRadius(int base) {
        // dipakai juga oleh skin tombol yang tidak pernah memanggil begin()
        NebulaConfig c = cfg != null ? cfg : NebulaConfig.get();
        return Math.max(0, Math.round(base * (c.uiRoundness / 100f)));
    }

    /** Alpha multiplier shared by decorative glass layers; the base glass fill is scaled in Draw. */
    private int glassTint(int color) {
        int alpha = (color >>> 24) & 255;
        int scaled = alpha; // cards, buttons and rims stay solid
        return (scaled << 24) | (color & 0xFFFFFF);
    }

    private int glassColor(int rgb, float alpha) {
        return glassTint(Draw.argb(rgb, alpha));
    }

    /** Main panel / sidebar surface. */
    public void panel(int x, int y, int w, int h, int r) {
        float gs = cfg.glassStrength / 100f;
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        r = shapeRadius(Math.max(r, Math.min(22, Math.min(w, h) / 5)));
        if (cfg.glowEnabled && cfg.glow > 0)
            Draw.glow(g, x, y, w, h, r, theme.accent(), (light ? 0.07f : 0.30f) * cfg.glow / 100f);
        float back = 1f - cfg.transparency / 100f; // Transparency slider: background fill only
        boolean shader = glass && dev.nebula.client.ui.render.LiquidBackdrop.draw(g, x, y, w, h, r);
        if (shader) {
            // Light is frosted white; Dark keeps the deep violet tint.
            Draw.round(g, x, y, w, h, r, light ? Draw.argb(0xFFFFFF, 0.45f + 0.30f * back)
                    : Draw.argb(theme.bgBottom(), 0.25f * back));
        } else if (glass) {
            float glassOpacity = 1f; // decorative layers ignore the slider
            int panelTop = light ? 0xFFFFFF : ThemeManager.mixRgb(theme.bgTop(), 0xFFFFFF, 0.10f);
            int panelBottom = light ? 0xF4F6FC : ThemeManager.mixRgb(theme.bgBottom(), 0x080612, 0.18f);
            float fill = light ? 0.50f + 0.48f * back : 0.92f * back;
            Draw.roundGradient(g, x, y, w, h, r, Draw.argb(panelTop, fill), Draw.argb(panelBottom, fill));
            // Frosted inner veil: progressively smaller translucent layers.
            int layers = cfg.quality <= 0 ? 1 : cfg.quality == 1 ? 2 : 4;
            float frost = (light ? 0.030f : 0.018f) + 0.035f * (cfg.blur / 100f);
            frost *= (0.65f + gs * 0.7f) * glassOpacity;
            for (int i = layers - 1; i >= 0; i--) {
                int inset = i + 1;
                Draw.round(g, x + inset, y + inset, Math.max(1, w - inset * 2), Math.max(1, h - inset * 2),
                        Math.max(2, r - inset), Draw.argb(0xFFFFFF, frost / (i + 1)));
            }
            // Broad upper reflection and a subtle lower colour refraction.
            Draw.roundGradient(g, x + 2, y + 2, Math.max(1, w - 4), Math.max(4, Math.min(52, h / 3)),
                    Math.max(2, r - 2), glassColor(0xFFFFFF, light ? 0.24f + 0.10f * gs : 0.16f + 0.10f * gs), glassColor(0xFFFFFF, 0f));
            Draw.roundGradient(g, x + 2, y + h - Math.max(5, h / 7), Math.max(1, w - 4), Math.max(3, h / 7 - 2),
                    Math.max(2, r - 2), glassColor(theme.accent2(), 0f), glassColor(theme.accent2(), light ? 0.025f : 0.055f));
            // Multi-tone specular rim: bright upper edge, restrained violet lower edge.
            if (Draw.quality > 0) {
                Draw.glassOutline(g, x, y, w, h, r, Draw.argb(0xFFFFFF, light ? 0.62f + 0.10f * gs : 0.34f + 0.18f * gs));
            } else {
                Draw.outline(g, x, y, w, h, r, glassColor(0xFFFFFF, 0.34f + 0.18f * gs));
            }
            Draw.outline(g, x + 1, y + 1, w - 2, h - 2, Math.max(1, r - 1), glassColor(theme.accent(), 0.20f + 0.25f * gs));
            Draw.roundGradient(g, x + r, y + 1, Math.max(1, w - r * 2), 1, 1,
                    glassColor(0xFFFFFF, 0.55f), glassColor(theme.accent2(), 0.10f));
            if (cfg.glossyEnabled && cfg.quality > 0 && h > 28) {
                float phase = cfg.animations ? (float) ((Math.sin(now / 2400.0) + 1.0) * 0.5) : 0.5f;
                int sheenW = Math.max(18, w / 4);
                int sheenX = x + 4 + Math.round((w - sheenW - 8) * phase);
                Draw.roundGradient(g, sheenX, y + 3, sheenW, 2, 2,
                        glassColor(0xFFFFFF, 0.24f * gs), glassColor(theme.accent2(), 0.025f));
            }
        } else {
            Draw.roundGradient(g, x, y, w, h, r,
                    0xFF000000 | ThemeManager.mixRgb(theme.bgTop(), 0x000000, 0.25f),
                    0xFF000000 | ThemeManager.mixRgb(theme.bgBottom(), 0x000000, 0.10f));
            Draw.outline(g, x, y, w, h, r, Draw.argb(theme.accent(), 0.40f));
        }
    }

    public void card(int x, int y, int w, int h, int r, boolean highlight) {
        float gs = cfg.glassStrength / 100f;
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        r = shapeRadius(Math.max(r, Math.min(16, Math.min(w, h) / 4)));
        if (glass) {
            int tint = highlight ? theme.accent() : 0xFFFFFF;
            if (Draw.quality > 0) {
                Draw.glassRound(g, x, y, w, h, r,
                        Draw.argb(tint, highlight ? 0.20f : (light ? 0.24f : 0.075f + 0.055f * gs)));
            } else {
                Draw.roundGradient(g, x, y, w, h, r,
                        glassColor(tint, highlight ? 0.20f : (light ? 0.24f : 0.075f + 0.055f * gs)),
                        glassColor(theme.bgBottom(), highlight ? 0.30f : (light ? 0.40f : 0.25f)));
            }
            Draw.roundGradient(g, x + 1, y + 1, Math.max(1, w - 2), Math.max(3, Math.min(24, h / 2)),
                    Math.max(1, r - 1), glassColor(0xFFFFFF, highlight ? 0.19f : 0.13f), glassColor(0xFFFFFF, 0f));
            if (highlight && cfg.glowEnabled && cfg.glow > 0)
                Draw.glow(g, x, y, w, h, r, theme.accent(), (light ? 0.06f : 0.18f) * cfg.glow / 100f);
            if (Draw.quality > 0) {
                Draw.glassOutline(g, x, y, w, h, r, Draw.argb(0xFFFFFF, light ? 0.58f : 0.24f + 0.10f * gs));
            } else {
                Draw.outline(g, x, y, w, h, r, glassColor(0xFFFFFF, 0.24f + 0.10f * gs));
            }
            Draw.outline(g, x + 1, y + 1, w - 2, h - 2, Math.max(1, r - 1),
                    highlight ? glassColor(theme.accent(), 0.58f) : glassColor(theme.accent2(), 0.18f));
        } else {
            int base = 0xFF000000 | (light
                    ? ThemeManager.mixRgb(theme.bgTop(), 0xFFFFFF, 0.22f)
                    : ThemeManager.mixRgb(theme.bgTop(), 0x2B2150, 0.35f));
            Draw.round(g, x, y, w, h, r, highlight ? Draw.lerp(base, accent(), 0.22f) : base);
            Draw.outline(g, x, y, w, h, r, highlight ? accentA(0.8f) : Draw.argb(0xFFFFFF, light ? 0.48f : 0.10f));
        }
    }

    // ------------------------------------------------------------------ widgets

    /** Bentuk tombol client tanpa label, untuk layar yang menggambar isinya sendiri. */
    public void pill(int x, int y, int w, int h, boolean active, boolean hovered) {
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        int r = shapeRadius(Math.min(14, h / 2));
        if (!active) {
            card(x, y, w, h, r, false);
            if (hovered) Draw.round(g, x, y, w, h, r, glassTint(accentA(0.22f)));
            return;
        }
        if (cfg.glowEnabled && cfg.glow > 0)
            Draw.glow(g, x, y, w, h, r, theme.accent(), (light ? 0.07f : 0.34f) * cfg.glow / 100f);
        int fill = Draw.lerp(accent(), light ? 0xFF000000 : 0xFFFFFFFF,
                light ? 0.04f + (hovered ? 0.08f : 0f) : 0.20f + (hovered ? 0.12f : 0f));
        if (glass && Draw.quality > 0) Draw.glassRound(g, x, y, w, h, r, fill);
        else Draw.round(g, x, y, w, h, r, fill);
        Draw.roundGradient(g, x + 1, y + 1, Math.max(1, w - 2), Math.max(3, h / 2), Math.max(1, r - 1),
                glassColor(0xFFFFFF, 0.28f), glassColor(0xFFFFFF, 0f));
        if (Draw.quality > 0) Draw.glassOutline(g, x, y, w, h, r, Draw.argb(0xFFFFFF, 0.48f));
        else Draw.outline(g, x, y, w, h, r, glassColor(0xFFFFFF, 0.48f));
    }

    public boolean button(String id, int x, int y, int w, int h, String label, boolean primary) {
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        boolean hov = hover(x, y, w, h);
        float hv = anim(id + ":h", hov ? 1f : 0f, 14f);
        float pr = spring(id + ":pr", 0f, 320f, 11f);
        boolean hit = click(x, y, w, h);
        if (hit) springSet(id + ":pr", -1f);
        int ex = Math.round(pr * 2f) + (hov ? 0 : 0);
        x -= ex; y -= ex; w += ex * 2; h += ex * 2;
        int r = shapeRadius(Math.min(14, h / 2));
        if (glass) {
            if (primary) {
                if (cfg.glowEnabled && cfg.glow > 0)
                    Draw.glow(g, x, y, w, h, r, theme.accent(), (light ? 0.07f : 0.34f) * cfg.glow / 100f);
                if (Draw.quality > 0) {
                    Draw.glassRound(g, x, y, w, h, r,
                            Draw.lerp(accent(), light ? 0xFF000000 : 0xFFFFFFFF, light ? 0.04f + 0.08f * hv : 0.20f + 0.12f * hv));
                } else {
                    Draw.roundGradient(g, x, y, w, h, r,
                            glassTint(Draw.lerp(accent(), light ? 0xFF000000 : 0xFFFFFFFF, light ? 0.04f + 0.08f * hv : 0.20f + 0.12f * hv)),
                            glassTint(Draw.lerp(0xFF000000 | theme.accent2(), 0xFF000000 | theme.accent(), 0.18f)));
                }
                Draw.roundGradient(g, x + 1, y + 1, Math.max(1, w - 2), Math.max(3, h / 2), Math.max(1, r - 1),
                        glassColor(0xFFFFFF, 0.28f), glassColor(0xFFFFFF, 0f));
                if (Draw.quality > 0) Draw.glassOutline(g, x, y, w, h, r, Draw.argb(0xFFFFFF, 0.48f));
                else Draw.outline(g, x, y, w, h, r, glassColor(0xFFFFFF, 0.48f));
                Draw.outline(g, x + 1, y + 1, w - 2, h - 2, Math.max(1, r - 1), glassTint(accentA(0.65f)));
            } else {
                card(x, y, w, h, r, false);
                if (hv > 0.01f) Draw.round(g, x, y, w, h, r, glassTint(accentA(0.10f + 0.12f * hv)));
            }
        } else if (primary) {
            Draw.roundGradient(g, x, y, w, h, r, Draw.lerp(accent(), light ? 0xFF000000 : 0xFFFFFFFF, 0.12f + 0.10f * hv),
                    light ? accent() : 0xFF000000 | theme.accent2());
        } else {
            card(x, y, w, h, r, false);
        }
        String s = fit(label, w - 14);
        textCentered(s, x + w / 2, y + (h - th()) / 2,
                primary ? 0xFFFFFFFF : TEXT);
        return hit;
    }

    /** @return the new value. */
    public boolean toggle(String id, int x, int y, boolean value) {
        int w = 28, h = 16;
        // Pixel Modern switch chassis: keep the glass body, tighten the silhouette.
        int radius = shapeRadius(3);
        float t = spring(id + ":t", value ? 1f : 0f, 300f, 17f);
        int track = Draw.lerp(Draw.argb(theme.bgBottom(), 0.88f), accent(), t);
        if (glass) {
            if (Draw.quality > 0) {
                Draw.glassRound(g, x, y, w, h, radius, Draw.lerp(track, 0xFFFFFFFF, 0.10f));
                Draw.glassOutline(g, x, y, w, h, radius, Draw.argb(0xFFFFFF, 0.24f));
            } else {
                Draw.roundGradient(g, x, y, w, h, radius,
                        glassTint(Draw.lerp(track, 0xFFFFFFFF, 0.10f)), glassTint(track));
                Draw.outline(g, x, y, w, h, radius, glassColor(0xFFFFFF, 0.24f));
            }
        } else {
            Draw.roundGradient(g, x, y, w, h, radius,
                    Draw.lerp(0xFF000000 | theme.bgTop(), accent(), t * 0.72f),
                    Draw.lerp(0xFF000000 | theme.bgBottom(), accent(), t));
            Draw.outline(g, x, y, w, h, radius, Draw.argb(0xFFFFFF, 0.20f));
        }
        if (value && cfg.glowEnabled && cfg.glow > 0)
            Draw.glow(g, x, y, w, h, radius, theme.accent(),
                    (ThemeManager.LIGHT_ID.equals(theme.id()) ? 0.06f : 0.22f) * cfg.glow / 100f);
        // Stepped chassis rails and a square glass slider keep the control crisp at GUI scale.
        Draw.rect(g, x + 4, y + 1, w - 8, 1, Draw.argb(0xFFFFFF, 0.22f));
        Draw.rect(g, x + 2, y + h - 2, 4, 1, Draw.argb(theme.accent2(), 0.58f));
        Draw.rect(g, x + w - 6, y + h - 2, 4, 1, Draw.argb(theme.accent(), 0.58f));
        int knobX = x + 8 + (int) (12 * t);
        Draw.glassRound(g, knobX - 4, y + 4, 8, 8, 2,
                Draw.argb(0xFFFFFF, 0.96f));
        Draw.glassOutline(g, knobX - 4, y + 4, 8, 8, 2,
                Draw.argb(value ? theme.accent() : 0xFFFFFF, 0.72f));
        Draw.rect(g, knobX - 2, y + 5, 4, 1, Draw.argb(0xFFFFFF, 0.72f));
        boolean clicked = rawClick(x - 3, y - 3, w + 6, h + 6);
        if (clicked && cfg.moduleSounds) NebulaSounds.play(value ? NebulaSounds.Kind.TOGGLE_OFF : NebulaSounds.Kind.TOGGLE_ON, theme.id());
        return clicked ? !value : value;
    }

    /** Draws a slider track and handles drag. @return the new value. */
    public int slider(String id, int x, int y, int w, int value, int min, int max) {
        int h = 16;
        boolean act = id.equals(activeId);
        if (rawClick(x - 4, y - 3, w + 8, h + 6)) { activeId = id; act = true; }
        if (act && mouseDown) {
            float t = Math.max(0f, Math.min(1f, (float) ((mx - x) / (double) w)));
            int nv = min + Math.round(t * (max - min));
            if (nv != value && now - lastSliderTick > 55) {
                lastSliderTick = now;
                NebulaSounds.playPitched(NebulaSounds.Kind.TICK, theme.id(), 0.75f + 0.8f * t);
            }
            value = nv;
        }
        float t = (value - min) / (float) Math.max(1, max - min);
        int ty = y + h / 2 - 3;
        int trackRadius = cfg.roundedSliders ? 3 : 1;
        if (glass && Draw.quality > 0) {
            Draw.glassRound(g, x, ty, w, 6, trackRadius, Draw.argb(theme.bgBottom(), 0.90f));
            Draw.glassOutline(g, x, ty, w, 6, trackRadius, Draw.argb(0xFFFFFF, 0.20f));
        } else {
            Draw.round(g, x, ty, w, 6, trackRadius, glassColor(theme.bgBottom(), 0.90f));
            Draw.round(g, x, ty, w, 6, trackRadius, glassColor(0xFFFFFF, 0.08f));
        }
        int fw = Math.max(3, (int) (w * t));
        if (glass && Draw.quality > 0) {
            Draw.glassRound(g, x, ty, fw, 6, trackRadius, Draw.lerp(accent(), 0xFFFFFFFF, 0.16f));
            Draw.glassOutline(g, x, ty, fw, 6, trackRadius, Draw.argb(0xFFFFFF, 0.28f));
        } else {
            Draw.roundGradient(g, x, ty, fw, 6, trackRadius, glassTint(Draw.lerp(accent(), 0xFFFFFFFF, 0.16f)), glassTint(accent()));
        }
        int kx = x + (int) (w * t);
        float kn = spring(id + ":k", hover(x - 4, y - 3, w + 8, h + 6) || act ? 6.4f : 5f, 380f, 14f);
        if (cfg.glowEnabled && cfg.glow > 0)
            Draw.glow(g, kx - 5, y + h / 2 - 5, 10, 10, 5, theme.accent(),
                    (ThemeManager.LIGHT_ID.equals(theme.id()) ? 0.08f : 0.38f) * cfg.glow / 100f);
        if (glass && Draw.quality > 0) {
            Draw.circle(g, kx, y + h / 2, Math.max(3, Math.round(kn)), Draw.argb(0xFFFFFF, 0.24f));
            Draw.circle(g, kx, y + h / 2, Math.max(2, Math.round(kn) - 1), 0xFFFFFFFF);
            Draw.circle(g, kx - 1, y + h / 2 - 1, 1, 0xFFFFFFFF);
            Draw.ring(g, kx, y + h / 2, Math.max(3, Math.round(kn)), Draw.argb(theme.accent(), 0.72f));
        } else {
            Draw.circle(g, kx, y + h / 2, Math.max(3, Math.round(kn)), Draw.argb(0xFFFFFF, 0.30f));
            Draw.circle(g, kx, y + h / 2, Math.max(2, Math.round(kn) - 1), 0xFFFFFFFF);
            Draw.circle(g, kx - 1, y + h / 2 - 1, 1, 0xFFFFFFFF);
        }
        return value;
    }

    /** @return the buffer (focus is tracked in {@link #focusText}). */
    public StringBuilder textField(String id, int x, int y, int w, int h, String hint) {
        StringBuilder sb = texts.computeIfAbsent(id, k -> new StringBuilder());
        if (click(x, y, w, h)) focusText = id;
        boolean focused = id.equals(focusText);
        float f = anim(id + ":f", focused ? 1f : 0f, 14f);
        boolean light = ThemeManager.LIGHT_ID.equals(theme.id());
        int radius = shapeRadius(Math.min(12, h / 2));
        if (Draw.quality > 0) {
            Draw.glassRound(g, x, y, w, h, radius,
                    Draw.argb(ThemeManager.mixRgb(theme.bgTop(), 0xFFFFFF, light ? 0.28f : 0.08f), light ? 0.78f : 0.58f));
        } else {
            Draw.roundGradient(g, x, y, w, h, radius,
                    glassColor(ThemeManager.mixRgb(theme.bgTop(), 0xFFFFFF, light ? 0.28f : 0.08f), light ? 0.70f : 0.34f),
                    glassColor(theme.bgBottom(), light ? 0.78f : 0.58f));
        }
        Draw.roundGradient(g, x + 1, y + 1, Math.max(1, w - 2), Math.max(2, h / 2), Math.max(0, radius - 1),
                glassColor(0xFFFFFF, 0.12f + 0.06f * f), glassColor(0xFFFFFF, 0f));
        if (Draw.quality > 0) Draw.glassOutline(g, x, y, w, h, radius, Draw.argb(0xFFFFFF, 0.24f));
        else Draw.outline(g, x, y, w, h, radius, glassColor(0xFFFFFF, 0.24f));
        Draw.outline(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, radius - 1),
                glassColor(theme.accent(), 0.22f + 0.58f * f));
        String shown = sb.toString();
        int ty = y + (h - th()) / 2;
        if (shown.isEmpty() && !focused) {
            text(fit(hint, w - 12), x + 6, ty, Draw.argb(light ? 0x625D73 : 0xA99BC7, 0.82f));
        } else {
            String f2 = fit(shown, w - 16);
            text(f2, x + 6, ty, TEXT);
            if (focused && (now / 500) % 2 == 0) {
                Draw.rect(g, x + 7 + tw(f2), ty - 1, 1, th() + 1, light ? 0xFF211B32 : 0xFFFFFFFF);
            }
        }
        return sb;
    }

    public StringBuilder textBuffer(String id) {
        return texts.computeIfAbsent(id, k -> new StringBuilder());
    }

    public void icon(Icons icon, int cx, int cy, int s, int color) {
        icon.draw(g, cx, cy, s, Draw.col(color));
    }

    /** Small pill label. @return width drawn. */
    public int chip(String s, int x, int y, boolean accent) {
        s = tr(s);
        int w = tw(s) + 12;
        int h = th() + 5;
        int radius = shapeRadius(h / 2);
        if (Draw.quality > 0) {
            Draw.glassRound(g, x, y, w, h, radius,
                    accent ? Draw.argb(theme.accent(), 0.30f) : Draw.argb(0xFFFFFF, 0.13f));
        } else {
            Draw.roundGradient(g, x, y, w, h, radius,
                    glassColor(accent ? theme.accent() : 0xFFFFFF, accent ? 0.30f : 0.13f),
                    glassColor(theme.bgBottom(), 0.30f));
        }
        Draw.roundGradient(g, x + 1, y + 1, Math.max(1, w - 2), Math.max(2, h / 2), Math.max(0, radius - 1),
                glassColor(0xFFFFFF, 0.18f), glassColor(0xFFFFFF, 0f));
        if (Draw.quality > 0) Draw.glassOutline(g, x, y, w, h, radius, Draw.argb(0xFFFFFF, 0.26f));
        else Draw.outline(g, x, y, w, h, radius, glassColor(0xFFFFFF, 0.26f));
        text(s, x + 6, y + 3, accent ? (ThemeManager.LIGHT_ID.equals(theme.id()) ? TEXT : 0xFFF4E8FF) : DIM);
        return w;
    }


    // ------------------------------------------------------------------ scrolling

    /** @return y at which content should start drawing (already shifted by the scroll offset). */
    public int beginScroll(String id, int x, int y, int w, int h) {
        float[] s = scrolls.computeIfAbsent(id, k -> new float[] {0, 0, 0});
        if (mouseDown && clickPending && !clickConsumed && scrollDragId == null
                && clickX >= x && clickX < x + w && clickY >= y && clickY < y + h) {
            scrollDragId = id;
            scrollDragLastY = my;
            scrollDragHeight = h;
        }
        float max = Math.max(0, s[2] - h);
        if (inputEnabled && wheel != 0 && mx >= x && mx < x + w && my >= y && my < y + h) {
            s[1] -= (float) wheel * 26f;
            wheel = 0;
        }
        if (id.equals(activeId) && mouseDown && max > 0) {
            int th = Math.max(18, (int) (h * h / Math.max(1f, s[2])));
            float t = (float) ((my - y - th / 2.0) / Math.max(1, h - th));
            s[1] = Math.max(0, Math.min(1, t)) * max;
        }
        s[1] = Math.max(0, Math.min(max, s[1]));
        s[0] = spring("sc:" + id, s[1], 190f, 24f, s[0]);
        pushClip(x, y, w, h);
        return y - Math.round(s[0]);
    }

    public void endScroll(String id, int x, int y, int w, int h, int contentBottom) {
        float[] s = scrolls.get(id);
        int top = y - Math.round(s[0]);
        s[2] = Math.max(0, contentBottom - top + 6);
        popClip();
        float max = Math.max(0, s[2] - h);
        // Re-clamp both the target and animated offset after measuring this frame's
        // content. Music tabs can change height when catalogs load or settings expand.
        s[1] = Math.max(0f, Math.min(max, s[1]));
        s[0] = Math.max(0f, Math.min(max, s[0]));
        if (max > 0) {
            int tx = x + w - 4;
            int thumb = Math.max(18, (int) (h * h / s[2]));
            int ty = y + (int) ((h - thumb) * (s[0] / max));
            Draw.round(g, tx, y, 3, h, 1, Draw.argb(0xFFFFFF, 0.06f));
            boolean hov = hover(x + w - 9, y, 9, h);
            Draw.round(g, tx, ty, 3, thumb, 1, id.equals(activeId) || hov ? accent() : accentA(0.55f));
            if (click(x + w - 9, y, 9, h)) {
                activeId = id;
            }
        }
    }

    public void pushClip(int x, int y, int w, int h) {
        int x1 = x + Math.max(0, w);
        int y1 = y + Math.max(0, h);
        ClipRect parent = clipStack.peek();
        if (parent != null) {
            x = Math.max(x, parent.x0);
            y = Math.max(y, parent.y0);
            x1 = Math.min(x1, parent.x1);
            y1 = Math.min(y1, parent.y1);
        }
        ClipRect clip = new ClipRect(x, y, Math.max(x, x1), Math.max(y, y1));
        clipStack.push(clip);
        Draw.setCull(clip.y0, clip.y1);
        g.enableScissor(clip.x0, clip.y0, clip.x1, clip.y1);
    }

    public void popClip() {
        if (clipStack.isEmpty()) return;
        g.disableScissor();
        clipStack.pop();
        ClipRect parent = clipStack.peek();
        if (parent == null) Draw.clearCull();
        else Draw.setCull(parent.y0, parent.y1);
    }

    // ------------------------------------------------------------------ misc

    /** Draws a section title with an accent bar. @return next y. */
    public int section(String title, int x, int y, int w) {
        title = tr(title);
        Draw.roundGradient(g, x, y + 1, 3, Math.max(8, th() - 1), 2,
                Draw.argb(theme.accent(), 0.98f), Draw.argb(theme.accent2(), 0.62f));
        text(title, x + 10, y, TEXT);
        return y + th() + 11;
    }

}
