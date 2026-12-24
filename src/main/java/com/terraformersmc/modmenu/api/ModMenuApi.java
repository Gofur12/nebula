package com.terraformersmc.modmenu.api;

/** Compile-time stub of Mod Menu's ModMenuApi. Excluded from the built jar. */
public interface ModMenuApi {
    default ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> null;
    }
}
