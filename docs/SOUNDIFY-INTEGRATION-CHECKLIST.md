# Soundify → Nebula: checklist integrasi

Sumber pemeriksaan: soundify-1.4-fabric-1.21.11.zip (daftar class, konfigurasi dan mixin). Daftar ini inventaris, bukan klaim fitur sudah terpasang. Target: Fabric 1.21.11, Java 21. Jangan hapus fitur Nebula yang sudah ada.

## Audit awal
- [x] Inventarisasi kelompok mixin dan konfigurasi Soundify
- [x] Identifikasi UI aktif Nebula: client/ui/pages/HubPage.java
- [ ] Dekompilasi dan verifikasi perilaku setiap handler
- [ ] Periksa lisensi dan izin penggunaan kode serta aset
- [ ] Petakan konflik mixin dengan Nebula sebelum integrasi

## Hub dan konfigurasi
- [ ] Hub Soundify dengan tema, font, glass, scroll dan navigasi Nebula
- [ ] Pengaturan volume dan pitch per suara
- [ ] Profil dan penyimpanan konfigurasi
- [ ] Pemilihan pengganti suara, folder, trim dan preview
- [ ] Reverb, underwater dan pengaturan efek
- [ ] Killstreak dan timeout

## Kelompok fitur dari mixin
- [ ] Audio: volume, pitch, arah, delay, replacement, stream dan efek
- [ ] Combat: swing, attack, hit, death, projectile, mace, crystal, firework
- [ ] Movement: langkah, armor, jatuh, jump boost, sneak, berenang
- [ ] Item: shield, bow, crossbow, trident, potion, pearl, fishing, elytra
- [ ] Inventory: slot, hotbar, drop, crafting, drag, reject
- [ ] GUI: klik, hover, keyboard, tab, recipe, enchantment, merchant, death
- [ ] World: block, entity hit, metal, XP, respawn anchor
- [ ] Network/server: remote sound, explosion, projectile, join, Bedwars
- [ ] Effects: heartbeat dan potion
- [ ] Chat dan Bedwars: aturan suara dan konteks

## Validasi
- [ ] Build GitHub Actions
- [ ] Uji PC dan Zalith Launcher
- [ ] Uji toggle, persistensi, konflik audio dan performa
- [ ] Pastikan fitur Nebula lama tetap ada

Nama kelompok di atas berasal dari inventaris mixin; perilaku rinci belum seluruhnya diverifikasi. Jangan menganggap kotak yang belum dicentang sebagai fitur selesai.
