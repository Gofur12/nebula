package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;
import dev.nebulamusicmusic.gui.SettingRow;
import dev.nebulamusicmusic.gui.SettingsBridge;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.util.List;

/** Tab "Setelan" di halaman Music: seluruh setelan lama, digambar dengan komponen Nebula. */
final class MusicSettings {
    private static final String[] SUB = {"Cepat", "Lirik", "Gaya", "Tambahan", "Tersimpan"};
    private static int sub = 1;
    /** Aksi yang bisa mengganti layar dijalankan sesudah frame selesai digambar. */
    private static Runnable pending;

    static {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Runnable task = pending;
            pending = null;
            if (task != null) task.run();
        });
    }

    private MusicSettings() {}

    static int render(Ui ui, UiState st, int x, int y, int w, int viewTop, int viewBottom) {
        int perRow = w >= 300 ? SUB.length : 3;
        int bw = (w - (perRow - 1) * 3) / perRow;
        for (int i = 0; i < SUB.length; i++) {
            if (ui.button("mset:sub:" + i, x + (i % perRow) * (bw + 3), y + (i / perRow) * 20, bw, 17, SUB[i], sub == i))
                sub = i;
        }
        y += ((SUB.length + perRow - 1) / perRow) * 20 + 3;

        List<SettingRow> rows = SettingsBridge.rows(sub);
        for (int i = 0; i < rows.size(); i++) {
            y = row(ui, rows.get(i), "mset:" + sub + ":" + i, x, y, w, viewTop, viewBottom);
        }
        return y;
    }

    private static int row(Ui ui, SettingRow r, String id, int x, int y, int w, int viewTop, int viewBottom) {
        switch (r.type) {
            case SECTION -> {
                return ui.section(r.label, x, y + 5, w);
            }
            case GAP -> {
                return y + 6;
            }
            case TOGGLE -> {
                int h = r.desc == null ? 23 : 33;
                boolean on = r.bool.getAsBoolean();
                ui.card(x, y, w, h, 8, false);
                ui.text(ui.fit(r.label, w - 44), x + 7, y + 6, Ui.TEXT);
                if (r.desc != null) ui.text(ui.fit(r.desc, w - 44), x + 7, y + 20, Ui.DIM);
                boolean next = ui.toggle(id, x + w - 32, y + (h - 16) / 2, on);
                if (next != on) r.setBool.accept(next);
                return y + h + 3;
            }
            case SLIDER -> {
                ui.card(x, y, w, 37, 8, false);
                double value = r.value.getAsDouble();
                String shown = r.format.apply(value);
                ui.text(ui.fit(r.label, w - ui.tw(shown) - 20), x + 7, y + 6, Ui.TEXT);
                ui.text(shown, x + w - ui.tw(shown) - 7, y + 6, Ui.DIM);
                int steps = Math.max(1, (int) Math.round((r.max - r.min) / r.step));
                int current = Math.max(0, Math.min(steps, (int) Math.round((value - r.min) / r.step)));
                int next = ui.slider(id, x + 9, y + 18, w - 18, current, 0, steps);
                if (next != current) r.setValue.accept(r.min + next * r.step);
                return y + 40;
            }
            case CHOICE, CHIPS -> {
                int selected = r.number.getAsInt();
                if (!r.label.isEmpty()) {
                    ui.text(ui.fit(r.label, w - 56), x + 3, y + 4, Ui.TEXT);
                    if (r.reset != null && ui.button(id + ":reset", x + w - 48, y, 48, 15, "Reset", false))
                        r.reset.run();
                    y += 18;
                }
                int widest = 24;
                for (String option : r.options) widest = Math.max(widest, ui.tw(option) + 14);
                int cols = Math.max(1, Math.min(r.options.length, (w + 3) / (Math.min(widest, 110) + 3)));
                int cell = (w - (cols - 1) * 3) / cols;
                for (int i = 0; i < r.options.length; i++) {
                    int bx = x + (i % cols) * (cell + 3), by = y + (i / cols) * 20;
                    if (ui.button(id + ":" + i, bx, by, cell, 17, ui.fit(r.options[i], cell - 6), selected == i))
                        r.setNumber.accept(i);
                    if (r.palette != null && i < r.palette.length)
                        Draw.round(ui.g, bx + 4, by + 13, cell - 8, 2, 1, 0xFF000000 | r.palette[i]);
                }
                return y + ((r.options.length + cols - 1) / cols) * 20 + 3;
            }
            case COLORS -> {
                int selected = r.number.getAsInt();
                ui.text(ui.fit(r.label, w - 6), x + 3, y + 3, Ui.TEXT);
                y += 16;
                int count = r.palette.length + (r.defaultDot ? 1 : 0);
                int cols = Math.max(1, w / 19);
                for (int i = 0; i < count; i++) {
                    int value = r.defaultDot ? (i == 0 ? 0 : r.palette[i - 1]) : r.palette[i];
                    boolean def = r.defaultDot && i == 0;
                    boolean on = def ? selected == 0 : (selected | 0xFF000000) == (value | 0xFF000000);
                    int cx = x + (i % cols) * 19, cy = y + (i / cols) * 19;
                    if (on) Draw.round(ui.g, cx, cy, 17, 17, 8, ui.accent());
                    Draw.round(ui.g, cx + 2, cy + 2, 13, 13, 6, def ? 0xFF3A3450 : 0xFF000000 | value);
                    if (def) ui.textCentered("A", cx + 9, cy + 5, 0xFFF4EEFF);
                    if (ui.click(cx, cy, 18, 18)) r.setNumber.accept(value);
                }
                return y + ((count + cols - 1) / cols) * 19 + 3;
            }
            case PICKER -> {
                ui.card(x, y, w, 40, 8, false);
                ui.text(ui.fit(r.label, w - 14), x + 7, y + 5, Ui.TEXT);
                if (ui.button(id + ":prev", x + 5, y + 19, 22, 17, "<", false)) r.previous.run();
                ui.textCentered(ui.fit(r.text.get(), w - 112), x + w / 2 - 14, y + 24, Ui.DIM);
                if (ui.button(id + ":next", x + w - 79, y + 19, 22, 17, ">", false)) r.next.run();
                if (r.reset != null && ui.button(id + ":reset", x + w - 53, y + 19, 48, 17, "Reset", false))
                    r.reset.run();
                return y + 43;
            }
            case BUTTON -> {
                String button = r.text.get();
                int bw = Math.min(w / 2, Math.max(48, ui.tw(button) + 16));
                ui.card(x, y, w, 25, 8, false);
                ui.text(ui.fit(r.label, w - bw - 18), x + 7, y + 8, Ui.TEXT);
                if (ui.button(id, x + w - bw - 4, y + 4, bw, 17, ui.fit(button, bw - 6), false)) pending = r.action;
                return y + 28;
            }
            case TEXT -> {
                ui.text(ui.fit(r.label, w - 6), x + 3, y + 3, Ui.TEXT);
                String value = r.text.get() == null ? "" : r.text.get();
                StringBuilder buffer = ui.textField(id, x, y + 15, w, 18, r.subText.get());
                if (id.equals(ui.focusText)) {
                    if (!buffer.toString().equals(value)) r.setText.accept(buffer.toString());
                } else {
                    buffer.setLength(0);
                    buffer.append(value);
                }
                return y + 37;
            }
            case INFO -> {
                return ui.paragraph(r.text.get(), x + 3, y + 2, w - 6, Ui.DIM) + 3;
            }
            case STATUS -> {
                ui.card(x, y, w, 30, 8, false);
                ui.text(ui.fit(r.text.get(), w - 14), x + 7, y + 5, Ui.TEXT);
                String line = r.subText.get();
                if (line != null) ui.text(ui.fit(line, w - 14), x + 7, y + 18, Ui.DIM);
                return y + 33;
            }
            case CUSTOM -> {
                int h = Math.max(1, Math.round(r.height.apply((float) w)));
                if (y + h >= viewTop && y <= viewBottom) {
                    r.painter.paint(ui.g, x, y, w, h, ui.mouseX(), ui.mouseY());
                    if (ui.rawClick(x, y, w, h)) r.clicker.click(ui.clickX(), ui.clickY(), x, y, w, h);
                }
                return y + h + 3;
            }
        }
        return y;
    }
}
