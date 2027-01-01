package dev.nebula.client.ui;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.sound.NebulaSounds;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.layout.LandscapeLayout;
import dev.nebula.client.ui.layout.Layout;
import dev.nebula.client.ui.layout.InGameLandscapeLayout;
import dev.nebula.client.ui.layout.PortraitLayout;
import dev.nebula.client.ui.pages.KeybindPanel;
import dev.nebula.client.ui.pages.PerformancePage;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.render.DioramaEnvironment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * The one Screen behind both UI modes. The mode only selects the layout; theme, font, glass,
 * scale, animation and keybind settings come from the same {@link NebulaConfig}.
 */
public final class NebulaScreen extends Screen {
    private final UiMode mode;
    private final Screen parent;
    private Layout layout;
    private final Ui ui = new Ui();
    private final UiState st = new UiState();

    private boolean openSoundPlayed;
    private Page lastPage;
    private int lastSel = Integer.MIN_VALUE;
    private boolean closing;
    private boolean failed;
    private long lastNanos = System.nanoTime();

    // geometry of the un-animated panel in GUI-scaled screen pixels
    private float scale = 1f;
    private float pw, ph;
    private int ox, oy;

    // panel drag (In-Game mode only)
    private boolean dragging;
    private double dragOffX, dragOffY;
    private double lastClickX, lastClickY;

    public NebulaScreen(UiMode mode, Screen parent) {
        super(Component.literal("Nebula Client"));
        this.mode = mode;
        this.parent = parent;
        this.layout = mode == UiMode.IN_GAME ? new PortraitLayout() : new LandscapeLayout();
        st.mode = mode;
        st.page = Page.byName(NebulaConfig.get().lastPage);
        st.carouselIndex = st.page.ordinal();
        st.carouselPos = st.carouselIndex;
        if (mode == UiMode.IN_GAME) st.page = Page.MAIN_MENU; // always start on the launcher
        else if (st.page == Page.MAIN_MENU) st.page = Page.HOME;
    }

    /** Membuka halaman Music langsung (dipakai menu dan tombol musik lama). tab -1 = tab terakhir. */
    public static NebulaScreen music(Screen parent, int tab) {
        UiMode mode = Minecraft.getInstance().level != null ? UiMode.IN_GAME : UiMode.MOD_MENU;
        NebulaScreen screen = new NebulaScreen(mode, parent);
        screen.st.page = Page.MUSIC;
        screen.st.carouselIndex = Page.MUSIC.ordinal();
        screen.st.carouselPos = screen.st.carouselIndex;
        dev.nebula.client.ui.pages.MusicPage.open(tab);
        return screen;
    }

    /** Membuka halaman Live Stream langsung (menu utama dan tombol pintas). */
    public static NebulaScreen stream(Screen parent) {
        UiMode mode = Minecraft.getInstance().level != null ? UiMode.IN_GAME : UiMode.MOD_MENU;
        NebulaScreen screen = new NebulaScreen(mode, parent);
        screen.st.page = Page.STREAM;
        screen.st.carouselIndex = Page.STREAM.ordinal();
        screen.st.carouselPos = screen.st.carouselIndex;
        return screen;
    }

    public UiMode mode() {
        return mode;
    }

    @Override
    public boolean isPauseScreen() {
        return false; // never pause, never block the game view
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // handled in keyPressed so we can play the close animation
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // no dimming and no vanilla blur: the game stays visible behind the panel
    }

    @Override
    public void onClose() {
        beginClose();
    }

    @Override
    public void removed() {
        ThemeManager.discardDraft();
        dev.nebula.client.ui.pages.CosmeticEditorPage.onClosed();
        NebulaConfig cfg = NebulaConfig.get();
        cfg.lastPage = st.page.name();
        if (cfg.autoSave) NebulaConfig.save();
        // Keep the bounded styled-text cache warm between opens. Clearing it on every
        // close forced the next title-screen menu open to rebuild hundreds of Components
        // during the first visible frame, causing a noticeable one-frame hitch.
        while (NebulaKeybinds.open().consumeClick()) {
            // drop presses made while this screen was open
        }
    }

    // ------------------------------------------------------------------ closing

