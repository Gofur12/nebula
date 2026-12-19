# Nebula UI Modernization Checklist

Design direction: Liquid Glass, dark/light theme support, floating panels, and compact capsule navigation.

## Typography and crisp rendering
- [x] Set the default UI font to bundled Montserrat instead of the unavailable Orbitron font.
- [x] Remove the remaining LyricsZymu font namespace fallback from FontManager.
- [x] Remove the obsolete LyricsZymu Script font option.
- [ ] Verify bundled font loading on Android and desktop after resource reload.
- [ ] Review icon stroke consistency and scaling at multiple UI scales.
- [ ] Review animation easing and frame-time stability at 60/90/120 FPS.
