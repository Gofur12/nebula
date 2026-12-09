# Lyrics Zymu (source project)

Mod Fabric untuk Minecraft 1.21.11 (Java 21). Jar asli ada di `original/`.

## Isi
- `src/main/java`: hasil dekompilasi Vineflower 1.12.0
  - `Dev/lyricszymu`: kode mod (166 file)
  - `javazoom`, `net/sourceforge/jaad`: library pihak ketiga yang ter-bundle di jar (JLayer, JAAD); cek lisensinya
- `src/main/resources`: aset, font, shader, lang, `fabric.mod.json`, mixin json
- `build.gradle`, `settings.gradle`, `gradle.properties`: stack Fabric 1.21.11 (Loom 1.14.10, Java 21)

## Penting: nama Minecraft masih intermediary
Jar dikompilasi dengan intermediary mappings, jadi source memakai nama seperti `class_310`,
`method_3188`. Nama milik mod sendiri (Core, Config, dst.) sudah terbaca.
Supaya nama Minecraft menjadi Mojang names:
1. Push repo ke GitHub, lalu jalankan workflow **remap-to-mojang** (tab Actions).
2. Workflow me-remap jar, mendekompilasi ulang, dan mengganti isi `src/main/java`.
Workflow hanya mengganti `src/main/java/Dev`; library `javazoom` dan `jaad` dibiarkan.
Workflow juga mencoba `gradle compileJava` dan menyimpan lognya (`compile.log`) di artifact.

## Status kompilasi
- `javazoom` dan `net/sourceforge/jaad`: sudah dicek, kompilasi bersih (1 perbaikan scope di `sbr/Channel.java`).
- `Dev/lyricszymu`: tidak ada penanda gagal-dekompilasi dari Vineflower, tapi belum bisa dikompilasi
  sebelum nama Minecraft di-remap ke Mojang (168 class Minecraft berbeda dipakai).
