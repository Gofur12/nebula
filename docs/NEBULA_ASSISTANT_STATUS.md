# Nebula Assistant prototype

## Implemented (source; build verification pending)
- Settings > Nebula Assistant: opt-in local text command test.
- English/Indonesian enable/disable commands for a small allowlist of visual/HUD modules.
- Read-only survival status and current coordinates.
- Music Hub bridge: search YT Music and play the first result; pause, resume, next, previous and stop. Uses existing music engine; availability depends on its services.
- Commands run on the client thread. Module changes respect auto-save.

## Examples
- `aktifkan fps`, `nonaktifkan koordinat`
- `status survival`, `koordinat saya`
- `putar musik [judul]`, `jeda musik`, `lagu berikutnya`

## Still needed
- Microphone capture, wake-word detection, speech recognition and multilingual speech synthesis.
- Reference voice integration; supplied audio is not bundled or synthesized.
- Conversational model, survival guidance, navigation and persistent memory.
- Voice platform integration for Android/Zalith and PC; never embed service secrets.
- Validate build and runtime behavior on both platforms.
