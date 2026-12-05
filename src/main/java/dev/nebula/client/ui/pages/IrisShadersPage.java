package dev.nebula.client.ui.pages;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.Util;

import java.lang.reflect.Method;
import java.net.URI;

/**
 * Optional Iris integration. All Iris API access is reflective so Nebula remains loadable
 * when Iris is absent and never bundles or installs another mod.
 */
public final class IrisShadersPage {
    private static final String IRIS_API = "net.irisshaders.iris.api.v0.IrisApi";
    private static final String OFFICIAL_URL = "https://irisshaders.dev/";

    private IrisShadersPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:iris-shaders";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;

        boolean installed = FabricLoader.getInstance().isModLoaded("iris");
        boolean active = installed && isShaderPackInUse();

        ui.card(px, cy, pw, 56, 9, installed);
        ui.text("IRIS SHADER LOADER", px + 9, cy + 8, Ui.TEXT);
        ui.text(installed ? "Iris detected in this instance" : "Iris is not installed", px + 9, cy + 24,
                installed ? Ui.OK : Ui.DIM);
        ui.chip(installed ? (active ? "Shader active" : "No active shader") : "Not detected",
                px + 9, cy + 37, active);
        cy += 64;

        cy = ui.section("Shader controls", px, cy, pw);
        ui.paragraph("Nebula uses Iris as an optional shader loader. Shader packs are managed by Iris; "
                + "Nebula does not replace Iris or bundle shader files.", px + 2, cy, pw - 4, Ui.DIM);
        cy += 30;

        if (installed) {
            if (ui.button("iris:open-settings", px, cy, pw, 24, "Open Iris Shader Settings", true)) {
                if (!openIrisScreen()) st.toast("Could not open Iris settings; check the log", true);
            }
            cy += 31;
            ui.card(px, cy, pw, 35, 7, false);
            ui.text("Shader status", px + 8, cy + 5, Ui.DIM);
            ui.text(active ? "A shader pack is currently rendering" : "Iris loaded; no shader pack is rendering",
                    px + 8, cy + 19, active ? Ui.OK : Ui.TEXT);
            cy += 43;
        } else {
            cy = ui.paragraph("Install Iris for Fabric 1.21.11, then restart Minecraft. "
                    + "Nebula will detect it automatically on the next launch.", px + 2, cy, pw - 4, Ui.DIM);
            if (ui.button("iris:copy-installer", px, cy + 3, pw, 24, "Copy Official Iris Website Link", true)) {
                Minecraft.getInstance().keyboardHandler.setClipboard(OFFICIAL_URL);
                st.toast("Official Iris link copied", false);
            }
            cy += 34;
        }

        cy = ui.section("Compatibility notes", px, cy + 4, pw);
        cy = ui.paragraph("Iris is a separate Fabric mod and must match your Minecraft version. "
                + "Nebula keeps Iris optional: without Iris installed, this page remains available and "
                + "the rest of the client continues to work.", px + 2, cy, pw - 4, Ui.DIM);
        cy += 4;
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static Object irisApi() throws ReflectiveOperationException {
        Class<?> api = Class.forName(IRIS_API, false, IrisShadersPage.class.getClassLoader());
        return api.getMethod("getInstance").invoke(null);
    }

    private static boolean isShaderPackInUse() {
        try {
            Object api = irisApi();
            return Boolean.TRUE.equals(api.getClass().getMethod("isShaderPackInUse").invoke(api));
        } catch (ReflectiveOperationException | LinkageError e) {
            NebulaClient.LOGGER.debug("Iris API status query unavailable", e);
            return false;
        }
    }

    private static boolean openIrisScreen() {
        try {
            Object api = irisApi();
            Object screen = api.getClass().getMethod("openMainIrisScreenObj", Object.class)
                    .invoke(api, Minecraft.getInstance().screen);
            if (screen instanceof Screen irisScreen) {
                Minecraft.getInstance().setScreen(irisScreen);
                return true;
            }
        } catch (ReflectiveOperationException | LinkageError e) {
            NebulaClient.LOGGER.warn("Could not open Iris shader settings", e);
        }
        return false;
    }
}
