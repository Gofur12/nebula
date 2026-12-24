package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.cosmetic.CosmeticCategory;
import dev.nebula.client.cosmetic.CosmeticConfigManager;
import dev.nebula.client.cosmetic.CosmeticManager;
import dev.nebula.client.cosmetic.CosmeticModel;
import dev.nebula.client.cosmetic.CosmeticPreview;
import dev.nebula.client.cosmetic.CosmeticRaster;
import dev.nebula.client.cosmetic.CosmeticTransform;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Cosmetic page: categories, model list, live 3D preview with mouse editing, XYZ / scale / rotation
 * sliders and the Save / Load / Delete / Cancel / Apply config controls. It only uses the existing
 * Nebula components ({@link Ui}), so it matches the rest of the UI in both layouts.
 */
public final class CosmeticEditorPage {
    private static final SimpleDateFormat DATE = new SimpleDateFormat("MMM d, yyyy HH:mm");
    private static final String[] PLANES = {"X / Y", "X / Z", "Z / Y"};

    private static boolean editing;
    private static CosmeticCategory category;
    private static boolean mouseEdit;
    private static int plane;

    private static boolean dragging;
    private static double lastX, lastY;
    private static int pvX, pvY, pvW, pvH;

    private static List<CosmeticConfigManager.Saved> cache;
    private static long cacheAt;

    private CosmeticEditorPage() {}

    /** Called by the screen when it closes: the next open takes a fresh Cancel snapshot. */
    public static void onClosed() {
        editing = false;
        dragging = false;
        pvW = 0;
    }

    private static List<CosmeticConfigManager.Saved> saved(boolean force) {
        long now = System.currentTimeMillis();
        if (force || cache == null || now - cacheAt > 1500) {
            cache = CosmeticConfigManager.list();
            cacheAt = now;
        }
        return cache;
    }

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        if (!editing) {
            CosmeticManager.beginEditing();
            editing = true;
            CosmeticModel sel = CosmeticManager.find(CosmeticManager.selectedId());
            category = sel != null ? sel.category() : CosmeticCategory.TEDDY;
            CosmeticPreview.resetView(category);
        }
        CosmeticModel sel = CosmeticManager.find(CosmeticManager.selectedId());
        if (sel != null && sel.category() != category) {
            List<CosmeticModel> inCat = CosmeticManager.modelsOf(category);
            sel = inCat.isEmpty() ? null : inCat.get(0);
            if (sel != null) CosmeticManager.select(sel.id());
        }

        // wheel zoom over the preview (must run before the scroll area claims the wheel)
        if (pvW > 0) {
            double wheel = ui.takeWheel(pvX, pvY, pvW, pvH);
            if (wheel != 0) zoom(wheel > 0 ? 1.15f : 1f / 1.15f);
        }

        String id = "scroll:cosmetic";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = top + 2;
        NebulaConfig cfg = ui.cfg;

        // ---- status
        ui.card(px, cy, pw, 26, 8, CosmeticManager.dirty());
        ui.text("Show cosmetics", px + 8, cy + 9, Ui.TEXT);
        String chip = CosmeticManager.dirty() ? "Unsaved changes" : "Applied";
        ui.chip(chip, px + pw - 29 - 6 - ui.tw(chip) - 12, cy + 4, CosmeticManager.dirty());
        boolean on = ui.toggle("cos:master", px + pw - 29, cy + 5, cfg.cosmeticsEnabled);
        if (on != cfg.cosmeticsEnabled) {
            cfg.cosmeticsEnabled = on;
            if (cfg.autoSave) NebulaConfig.save();
        }
        cy += 32;

        if (CosmeticManager.models().isEmpty()) {
            cy = ui.paragraph("No cosmetic models were loaded. Put cosmetic JSON files in "
                    + "config/nebulaclient/cosmetics/models/<Category>/.", px, cy, pw, Ui.ERROR);
            cy = problems(ui, px, cy, pw);
            ui.endScroll(id, x, y, w, h, cy);
            return;
        }

        // ---- categories
        cy = ui.section("Cosmetic categories", px, cy, pw);
        CosmeticCategory[] cats = CosmeticCategory.values();
        int perRow = pw >= 300 ? 4 : 2, gap = 4, bw = (pw - gap * (perRow - 1)) / perRow;
        for (int i = 0; i < cats.length; i++) {
            int bx = px + (i % perRow) * (bw + gap), by = cy + (i / perRow) * 25;
            String label = cats[i].label + " (" + CosmeticManager.modelsOf(cats[i]).size() + ")";
            if (ui.button("cos:cat:" + i, bx, by, bw, 21, label, cats[i] == category)) {
                category = cats[i];
                List<CosmeticModel> list = CosmeticManager.modelsOf(category);
                if (!list.isEmpty()) CosmeticManager.select(list.get(0).id());
                CosmeticPreview.resetView(category);
            }
        }
        cy += ((cats.length + perRow - 1) / perRow) * 25 + 4;

