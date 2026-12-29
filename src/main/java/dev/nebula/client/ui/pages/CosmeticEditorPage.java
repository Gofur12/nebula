package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.cosmetic.CosmeticCategory;
import dev.nebula.client.cosmetic.CosmeticManager;
import dev.nebula.client.cosmetic.CosmeticModel;
import dev.nebula.client.cosmetic.CosmeticPreview;
import dev.nebula.client.cosmetic.CosmeticRaster;
import dev.nebula.client.cosmetic.CosmeticTransform;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Locale;

/**
 * Cosmetic wardrobe: a live animated preview beside a picture grid. Tapping an item wears it at once
 * and saves it; tapping the worn item takes it off.
 */
public final class CosmeticEditorPage {
    private static CosmeticCategory category;
    private static boolean opened;
    private static boolean adjust;
    private static boolean unsaved;
    private static boolean dragging;
    private static double lastX, lastY;

    private CosmeticEditorPage() {}

    public static void onClosed() {
        if (unsaved) CosmeticManager.apply();
        unsaved = false;
        opened = false;
        dragging = false;
    }

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        if (CosmeticManager.models().isEmpty()) {
            ui.paragraph("No cosmetic models were loaded.", x + 6, y + 8, w - 12, Ui.ERROR);
            return;
        }
        if (!opened) {
            opened = true;
            CosmeticModel sel = CosmeticManager.find(CosmeticManager.selectedId());
            category = sel != null ? sel.category() : CosmeticCategory.values()[0];
            CosmeticPreview.resetView(category);
        }
        boolean wide = w >= 300;
        int pw = wide ? Math.max(120, Math.min(190, w * 2 / 5)) : w - 4;
        int ph = wide ? h - 4 : Math.max(90, Math.min(150, h * 2 / 5));
        preview(ui, x + 2, y + 2, pw, ph);
        if (wide) browser(ui, st, x + pw + 8, y + 2, w - pw - 10, h - 4);
        else browser(ui, st, x + 2, y + ph + 6, w - 4, h - ph - 8);
        if (unsaved && !ui.mouseDown) {
            String err = CosmeticManager.apply();
            if (err != null) st.toast(err, true);
            unsaved = false;
        }
    }

    // ------------------------------------------------------------------ preview

    private static CosmeticModel shown() {
        CosmeticModel worn = CosmeticManager.enabledModel(category);
        if (worn != null) return worn;
        CosmeticModel sel = CosmeticManager.find(CosmeticManager.selectedId());
        if (sel != null && sel.category() == category) return sel;
        List<CosmeticModel> list = CosmeticManager.modelsOf(category);
        return list.isEmpty() ? null : list.get(0);
    }

    private static void preview(Ui ui, int x, int y, int w, int h) {
        ui.card(x, y, w, h, 12, false);
        CosmeticModel m = shown();
        if (m == null) {
            ui.textCentered("Empty category", x + w / 2, y + h / 2 - 4, Ui.DIM);
            return;
        }
        boolean worn = CosmeticManager.isEnabled(m.id());
        ui.textCentered(ui.fit(m.name(), w - 12), x + w / 2, y + 6, Ui.TEXT);
        CosmeticPreview.update(m, CosmeticManager.transformOf(m.id()));
        int top = y + 18, vh = h - 34;
        if (CosmeticPreview.available() && Draw.alpha >= 0.35f) {
            CosmeticPreview.draw(ui.g, x + 3, top, w - 6, vh);
        }
        ui.textCentered(worn ? "Worn - drag to turn" : "Tap an item to wear it", x + w / 2, y + h - 12,
                worn ? Ui.OK : Ui.DIM);

        CosmeticRaster r = CosmeticPreview.raster();
        double wheel = ui.takeWheel(x, y, w, h);
        if (wheel != 0) r.zoom = CosmeticTransform.clamp(r.zoom * (wheel > 0 ? 1.15f : 1f / 1.15f), 0.5f, 4f);
        if (ui.rawClick(x, y, w, h)) {
            ui.activeId = "cos:preview";
            dragging = true;
            lastX = ui.mx;
            lastY = ui.my;
        } else if (dragging) {
            if (!ui.mouseDown || !"cos:preview".equals(ui.activeId)) dragging = false;
            else {
                r.yaw += (float) (ui.mx - lastX) * 0.9f;
                r.pitch = CosmeticTransform.clamp(r.pitch + (float) (ui.my - lastY) * 0.5f, -60f, 60f);
                lastX = ui.mx;
                lastY = ui.my;
            }
        }
    }

    // ------------------------------------------------------------------ grid

    private static void browser(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:cosmetic:" + category.name();
        // category chips
        int cx = x, cy = y;
        for (CosmeticCategory c : CosmeticCategory.values()) {
            if (CosmeticManager.modelsOf(c).isEmpty()) continue;
            int cw = ui.tw(c.label) + 14;
            if (cx + cw > x + w && cx > x) {
                cx = x;
                cy += 19;
            }
            boolean on = CosmeticManager.enabledModel(c) != null;
            if (ui.button("cos:cat:" + c.name(), cx, cy, cw, 17, c.label, c == category) && c != category) {
                category = c;
                CosmeticPreview.resetView(c);
            }
            if (on) Draw.round(ui.g, cx + cw - 6, cy + 1, 5, 5, 2, Ui.OK);
            cx += cw + 4;
        }
        cy += 22;

        int viewH = y + h - cy;
        int top = ui.beginScroll(id, x, cy, w, viewH);
        NebulaConfig cfg = ui.cfg;
        List<CosmeticModel> list = CosmeticManager.modelsOf(category);
        int gap = 4, cols = Math.max(2, (w - 6) / 60);
        int cell = (w - 6 - gap * (cols - 1)) / cols, cellH = cell + 12;
        for (int i = 0; i < list.size(); i++) {
            CosmeticModel m = list.get(i);
            int bx = x + (i % cols) * (cell + gap), by = top + (i / cols) * (cellH + gap);
            if (by + cellH < cy || by > cy + viewH) continue;
            boolean worn = CosmeticManager.isEnabled(m.id());
            float glow = ui.anim("cos:cell:" + m.id(), worn ? 1f : ui.hover(bx, by, cell, cellH) ? 0.5f : 0f, 12f);
            int grow = Math.round(glow * 1.5f);
            ui.card(bx - grow, by - grow, cell + grow * 2, cellH + grow * 2, 9, worn);
            Identifier thumb = CosmeticPreview.thumbnail(m);
            if (thumb != null) {
                ui.g.blit(RenderPipelines.GUI_TEXTURED, thumb, bx + 4, by + 3, 0f, 0f, cell - 8, cell - 8,
                        64, 64, 64, 64);
            }
            ui.textCentered(ui.fit(m.name(), cell - 6), bx + cell / 2, by + cellH - 11, worn ? Ui.TEXT : Ui.DIM);
            if (worn) Draw.round(ui.g, bx + cell - 9, by + 3, 6, 6, 3, Ui.OK);
            boolean locked = category.requiresPremium() && !dev.nebula.client.runtime.PremiumLicense.isActive();
            if (locked) ui.textCentered("Premium", bx + cell / 2, by + 3, Ui.DIM);
            if (ui.click(bx, by, cell, cellH)) {
                if (locked) {
                    st.toast("Aktifkan Nebula Premium untuk memakai kosmetik ini.", true);
                    continue;
                }
                CosmeticManager.select(m.id());
                CosmeticManager.setEnabled(m.id(), !worn);
                if (!worn && !cfg.cosmeticsEnabled) {
                    cfg.cosmeticsEnabled = true;
                    if (cfg.autoSave) NebulaConfig.save();
                }
                unsaved = true;
                CosmeticPreview.resetView(category);
            }
        }
        int end = top + ((list.size() + cols - 1) / cols) * (cellH + gap) + 4;

        CosmeticModel m = CosmeticManager.enabledModel(category);
        if (m != null) {
            int bw = w - 6;
            if (ui.button("cos:adjust", x, end, bw, 20, adjust ? "Hide position settings" : "Adjust position and size",
                    false)) adjust = !adjust;
            end += 25;
            if (adjust) {
                CosmeticTransform t = CosmeticManager.transformOf(m.id());
                String[] names = {"Left / right", "Up / down", "Front / back", "Size", "Rotate X", "Rotate Y",
                        "Rotate Z"};
                for (int k = 0; k < names.length; k++) end = row(ui, "cos:row" + k, names[k], x, end, bw, t, k);
                if (ui.button("cos:reset", x, end, bw, 20, "Reset", false)) {
                    CosmeticManager.resetPosition(m.id());
                    CosmeticManager.resetScale(m.id());
                    CosmeticManager.resetRotation(m.id());
                    unsaved = true;
                }
                end += 25;
            }
        }
        ui.endScroll(id, x, cy, w, viewH, end);
    }

    /** kind: 0..2 position X/Y/Z (0.01 block), 3 scale (0.01), 4..6 rotation (1 degree). */
    private static int row(Ui ui, String id, String label, int x, int y, int w, CosmeticTransform t, int kind) {
        float v = switch (kind) {
            case 0 -> t.x;
            case 1 -> t.y;
            case 2 -> t.z;
            case 3 -> t.scale;
            case 4 -> t.rotX;
            case 5 -> t.rotY;
            default -> t.rotZ;
        };
        boolean rot = kind >= 4, scale = kind == 3;
        float unit = rot ? 1f : 100f;
        int min = rot ? -180 : scale ? 5 : -100;
        int max = rot ? 180 : scale ? 250 : 100;
        int cur = Math.max(min, Math.min(max, Math.round(v * unit)));
        ui.text(label, x + 2, y, Ui.TEXT);
        ui.textRight(rot ? cur + "°" : String.format(Locale.ROOT, "%.2f", v), x + w - 2, y, Ui.DIM);
        int nv = ui.slider(id, x + 4, y + 11, w - 8, cur, min, max);
        if (nv != cur) {
            float f = nv / unit;
            switch (kind) {
                case 0 -> t.x = f;
                case 1 -> t.y = f;
                case 2 -> t.z = f;
                case 3 -> t.scale = f;
                case 4 -> t.rotX = f;
                case 5 -> t.rotY = f;
                default -> t.rotZ = f;
            }
            unsaved = true;
        }
        return y + 30;
    }
}
