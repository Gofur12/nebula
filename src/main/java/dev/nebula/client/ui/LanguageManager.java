package dev.nebula.client.ui;

import java.util.Map;

/** Lightweight client UI translations. Unknown strings remain in English as a safe fallback. */
public final class LanguageManager {
    public record Language(String id, String label) {}

    public static final Language[] LANGUAGES = {
            new Language("en_us", "English"),
            new Language("id_id", "Bahasa Indonesia"),
            new Language("es_es", "Español")
    };

    private static final Map<String, String> ID = Map.ofEntries(
            Map.entry("Main Menu", "Menu Utama"), Map.entry("Home", "Beranda"),
            Map.entry("Renderer", "Renderer"), Map.entry("Visual", "Visual"),
            Map.entry("Combat HUD", "HUD Pertarungan"), Map.entry("Movement", "Pergerakan"),
            Map.entry("Player", "Pemain"), Map.entry("Performance", "Performa"),
            Map.entry("HUD Editor", "Editor HUD"), Map.entry("Auto", "Otomatis"),
            Map.entry("Macro", "Makro"), Map.entry("PvP", "PvP"),
            Map.entry("Config Manager", "Pengelola Konfigurasi"), Map.entry("Settings", "Pengaturan"),
            Map.entry("About", "Tentang"), Map.entry("Keybind", "Tombol Pintas"),
            Map.entry("Theme", "Tema"), Map.entry("Font", "Jenis Huruf"),
            Map.entry("Liquid Glass", "Liquid Glass"), Map.entry("Interface", "Antarmuka"),
            Map.entry("Minecraft Menus", "Menu Minecraft"), Map.entry("Reset", "Atur Ulang"),
            Map.entry("Language", "Bahasa"), Map.entry("Choose the language used by the Nebula interface.", "Pilih bahasa yang digunakan antarmuka Nebula."),
            Map.entry("Glow", "Cahaya"), Map.entry("Background", "Latar Belakang"),
            Map.entry("Accent", "Aksen"), Map.entry("Gradient", "Gradien"),
            Map.entry("Preview", "Pratinjau"), Map.entry("Live", "Langsung"),
            Map.entry("Save Theme", "Simpan Tema"), Map.entry("Saved", "Tersimpan"),
            Map.entry("Custom theme saved", "Tema kustom tersimpan"), Map.entry("Revert", "Kembalikan"),
            Map.entry("Blur Strength", "Kekuatan Blur"), Map.entry("Frost Strength", "Kekuatan Frost"),
            Map.entry("Chromatic Aberration", "Aberasi Kromatik"), Map.entry("Edge Distortion", "Distorsi Tepi"),
            Map.entry("UI Roundness", "Kebulatan UI"), Map.entry("UI Squareness", "Kesikuan UI"),
            Map.entry("Transparency", "Transparansi"),
            Map.entry("Glass Strength", "Kekuatan Kaca"), Map.entry("Glow Intensity", "Intensitas Cahaya"),
            Map.entry("Glossy highlight", "Sorotan mengilap"), Map.entry("Animations", "Animasi"),
            Map.entry("Animation Speed", "Kecepatan Animasi"), Map.entry("Adaptive UI Effects", "Efek UI Adaptif"),
            Map.entry("Animation FPS Target", "Target FPS Animasi"), Map.entry("Effects Quality", "Kualitas Efek"),
            Map.entry("Low", "Rendah"), Map.entry("Medium", "Sedang"), Map.entry("High", "Tinggi"),
            Map.entry("Sound", "Suara"), Map.entry("Sound Volume", "Volume Suara"),
            Map.entry("Module Sounds", "Suara Modul"), Map.entry("Module Notifications", "Notifikasi Modul"),
            Map.entry("Auto Save Settings", "Simpan Pengaturan Otomatis"), Map.entry("Enable HUD", "Aktifkan HUD"),
            Map.entry("Nebula Title Screen", "Layar Judul Nebula"), Map.entry("Style Minecraft Menus", "Gaya Menu Minecraft"), Map.entry("Click again to confirm", "Klik lagi untuk konfirmasi"),
            Map.entry("Reset Settings", "Atur Ulang Pengaturan"), Map.entry("Settings reset", "Pengaturan diatur ulang"),
            Map.entry("Reset Panel Position", "Atur Ulang Posisi Panel"), Map.entry("Panel position reset", "Posisi panel diatur ulang"),
            Map.entry("Search...  (type a page name)", "Cari... (ketik nama halaman)"),
            Map.entry("Open", "Buka"), Map.entry("Ready", "Siap"), Map.entry("Placeholder", "Belum tersedia"),
            Map.entry("Coming", "Segera hadir"), Map.entry("Close", "Tutup"),
            Map.entry("Cosmetics, custom sky and visual effects", "Kosmetik, langit kustom, dan efek visual"),
            Map.entry("Overview of your Nebula setup", "Ringkasan pengaturan Nebula"),
            Map.entry("Theme, font, glass, scale and keys", "Tema, font, kaca, skala, dan tombol"),
            Map.entry("Renderer and HUD preferences", "Preferensi renderer dan HUD"),
            Map.entry("Mod Menu mode  -  fixed layout", "Mode Mod Menu - tata letak tetap"),
            Map.entry("Esc / key to close", "Esc / tombol untuk menutup"),
            Map.entry("Scroll or drag to turn  -  Enter to open", "Gulir atau geser - Enter untuk membuka"),
            Map.entry("Return to the launch screen", "Kembali ke layar utama"),
            Map.entry("Combat counters and visual indicators", "Penghitung pertarungan dan indikator visual"),
            Map.entry("Movement indicators and options", "Indikator dan opsi pergerakan"),
            Map.entry("Player HUD preferences", "Preferensi HUD pemain"),
            Map.entry("Performance presets and live monitor", "Preset performa dan pemantau langsung"),
            Map.entry("Build and tune your in-game layout", "Atur tata letak dalam game"),
            Map.entry("Trigger Bot, Auto Farm and Auto Mining (Server Policy Gate)", "Trigger Bot, Auto Farm, dan Auto Mining (Aturan Server)"),
            Map.entry("Hotbar macros (Server Policy Gate)", "Makro hotbar (Aturan Server)"),
            Map.entry("Auras, traps, bow and gear modules (Server Policy Gate)", "Aura, jebakan, busur, dan perlengkapan (Aturan Server)"),
            Map.entry("Save, load and manage profiles", "Simpan, muat, dan kelola profil"),
            Map.entry("Version and credits", "Versi dan kredit"),
            Map.entry("Change the open / close key", "Ubah tombol buka / tutup"),
            Map.entry("Search...", "Cari..."), Map.entry("fallback", "cadangan"),
            Map.entry("active", "aktif"), Map.entry("OFF: solid dark surfaces", "MATI: tampilan gelap solid"),
            Map.entry("Blur uses a light frosted fallback (no shader).", "Blur memakai efek buram ringan (tanpa shader)."),
            Map.entry("Sounds follow the selected theme.", "Suara mengikuti tema yang dipilih."),
            Map.entry("Language:", "Bahasa:"),
            Map.entry("Digital dimension", "Dimensi digital"),
            Map.entry("Neon grid floor · circuit traces · purple horizon", "Lantai grid neon · jalur sirkuit · horizon ungu"),
            Map.entry("Landing impact effect", "Efek benturan saat mendarat"),
            Map.entry("Custom Sky", "Langit Kustom"), Map.entry("Cyberspace", "Cyberspace"),
            Map.entry("Cosmetic", "Kosmetik"), Map.entry("Shockwave", "Gelombang Kejut")
    );

