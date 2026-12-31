package dev.nebulamusicmusic.gui;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** Satu baris setelan musik dalam bentuk netral, digambar oleh UI Nebula Client. */
public final class SettingRow {
    public enum Type { SECTION, GAP, TOGGLE, SLIDER, CHOICE, CHIPS, COLORS, PICKER, BUTTON, TEXT, INFO, STATUS, CUSTOM }

    public interface Painter {
        /** graphics = GuiGraphics; koordinat dalam ruang UI pemanggil. */
        void paint(Object graphics, float x, float y, float w, float h, double mouseX, double mouseY);
    }

    public interface Clicker {
        boolean click(double mouseX, double mouseY, float x, float y, float w, float h);
    }

    public final Type type;
    public String label = "";
    public String desc;
    public BooleanSupplier bool;
    public Consumer<Boolean> setBool;
    public IntSupplier number;
    public IntConsumer setNumber;
    public String[] options;
    public int[] palette;
    public boolean defaultDot;
    public double min, max, step;
    public DoubleSupplier value;
    public DoubleConsumer setValue;
    public DoubleFunction<String> format;
    public Supplier<String> text;
    public Supplier<String> subText;
    public Consumer<String> setText;
    public Runnable action, previous, next, reset;
    public Painter painter;
    public Clicker clicker;
    public java.util.function.Function<Float, Float> height;

    SettingRow(Type type) {
        this.type = type;
    }
}
