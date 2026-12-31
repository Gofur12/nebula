package dev.nebulamusicmusic.gui;

import net.minecraft.class_310;
import net.minecraft.class_437;

final class ClientNav {
    private ClientNav() {}

    static void openMusic(class_437 parent, int tab) {
        ClientPages.Music factory = ClientPages.music;
        Object screen = factory == null ? null : factory.create(parent, tab);
        class_310.method_1551().method_1507(screen == null ? parent : (class_437)screen);
    }
}