    private static final Map<String, String> ES = Map.ofEntries(
            Map.entry("Main Menu", "Menú principal"), Map.entry("Home", "Inicio"),
            Map.entry("Renderer", "Renderizador"), Map.entry("Visual", "Visual"),
            Map.entry("Combat HUD", "HUD de combate"), Map.entry("Movement", "Movimiento"),
            Map.entry("Player", "Jugador"), Map.entry("Performance", "Rendimiento"),
            Map.entry("HUD Editor", "Editor HUD"), Map.entry("Auto", "Automático"),
            Map.entry("Macro", "Macro"), Map.entry("Config Manager", "Gestor de configuración"),
            Map.entry("Settings", "Ajustes"), Map.entry("About", "Acerca de"),
            Map.entry("Keybind", "Teclas"), Map.entry("Theme", "Tema"),
            Map.entry("Font", "Fuente"), Map.entry("Interface", "Interfaz"),
            Map.entry("Language", "Idioma"), Map.entry("Choose the language used by the Nebula interface.", "Elige el idioma de la interfaz de Nebula."),
            Map.entry("Glow", "Brillo"), Map.entry("Background", "Fondo"),
            Map.entry("Accent", "Acento"), Map.entry("Gradient", "Degradado"),
            Map.entry("Preview", "Vista previa"), Map.entry("Save Theme", "Guardar tema"),
            Map.entry("Saved", "Guardado"), Map.entry("Revert", "Revertir"),
            Map.entry("Animations", "Animaciones"), Map.entry("Animation Speed", "Velocidad de animación"),
            Map.entry("Sound", "Sonido"), Map.entry("Sound Volume", "Volumen"),
            Map.entry("Effects Quality", "Calidad de efectos"), Map.entry("Low", "Baja"),
            Map.entry("Medium", "Media"), Map.entry("High", "Alta"),
            Map.entry("Reset", "Restablecer"), Map.entry("Reset Settings", "Restablecer ajustes"),
            Map.entry("Open", "Abrir"), Map.entry("Ready", "Listo"),
            Map.entry("Search...  (type a page name)", "Buscar... (escribe una página)"),
            Map.entry("Return to the launch screen", "Volver a la pantalla principal"),
            Map.entry("Overview of your Nebula setup", "Resumen de tu configuración de Nebula"),
            Map.entry("Renderer and HUD preferences", "Preferencias de renderizado y HUD"),
            Map.entry("Cosmetics, custom sky and visual effects", "Cosméticos, cielo personalizado y efectos visuales"),
            Map.entry("Combat counters and visual indicators", "Contadores de combate e indicadores visuales"),
            Map.entry("Movement indicators and options", "Indicadores y opciones de movimiento"),
            Map.entry("Player HUD preferences", "Preferencias del HUD del jugador"),
            Map.entry("Performance presets and live monitor", "Perfiles de rendimiento y monitor en vivo"),
            Map.entry("Build and tune your in-game layout", "Diseña y ajusta tu interfaz del juego"),
            Map.entry("Save, load and manage profiles", "Guardar, cargar y administrar perfiles"),
            Map.entry("Version and credits", "Versión y créditos"),
            Map.entry("Change the open / close key", "Cambiar la tecla de abrir / cerrar"),
            Map.entry("Liquid Glass", "Cristal líquido"), Map.entry("Frost Strength", "Intensidad de escarcha"),
            Map.entry("Chromatic Aberration", "Aberración cromática"), Map.entry("Edge Distortion", "Distorsión de bordes"),
            Map.entry("UI Roundness", "Redondez de la interfaz"), Map.entry("UI Squareness", "Angularidad de la interfaz"),
            Map.entry("Transparency", "Transparencia"),
            Map.entry("Glow Intensity", "Intensidad del brillo")
    );

    private LanguageManager() {}

    public static String translate(String language, String text) {
        if (text == null || language == null || language.equals("en_us")) return text;
        return switch (language) {
            case "id_id" -> ID.getOrDefault(text, text);
            case "es_es" -> ES.getOrDefault(text, text);
            default -> text;
        };
    }

    public static boolean isSupported(String id) {
        for (Language language : LANGUAGES) if (language.id().equals(id)) return true;
        return false;
    }
}
