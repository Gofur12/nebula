package dev.nebula.client.runtime;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Optional Baritone settings adapter. Baritone is deliberately not a hard dependency:
 * when present, this exposes its live setting values and delegates persistence to SettingsUtil.
 */
public final class BaritoneSettings {
    public record Value(String name, String type, Object value, Object defaultValue) {}
    private BaritoneSettings() {}

    private static Object settings() {
        try {
            Class<?> api = Class.forName("baritone.api.BaritoneAPI");
            return api.getMethod("getSettings").invoke(null);
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }

    public static boolean isAvailable() { return settings() != null; }

    public static Map<String, Value> snapshot() {
        Map<String, Value> result = new LinkedHashMap<>();
        Object settings = settings();
        if (settings == null) return result;
        for (Field field : settings.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) continue;
            try {
                field.setAccessible(true);
                Object wrapper = field.get(settings);
                if (wrapper == null || !wrapper.getClass().getName().contains("Setting")) continue;
                Field valueField = wrapper.getClass().getField("value");
                Field defaultField = wrapper.getClass().getField("defaultValue");
                Object value = valueField.get(wrapper);
                Object def = defaultField.get(wrapper);
                result.put(field.getName(), new Value(field.getName(),
                        value == null ? "null" : value.getClass().getSimpleName(), value, def));
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        return result;
    }

    public static boolean set(String name, Object value) {
        Object settings = settings();
        if (settings == null || name == null || value == null) return false;
        try {
            Field field = settings.getClass().getDeclaredField(name);
            field.setAccessible(true);
            Object wrapper = field.get(settings);
            Field valueField = wrapper.getClass().getField("value");
            Object current = valueField.get(wrapper);
            Object converted = convert(value, current == null ? value.getClass() : current.getClass());
            if (converted == null) return false;
            valueField.set(wrapper, converted);
            return true;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return false;
        }
    }

    private static Object convert(Object value, Class<?> type) {
        try {
            if (type.isInstance(value)) return value;
            String s = String.valueOf(value);
            if (type == Boolean.class || type == boolean.class) return Boolean.parseBoolean(s);
            if (type == Integer.class || type == int.class) return Integer.parseInt(s);
            if (type == Long.class || type == long.class) return Long.parseLong(s);
            if (type == Double.class || type == double.class) return Double.parseDouble(s);
            if (type == Float.class || type == float.class) return Float.parseFloat(s);
            if (type == String.class) return s;
        } catch (RuntimeException ignored) { }
        return null;
    }

    public static boolean save() {
        Object settings = settings();
        if (settings == null) return false;
        try {
            Class<?> util = Class.forName("baritone.api.utils.SettingsUtil");
            for (Method method : util.getMethods()) {
                if (method.getName().equals("save") && method.getParameterCount() == 1) {
                    method.invoke(null, settings);
                    return true;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return false;
    }
}
