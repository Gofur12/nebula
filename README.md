# Modul Custom Sky 3D (Nebula Client)

Isi:
- `src/main/java/com/nebula/client/visual/NebulaSky.java` : logika modul (bola 3D, 5 lapisan, animasi)
- `src/main/java/com/nebula/client/mixin/SkyRendererMixin.java` : hook render sky
- `src/main/resources/assets/nebula/textures/sky/` : cloud, gas, core, stars_a, stars_b (equirect 2048x1024, ±4 MB, sudah dipertajam)

## Integrasi
1. Salin `src` ke proyek. Sesuaikan package `com.nebula.client` dan `MOD_ID` ("nebula"); namespace folder assets harus sama dengan MOD_ID.
2. Daftarkan `SkyRendererMixin` di `*.mixins.json` (bagian `"client"`).
3. Hubungkan `enabled`, `brightness`, `speed`, `hideVanillaSky` ke toggle/slider di Visual Hub (halaman Custom Sky) dan Config Manager.
4. Build lewat GitHub Actions.

## Cara kerja
Foto dipisah jadi lapisan alpha: awan gelap (dasar), gas magenta, tiga inti terang, dan bintang (dua kelompok dengan kedipan berbeda). Digambar sebagai bola mengelilingi kamera. Di posisi diam kelima lapisan menyusun ulang foto asli. Saat animasi, gas dan awan bergeser berlawanan arah maksimal sekitar 2,5 derajat (dibatasi, jadi bentuk tetap seperti foto), gas berdenyut, inti dan bintang berkedip. Seluruh langit berputar pelan.

## Kalau langit tidak muncul / error
- Langit tidak terlihat: set `flipWinding = true` (sisi dalam bola ter-cull).
- Compile atau mixin error: baris bertanda `[VERSI]` (Identifier vs ResourceLocation, `RenderType.celestial`, `addVertex/setUv/setColor`, signature `renderSunMoonAndStars`). Kirim pesan errornya.
- Warna terlalu terang di siang hari: turunkan `brightness`.

Catatan: sumber foto cuma 1024x512, jadi ketajaman hasil denoise + sharpening (bukan detail asli). Tiap tekstur memakai ±8 MB VRAM (total ±40 MB). Kalau HP berat, turunkan tekstur ke 1536x768 lewat resize biasa. Kalau punya versi 4096x2048, tekstur bisa dibuat ulang dengan detail asli.