    private void beginClose() {
        if (closing) return;
        if (!NebulaConfig.get().animations) {
            finishClose();
            return;
        }
        closing = true;
        dragging = false;
        NebulaSounds.play(NebulaSounds.Kind.CLOSE, dev.nebula.client.theme.ThemeManager.current().id());
    }

    private void finishClose() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(parent);
    }

    private void openStreamScreen() {
        st.page = Page.STREAM;
    }

    /** Opens the bundled Lyrics Hub while retaining this Nebula screen as its return target. */
    private void openMusicHub() {
        try {
            Class<?> hubClass = Class.forName("dev.nebulamusicmusic.gui.NebulaHubScreen");
            Screen hub = (Screen) hubClass.getConstructor(Screen.class).newInstance(this);
            Minecraft.getInstance().setScreen(hub);
        } catch (Throwable error) {
            NebulaClient.LOGGER.error("Could not open Nebula Music Hub", error);
            st.page = Page.HOME;
            st.toast("Music Hub is unavailable in this build", true);
        }
    }

    // ------------------------------------------------------------------ geometry

    private void updateInGameLayoutForOrientation() {
        if (mode != UiMode.IN_GAME) return;
        boolean landscape = width > height;
        boolean currentlyLandscape = layout instanceof InGameLandscapeLayout;
        if (landscape != currentlyLandscape) {
            layout = landscape ? new InGameLandscapeLayout() : new PortraitLayout();
            dragging = false;
        }
    }

    private void computeGeometry(NebulaConfig cfg) {
        updateInGameLayoutForOrientation();
        float s = layout.fitScale(width, height) * cfg.uiScale / 100f;
        s = Math.min(s, Math.min(width * 0.98f / layout.width(), height * 0.98f / layout.height()));
        scale = Math.max(0.2f, s);
        pw = layout.width() * scale;
        ph = layout.height() * scale;
        if (layout.draggable()) {
            float rx = Math.max(0f, width - pw);
            float ry = Math.max(0f, height - ph);
            ox = Math.round(cfg.panelX * rx);
            oy = Math.round(cfg.panelY * ry);
        } else {
            ox = Math.round((width - pw) / 2f);
            oy = Math.round((height - ph) / 2f);
        }
    }

    private double lx(double sx) {
        return (sx - (ox + pw / 2.0)) / scale + layout.width() / 2.0;
    }

    private double ly(double sy) {
        return (sy - (oy + ph / 2.0)) / scale + layout.height() / 2.0;
    }

    // ------------------------------------------------------------------ render

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (failed) {
            finishClose();
            return;
        }
        long nowMs = System.currentTimeMillis();
        long nn = System.nanoTime();
        float dt = (nn - lastNanos) / 1_000_000_000f;
        lastNanos = nn;

        NebulaConfig cfg = NebulaConfig.get();
        computeGeometry(cfg);
        double cx = ox + pw / 2.0;
        double cy = oy + ph / 2.0;

        ui.begin(g, lx(mouseX), ly(mouseY), nowMs, dt);

        // Bouncy open (underdamped spring overshoots, then settles) / quick critically damped close.
        float open = closing
                ? ui.spring("open", 0f, 320f, 36f, 1f)
                : ui.spring("open", 1f, 170f, 13f, 0f);
        if (closing && open <= 0.02f) {
            finishClose();
            return;
        }
        if (!openSoundPlayed) {
            openSoundPlayed = true;
            NebulaSounds.play(NebulaSounds.Kind.OPEN, ui.theme.id());
        }
        float p = Math.max(0f, Math.min(1f, open * 1.6f));
        float pop = 0.78f + 0.22f * Math.max(0f, open);
        float slide = (1f - Math.min(1f, open)) * 22f;

        ui.inputEnabled = Math.abs(open - 1f) < 0.04f && !closing;
        Draw.alpha = p;
        DioramaEnvironment.render(g, width, height, nowMs, Draw.quality);

        g.pose().pushMatrix();
        try {
            g.pose().translate((float) cx, (float) (cy + slide));
            g.pose().scale(scale * pop, scale * pop);
            g.pose().translate(-layout.width() / 2f, -layout.height() / 2f);
            layout.render(ui, st);
        } catch (RuntimeException e) {
            NebulaClient.LOGGER.error("Nebula UI failed to render; closing it", e);
            failed = true;
        } finally {
            g.pose().popMatrix();
            Draw.alpha = 1f;
        }

        // Panel drag starts only from the layout's drag zone and only if no widget took the click.
        if (!failed && layout.draggable() && ui.inputEnabled && ui.hasUnconsumedClick()
                && layout.inDragZone(ui.clickX(), ui.clickY())) {
            dragging = true;
            dragOffX = lastClickX - ox;
            dragOffY = lastClickY - oy;
            ui.consumeClick();
        }
        ui.end();

        if (st.openStreamAdvanced) {
            st.openStreamAdvanced = false;
            openStreamScreen();
            return;
        }

        // page / carousel change sounds
        if (lastPage != null && lastPage != st.page) ui.springSet("pagein", 0f);
        if (lastPage != null && lastPage != st.page) NebulaSounds.play(NebulaSounds.Kind.SWITCH, ui.theme.id());
        lastPage = st.page;
        int sel = Math.floorMod(Math.round(st.carouselPos), Page.values().length);
        if (lastSel != Integer.MIN_VALUE && lastSel != sel && st.page == Page.MAIN_MENU) {
            NebulaSounds.play(NebulaSounds.Kind.SWITCH, ui.theme.id());
        }
        lastSel = sel;

        if (layout.closeRequested) {
            layout.closeRequested = false;
            beginClose();
        }
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            lastClickX = event.x();
            lastClickY = event.y();
            ui.press(lx(event.x()), ly(event.y()));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        ui.release();
        PerformancePage.saveVideoOptions();
        // Persist slider and drag changes once on release, never once per rendered frame.
        if (dragging) dragging = false;
        // One persistence pass per release; dragging and slider release share this save. 
        if (NebulaConfig.get().autoSave) NebulaConfig.save();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        ui.drag(lx(event.x()), ly(event.y()));
        if (dragging && layout.draggable()) {
            NebulaConfig cfg = NebulaConfig.get();
            float rx = Math.max(1f, width - pw);
            float ry = Math.max(1f, height - ph);
            // clamping to 0..1 keeps the whole panel inside the screen
            cfg.panelX = Math.max(0f, Math.min(1f, (float) ((event.x() - dragOffX) / rx)));
            cfg.panelY = Math.max(0f, Math.min(1f, (float) ((event.y() - dragOffY) / ry)));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        ui.scroll(scrollY);
        ui.scrollHorizontal(scrollX);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();

        if (st.listeningKey) {
            KeybindPanel.captureKey(st, key);
            return true;
        }
        if (ui.focusText != null) {
            StringBuilder sb = ui.textBuffer(ui.focusText);
            if (key == GLFW.GLFW_KEY_A && (event.modifiers() & GLFW.GLFW_MOD_CONTROL) != 0) {
                sb.setLength(0);
            } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
                // Delete one Unicode code point, not half of a surrogate pair.
                if (sb.length() > 0) {
                    int start = sb.offsetByCodePoints(sb.length(), -1);
                    sb.delete(start, sb.length());
                }
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_ESCAPE) {
                ui.focusText = null;
            } else if (NebulaKeybinds.matches(key) && key >= GLFW.GLFW_KEY_F1) {
                beginClose(); // function-key binds still close while typing
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE || NebulaKeybinds.matches(key)) {
            beginClose();
            return true;
        }
        if (st.page == Page.MAIN_MENU) {
            if (layout instanceof PortraitLayout pl) {
                if (key == GLFW.GLFW_KEY_LEFT) {
                    pl.turn(st, -1);
                    return true;
                }
                if (key == GLFW.GLFW_KEY_RIGHT) {
                    pl.turn(st, 1);
                    return true;
                }
                if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                    pl.openCurrent(st);
                    return true;
                }
            } else if (layout instanceof InGameLandscapeLayout ll) {
                if (key == GLFW.GLFW_KEY_LEFT) {
                    ll.turn(st, -1);
                    return true;
                }
                if (key == GLFW.GLFW_KEY_RIGHT) {
                    ll.turn(st, 1);
                    return true;
                }
                if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                    ll.openCurrent(st);
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (ui.focusText != null) {
            int cp = event.codepoint();
            StringBuilder sb = ui.textBuffer(ui.focusText);
            if (cp >= 32 && cp != 127 && sb.codePointCount(0, sb.length()) < 48) sb.appendCodePoint(cp);
            return true;
        }
        return false;
    }
}
