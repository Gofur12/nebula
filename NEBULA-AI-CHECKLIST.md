# Nebula AI — checklist integrasi
Target: Fabric Minecraft 1.21.11, Java 21, Zalith Launcher 2 (Android) dan PC.
Status berdasarkan pemeriksaan source, bukan hasil pengujian perangkat.

## AI dan percakapan
- [x] Chat cloud NVIDIA Nemotron
- [x] Riwayat percakapan dalam sesi (maksimal 10 pasangan)
- [x] Toggle AI dan penyimpanan status
- [x] Abaikan hasil permintaan dari sesi yang sudah berakhir
- [x] Bahasa respons mengikuti pengguna melalui prompt
- [ ] Uji respons multibahasa di perangkat

## Input suara
- [x] Wake word Hey/Hei/Hai Nebula
- [x] Jendela perintah setelah wake word
- [x] Capture PCM OpenAL dan deteksi jeda
- [x] Transkripsi melalui endpoint STT kompatibel
- [x] Normalisasi kode bahasa Indonesia
- [ ] Penyedia STT nyata dan konfigurasi valid
- [ ] Izin mikrofon Android dan akses dari Zalith
- [ ] Uji deteksi suara, noise dan wake word di Poco X3 Pro

## Output suara
- [x] Endpoint TTS terpisah dari STT
- [x] Antrean playback serial
- [x] Respons teks tetap ditampilkan
- [ ] Penyedia TTS nyata dan suara karakter
- [ ] Uji Java Sound playback di Android/Zalith
- [ ] Uji penghentian suara saat AI dimatikan
- [ ] Uji pencegahan feedback mikrofon

## GUI dan integrasi
- [ ] Audit orb AI, animasi listening/thinking/speaking
- [ ] Audit subtitle, indikator koneksi dan mikrofon
- [ ] Audit HUD draggable dan tema liquid glass
- [ ] Audit integrasi aksi game dan musik
- [ ] Uji kompatibilitas mod lain

## Build dan rilis
- [ ] GitHub Actions build Java 21 berhasil
- [ ] Uji JAR di PC
- [ ] Uji JAR di Zalith Android
- [ ] Uji RAM, FPS, stabilitas dan error log
- [ ] Verifikasi konfigurasi dan distribusi JAR

## Audit seluruh client (belum diverifikasi)
- [ ] Menu utama dan akses F12 / Mod Menu
- [ ] GUI portrait dan landscape
- [ ] Tema liquid glass, gradien dan font
- [ ] Kategori Renderer, Combat, Movement, Player, Settings
- [ ] Konfigurasi save, load dan delete
- [ ] Custom Sky: default, gradient, sunset, night, space
- [ ] Import, preview, replace dan delete tekstur sky
- [ ] Preset performa Low / Medium / High
- [ ] Premium: aktivasi, validasi perangkat dan masa berlaku
- [ ] Integrasi musik dan kontrol suara
- [ ] Audit seluruh mixin, resource dan metadata Fabric
- [ ] Uji startup tanpa mod tambahan dan dengan mod kompatibel
- [ ] Uji crash, konsumsi RAM, FPS dan suhu
- [ ] Verifikasi seluruh fitur di JAR hasil GitHub Actions

## Batch terbaru
- [x] Buang hasil STT dari sesi AI yang sudah berubah (source)
- [x] Validasi sesi sebelum submit perintah di main thread (source)
- [ ] Verifikasi perubahan ini melalui build dan uji perangkat

## Voice Assistant — batch multilingual
- [x] Prompt percakapan Indonesia, Inggris, Jepang dan campuran (source)
- [x] STT auto language: set language to auto in nebula-voice.json (source)
- [ ] Verifikasi dukungan auto language pada penyedia STT
- [ ] Uji multibahasa dan playback di Zalith

## Voice Assistant — state API
- [x] State API OFF / LISTENING / TRANSCRIBING / SPEAKING / ERROR untuk integrasi HUD (source)
- [ ] Hubungkan state ke orb dan subtitle spatial GUI
- [ ] Tambahkan status THINKING dan sinkronisasi antar-sesi
- [ ] Uji state dan audio di Zalith

