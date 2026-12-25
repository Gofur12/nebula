# Nebula Assistant prototype

## Implemented
- Settings > Nebula Assistant: opt-in local command router and text test.
- English/Indonesian enable/disable commands for a small allowlist of visual/HUD modules.
- Example: `Hey Nebula, enable fps` or `aktifkan koordinat`.
- Changes use the existing client module state and auto-save preference.

## Not implemented
- Microphone capture, wake-word detection, speech recognition, multilingual speech synthesis.
- The supplied reference MP3 is not bundled or used as a synthesized voice.
- Music search/playback commands, survival navigation, conversational model and persistent memory.
- A voice adapter must call AssistantCommands.execute on the Minecraft client thread.
- A speech service/model and platform-specific microphone support are needed; do not embed service secrets in the client.
- This is a command prototype, not a complete AI assistant. Build verification is pending GitHub Actions.
