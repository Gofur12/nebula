# Nebula Skin Preview (drop-in source)

Preview skin/player 3D ala Bedrock untuk Minecraft Java **1.21.11** (Fabric, Java 21, **Yarn mappings**).

> STATUS: belum di-compile dan belum diuji di game. Anggap ini draf yang perlu dicoba dulu.

## Isi

| File | Fungsi |
|---|---|
| `SkinPreviewWidget.java` | Komponen utama: render model, putar 360°, inertia, animasi idle, bayangan lantai |
| `LiquidGlassPanel.java` | Latar Liquid Glass (glow, kaca gradien, kilau, pita kilau bergerak, tepi gradien) |
| `SkinPreviewDemoScreen.java` | Contoh Screen untuk memasang widget di sisi kiri + meneruskan input mouse |

Semua ada di `src/main/java/com/nebula/client/ui/skinpreview/`.
Ganti nama package di ketiga file kalau struktur project kamu beda.

## Pasang

1. Salin folder `skinpreview` ke source client kamu.
2. Di Screen / panel UI kamu:

```java
private final SkinPreviewWidget preview =
        new SkinPreviewWidget(SkinPreviewWidget.localPlayerSkin());

// init() / resize
preview.placeOnLeft(width, height);

// render()
preview.render(ctx, mouseX, mouseY);

// input (1.21.9+ memakai Click)
preview.mouseClicked(click.x(), click.y(), click.button());
preview.mouseDragged(click.x(), click.y(), click.button(), offsetX, offsetY);
preview.mouseReleased(click.x(), click.y(), click.button());
```

3. Untuk tes cepat: `MinecraftClient.getInstance().setScreen(new SkinPreviewDemoScreen());`

## Opsi

```java
preview.setSensitivity(1.35f);   // derajat per piksel GUI
preview.setAllowPitch(false);    // true = drag vertikal untuk miring
preview.setFollowCursor(true);   // kepala melirik kursor
preview.setFloorShadow(true);
preview.setOuterLayers(true);    // jacket / sleeve / pants / hat
preview.setAutoRotate(0f);       // derajat per detik

// Liquid Glass bawaan, samakan dengan tema Nebula
preview.setBackdrop(new LiquidGlassPanel().accent(0x7C9CFF).opacity(1f).glow(1f).radius(12));

// Pakai renderer Liquid Glass Nebula sendiri
preview.setBackdrop((ctx, x, y, w, h, time, focus) -> MyGlass.draw(ctx, x, y, w, h));

// Tanpa latar
preview.setBackdrop(null);
```

Kontrol: drag = putar, lepas = meluncur pelan (inertia), double click = reset sudut.

## Kalau ada error compile / tampilan meleset

- `skin.body().texturePath()` dan `ctx.addPlayerSkin(...)` adalah dua titik yang paling mungkin beda.
  Buka `PlayerSkinWidget.renderWidget` di source hasil genSources dan samakan pemanggilannya.
- Pakai Mojang mappings? Nama kelas/method berbeda dan perlu disesuaikan.
- Bayangan tidak pas di kaki: ubah `FEET_OFFSET` di `SkinPreviewWidget`.
- Kepala menoleh ke arah yang salah: ubah `FRONT_YAW` atau tanda minus pada `head.yaw` di `animate(...)`.
- Model kepotong saat berputar: naikkan rasio lebar di `placeOnLeft(...)` (sekarang `ph * 0.70`).
- `LiquidGlassPanel` bukan blur sungguhan. Blur latar mengikuti background Screen vanilla,
  atau pakai renderer blur Nebula lewat `setBackdrop(...)`.