## Batch Android microphone
- [x] Izin mikrofon Zalith terlihat di pengaturan Android (screenshot pengguna)
- [x] Encoding PCM ke WAV langsung tanpa Java Sound untuk STT (source)
- [ ] Verifikasi OpenAL capture benar-benar membuka mikrofon di Zalith
- [ ] Verifikasi data audio tidak kosong dan STT menerima WAV
- [ ] Verifikasi TTS playback; masih menggunakan Java Sound
- [ ] Build dan pengujian perangkat untuk batch ini

## Batch diagnostik audio
- [x] Perintah /nebulaaudio untuk status AI, STT, TTS, bahasa dan state (source)
- [x] Diagnostik tidak menampilkan API key
- [ ] Uji perintah di Minecraft/Zalith
- [ ] Uji mikrofon dengan izin Android aktif
- [ ] Integrasi state suara ke orb dan subtitle
- [ ] Uji playback TTS dan penghentian sesi
- [ ] Uji build GitHub Actions

## Audit GUI (pemeriksaan source awal)
- [x] Pemisahan layout portrait dan landscape
- [x] Panel in-game draggable sesuai layout
- [x] Animasi spatial dan pengaturan glow tersedia
- [ ] Verifikasi tampilan dan input pada perangkat
- [ ] Audit seluruh halaman, tombol dan penyimpanan konfigurasi
- [ ] Audit integrasi voice dengan HUD

## Batch perbaikan setelah screenshot /nebulaaudio
- [x] Screenshot menunjukkan AI ON, STT missing, TTS missing, state OFF.
- [x] Tambah /nebulaaudioreload untuk membaca ulang config sebelum listener dimulai (source).
- [ ] Uji build dan command reload.
- [ ] STT: tentukan layanan, endpoint, model dan kredensial yang mendukung transkripsi.
- [ ] TTS: tentukan layanan, endpoint, model, voice dan kredensial yang mendukung sintesis.
- [ ] Jangan menganggap endpoint chat NVIDIA otomatis mendukung audio.
- [ ] Uji akses OpenAL Android, transkripsi, playback dan wake word.
- [ ] Audit dan implementasi status orb, subtitle dan indikator mikrofon.
- [ ] Audit kontrol musik, aksi client, UI, konfigurasi dan seluruh fitur lain.
- [ ] Build GitHub Actions dan uji perangkat; belum dilakukan pada batch ini.

Konfigurasi: config/nebula-voice.json. Setelah mengisi endpoint yang kompatibel,
jalankan /nebulaaudioreload lalu /nebulaaudio. Jika listener sudah berjalan,
restart game untuk memuat perubahan. Jangan bagikan API key di chat atau log.

## Batch diagnostik lanjutan
- [x] /nebulaaudio menampilkan jenis exception terakhir input/output tanpa API key (source).
- [ ] Verifikasi diagnostik dan playback pada Zalith dan PC.
- [ ] Konfigurasi penyedia STT/TTS yang benar-benar mendukung endpoint audio.
- [ ] Integrasi visual voice dan pengujian build tetap belum selesai.

## Batch playback OpenAL
- [x] Jalur TTS membaca WAV PCM 16-bit mono/stereo dan memutar lewat OpenAL, tanpa Java Sound (source).
- [x] Sumber dan buffer OpenAL dibersihkan setelah playback atau pembatalan (source).
- [ ] Uji konteks OpenAL pada thread playback di Zalith dan PC.
- [ ] Penyedia STT/TTS masih perlu endpoint, model dan key yang valid; NVIDIA chat tidak otomatis menyediakan keduanya.
- [ ] Build dan uji end-to-end belum dilakukan.

## Batch voice HUD
- [x] Indikator orb dan status voice ditampilkan pada HUD saat AI aktif (source).
- [x] Subtitle respons AI dibatasi waktu dan sesi (source).
- [ ] Uji posisi, keterbacaan dan konflik HUD di portrait/landscape.
- [ ] Animasi ini berbasis status, belum amplitudo mikrofon atau Spatial GUI penuh.
- [ ] STT/TTS nyata, suara karakter, build dan pengujian perangkat masih pending.

## Batch thinking dan perbaikan kompilasi
- [x] Hapus field TargetDataLine lama yang tidak memiliki import setelah migrasi OpenAL (source).
- [x] Tambah state THINKING untuk permintaan AI yang sedang berjalan (source).
- [x] Lacak permintaan selesai juga ketika gagal (source).
- [ ] Audit tampilan THINKING di HUD dan uji beberapa permintaan bersamaan.
- [ ] Build dan uji perangkat belum dilakukan.