        sel = CosmeticManager.find(CosmeticManager.selectedId());
        if (sel == null) {
            ui.paragraph("This category has no cosmetics.", px, cy, pw, Ui.DIM);
            ui.endScroll(id, x, y, w, h, cy + 20);
            return;
        }
        CosmeticTransform t = CosmeticManager.transformOf(sel.id());

        // ---- preview
        cy = ui.section("Cosmetic preview", px, cy, pw);
        int vh = Math.min(190, pw * 3 / 4);
        ui.card(px, cy, pw, vh, 10, false);
        CosmeticPreview.update(sel, t);
        if (CosmeticPreview.available()) {
            if (Draw.alpha >= 0.35f) {
                int[] box = CosmeticPreview.draw(ui.g, px + 2, cy + 2, pw - 4, vh - 4);
                handleDrag(ui, sel, t, px, cy, pw, vh, box[2]);
            }
        } else {
            ui.textCentered("Preview unavailable", px + pw / 2, cy + vh / 2 - 4, Ui.DIM);
        }
        pvX = px;
        pvY = cy;
        pvW = pw;
        pvH = vh;
        cy += vh + 4;
        ui.text(mouseEdit ? "Drag: move " + PLANES[plane] + "   Wheel: zoom" : "Drag: rotate view   Wheel: zoom",
                px + 2, cy, Ui.DIM);
        cy += ui.th() + 5;

        // mouse edit controls
        ui.card(px, cy, pw, 23, 7, mouseEdit);
        ui.text("Mouse edit mode", px + 8, cy + 7, Ui.TEXT);
        mouseEdit = ui.toggle("cos:mouse", px + pw - 29, cy + 4, mouseEdit);
        cy += 27;
        int qb = (pw - gap * 3) / 4;
        if (ui.button("cos:plane", px, cy, qb, 20, PLANES[plane], false)) plane = (plane + 1) % PLANES.length;
        if (ui.button("cos:zoomout", px + (qb + gap), cy, qb, 20, "Zoom -", false)) zoom(1f / 1.25f);
        if (ui.button("cos:zoomin", px + (qb + gap) * 2, cy, qb, 20, "Zoom +", false)) zoom(1.25f);
        if (ui.button("cos:view", px + (qb + gap) * 3, cy, qb, 20, "View", false)) CosmeticPreview.resetView(category);
        cy += 28;

        // ---- list
        List<CosmeticModel> list = CosmeticManager.modelsOf(category);
        cy = ui.section(category.label + " (" + list.size() + ")", px, cy, pw);
        for (CosmeticModel m : list) {
            boolean isSel = m.id().equals(sel.id());
            boolean enabled = CosmeticManager.isEnabled(m.id());
            ui.card(px, cy, pw, 22, 7, isSel);
            ui.text(ui.fit(m.name(), pw - (enabled ? 52 : 16)), px + 8, cy + 7, isSel ? Ui.TEXT : Ui.DIM);
            if (enabled) ui.chip("ON", px + pw - 34, cy + 3, true);
            if (ui.click(px, cy, pw, 22) && !isSel) {
                CosmeticManager.select(m.id());
                CosmeticPreview.resetView(category);
            }
            cy += 25;
        }
        cy += 4;

        // ---- selected cosmetic actions
        boolean enabled = CosmeticManager.isEnabled(sel.id());
        ui.card(px, cy, pw, 25, 8, enabled);
        ui.text(ui.fit(sel.name(), pw - 72), px + 8, cy + 8, Ui.TEXT);
        boolean en = ui.toggle("cos:enable", px + pw - 29, cy + 5, enabled);
        ui.textRight(enabled ? "Enabled" : "Disabled", px + pw - 35, cy + 8, enabled ? Ui.OK : Ui.DIM);
        if (en != enabled) CosmeticManager.setEnabled(sel.id(), en);
        cy += 29;
        if (ui.button("cos:select", px, cy, pw, 21, enabled ? "Selected - worn now" : "Select Cosmetic", !enabled)) {
            CosmeticManager.setEnabled(sel.id(), true);
            st.toast(sel.name() + " selected", false);
        }
        cy += 27;

