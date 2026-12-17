# Modul Animated Panorama (Nebula Client)

Isi:
- `src/main/java/com/nebula/client/visual/AnimatedPanorama.java` : logika modul
- `src/main/java/com/nebula/client/mixin/ScreenPanoramaMixin.java` : mengganti panorama title screen
- `src/main/resources/assets/nebula/textures/panorama/f000..f059.png` : 60 frame animasi (loop 10 dtk, 800x400, PNG 256 warna)

## Cara integrasi
1. Salin folder `src` ke proyek (gabung dengan yang sudah ada). Sesuaikan nama package `com.nebula.client` dan `MOD_ID` ("nebula") dengan proyekmu. Folder assets harus memakai namespace yang sama dengan MOD_ID.
2. Daftarkan mixin `ScreenPanoramaMixin` ke file `*.mixins.json` (di bagian `"client": [...]`).
3. Panggil `AnimatedPanorama.init()` sekali saat client init (boleh dilewati).
4. Hubungkan `enabled`, `animFps`, `panDegPerSec`, `zoom` ke toggle/slider di Visual Hub dan Config Manager. Panggil `AnimatedPanorama.reset()` saat toggle diubah.
5. Build lewat GitHub Actions seperti biasa.

## Cara kerja
Menggambar panorama equirect penuh (tampilan seperti fotonya) yang di-pan pelan, dan dua frame berurutan dicampur (cross-fade) di setiap frame render, sehingga geraknya halus di 60 fps (kalau device mencapai 60 fps). Awan, gas magenta, inti, dan bintang bergerak sendiri-sendiri di dalam frame. Kalau frame gagal dimuat, modul mematikan dirinya dan panorama vanilla / resource pack dipakai lagi.

## Kalau compile / mixin error
Baris bertanda `[VERSI]` adalah API Minecraft yang paling mungkin berubah di 1.21.11
(Identifier vs ResourceLocation, konstruktor DynamicTexture, blit dengan region, nama method renderPanorama).
Kirim pesan errornya, nanti kuperbaiki.

Catatan: ini pan datar (silindris), bukan rotasi kubus 3D seperti panorama vanilla, tapi tampilannya mirip dan ringan untuk Mobile GLUES.