        // ---- transform
        cy = ui.section("Position, size and rotation", px, cy, pw);
        cy = row(ui, "cos:px", "Position X (right +)", px, cy, pw, t, 0);
        cy = row(ui, "cos:py", "Position Y (up +)", px, cy, pw, t, 1);
        cy = row(ui, "cos:pz", "Position Z (forward +)", px, cy, pw, t, 2);
        cy = row(ui, "cos:sc", "Size / scale", px, cy, pw, t, 3);
        cy = row(ui, "cos:rx", "Rotation X", px, cy, pw, t, 4);
        cy = row(ui, "cos:ry", "Rotation Y", px, cy, pw, t, 5);
        cy = row(ui, "cos:rz", "Rotation Z", px, cy, pw, t, 6);
        int tb = (pw - gap * 2) / 3;
        if (ui.button("cos:rpos", px, cy, tb, 20, "Reset Position", false)) CosmeticManager.resetPosition(sel.id());
        if (ui.button("cos:rscale", px + tb + gap, cy, tb, 20, "Reset Scale", false)) CosmeticManager.resetScale(sel.id());
        if (ui.button("cos:rrot", px + (tb + gap) * 2, cy, tb, 20, "Reset Rotation", false)) CosmeticManager.resetRotation(sel.id());
        cy += 28;

        // ---- configs
        cy = ui.section("Cosmetic configs", px, cy, pw);
        StringBuilder name = ui.textField("cos:cfgname", px, cy, pw, 22, "Config name...");
        cy += 28;
        if (ui.button("cos:save", px, cy, tb, 21, "SAVE CONFIG", true)) {
            String err = CosmeticManager.saveConfig(name.toString());
            if (err == null) st.toast("Saved \"" + CosmeticConfigManager.sanitizeName(name.toString()) + "\"", false);
            else st.toast(err, true);
            saved(true);
        }
        if (ui.button("cos:apply", px + tb + gap, cy, tb, 21, "APPLY", true)) {
            String err = CosmeticManager.apply();
            if (err == null) st.toast("Cosmetics applied", false);
            else st.toast(err, true);
        }
        if (ui.button("cos:cancel", px + (tb + gap) * 2, cy, tb, 21, "CANCEL", false)) {
            CosmeticManager.cancel();
            CosmeticPreview.resetView(category);
            st.toast("Changes cancelled", false);
        }
        cy += 29;

        List<CosmeticConfigManager.Saved> configs = saved(false);
        cy = ui.section("Saved configs (" + configs.size() + ")", px, cy, pw);
        if (configs.isEmpty()) cy = ui.paragraph("No saved configs yet. Type a name and press SAVE CONFIG.", px, cy, pw, Ui.DIM);
        for (CosmeticConfigManager.Saved c : configs) {
            ui.card(px, cy, pw, 52, 10, false);
            ui.text(ui.fit(c.name(), pw - 20), px + 10, cy + 6, Ui.TEXT);
            ui.text(DATE.format(new Date(c.modified())), px + 10, cy + 18, Ui.DIM);
            int half = (pw - 24) / 2;
            if (ui.button("cos:load:" + c.name(), px + 10, cy + 30, half, 17, "LOAD", true)) {
                String err = CosmeticManager.loadConfig(c.name());
                if (err == null) {
                    CosmeticModel loaded = CosmeticManager.find(CosmeticManager.selectedId());
                    if (loaded != null) category = loaded.category();
                    CosmeticPreview.resetView(category);
                    st.toast("Loaded " + c.name(), false);
                } else st.toast(err, true);
            }
            String delId = "cos:delete:" + c.name();
            boolean armed = st.armed(delId);
            if (ui.button(delId, px + 14 + half, cy + 30, half, 17, armed ? "Confirm Delete" : "DELETE", armed)) {
                if (st.confirm(delId)) {
                    String err = CosmeticConfigManager.delete(c.name());
                    if (err == null) st.toast("Deleted " + c.name(), false);
                    else st.toast(err, true);
                    saved(true);
                }
            }
            cy += 57;
        }
        cy += 2;
        cy = ui.paragraph("APPLY keeps the current setup and saves it as the one used at startup. CANCEL returns to the "
                + "state from when this page was opened. Deleting a config never touches the cosmetic model files.",
                px, cy, pw, Draw.argb(0xA99BC7, 0.65f));
        cy = problems(ui, px, cy + 2, pw);
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static int problems(Ui ui, int px, int cy, int pw) {
        List<String> errs = CosmeticManager.errors();
        if (errs.isEmpty()) return cy;
        cy = ui.section("Load problems (" + errs.size() + ")", px, cy, pw);
        for (int i = 0; i < Math.min(3, errs.size()); i++) cy = ui.paragraph(errs.get(i), px, cy, pw, Ui.ERROR);
        return cy;
    }

    // ------------------------------------------------------------------ preview interaction

    private static void zoom(float factor) {
        CosmeticRaster r = CosmeticPreview.raster();
        r.zoom = CosmeticTransform.clamp(r.zoom * factor, 0.4f, 5f);
    }

    private static void handleDrag(Ui ui, CosmeticModel m, CosmeticTransform t, int px, int cy, int pw, int vh,
                                   int drawW) {
        // rawClick consumes the press, so the Nebula panel / scroll area never sees this drag
        if (ui.rawClick(px, cy, pw, vh)) {
            ui.activeId = "cos:preview";
            dragging = true;
            lastX = ui.mx;
            lastY = ui.my;
            return;
        }
        if (!dragging) return;
        if (!ui.mouseDown || !"cos:preview".equals(ui.activeId)) {
            dragging = false;
            return;
        }
        double dx = ui.mx - lastX, dy = ui.my - lastY;
        lastX = ui.mx;
        lastY = ui.my;
        if (dx == 0 && dy == 0) return;
        CosmeticRaster r = CosmeticPreview.raster();
        if (!mouseEdit) {
            r.yaw += (float) dx * 0.7f;
            r.pitch = CosmeticTransform.clamp(r.pitch + (float) dy * 0.5f, -80f, 80f);
            return;
        }
        // Convert the mouse movement (GUI px -> preview texture px) into blocks along the two chosen axes.
        float k = CosmeticRaster.W / (float) Math.max(1, drawW);
        float[] axisX = {-16f, 0f, 0f}, axisY = {0f, -16f, 0f}, axisZ = {0f, 0f, -16f};
        float[][] pair = plane == 0 ? new float[][] {axisX, axisY}
                : plane == 1 ? new float[][] {axisX, axisZ} : new float[][] {axisZ, axisY};
        float[] a = new float[2], b = new float[2];
        r.screenVector(pair[0][0], pair[0][1], pair[0][2], a);
        r.screenVector(pair[1][0], pair[1][1], pair[1][2], b);
        float[] d = CosmeticRaster.solve(a[0], a[1], b[0], b[1], (float) dx * k, (float) dy * k);
        if (d == null) return; // the two axes line up on screen from this angle; rotate the view first
        addAxis(t, plane == 2 ? 2 : 0, d[0]);
        addAxis(t, plane == 0 ? 1 : plane == 1 ? 2 : 1, d[1]);
    }

    private static void addAxis(CosmeticTransform t, int axis, float delta) {
        float lim = CosmeticTransform.MAX_POS;
        if (axis == 0) t.x = CosmeticTransform.clamp(t.x + delta, -lim, lim);
        else if (axis == 1) t.y = CosmeticTransform.clamp(t.y + delta, -lim, lim);
        else t.z = CosmeticTransform.clamp(t.z + delta, -lim, lim);
    }

    // ------------------------------------------------------------------ slider rows

    /** kind: 0..2 position X/Y/Z (0.01 block), 3 scale (0.01), 4..6 rotation (0.1 degree). */
    private static int row(Ui ui, String id, String label, int px, int cy, int pw, CosmeticTransform t, int kind) {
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
        float unit = rot ? 10f : 100f;
        int min = rot ? -1800 : scale ? 5 : -300;
        int max = rot ? 1800 : scale ? 400 : 300;
        int step = rot ? 5 : 1;
        int cur = Math.max(min, Math.min(max, Math.round(v * unit)));
        String text = rot ? String.format(Locale.ROOT, "%.1f°", v)
                : scale ? String.format(Locale.ROOT, "%.2fx", v) : String.format(Locale.ROOT, "%.2f", v);

        ui.text(label, px + 2, cy, Ui.TEXT);
        ui.textRight(text, px + pw - 2, cy, Ui.DIM);
        int by = cy + 11, bs = 17;
        int sw = pw - 8 - bs * 2 - 6;
        int nv = ui.slider(id, px + 4, by, sw, cur, min, max);
        if (ui.button(id + ":m", px + pw - bs * 2 - 3, by, bs, 16, "-", false)) nv = Math.max(min, cur - step);
        if (ui.button(id + ":p", px + pw - bs, by, bs, 16, "+", false)) nv = Math.min(max, cur + step);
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
        }
        return cy + 34;
    }
}
