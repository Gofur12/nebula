# Nebula voice
The voice bridge is optional. AI must be ON. The first launch creates config/nebula-voice.json. Restart the game after editing it.

Configure an HTTPS OpenAI-compatible speech provider:
- baseUrl: API base including version (for example https://api.openai.com/v1)
- apiKey: provider key
- transcriptionModel: provider's supported speech-to-text model
- speechModel: provider's supported text-to-speech model
- voice: voice identifier supported by that speech model

The provider must support /audio/transcriptions (multipart WAV, JSON text response) and /audio/speech (WAV output). These are separate from the NVIDIA chat model; a chat API key alone does not guarantee speech support. Audio segments are sent to the configured provider for transcription. Say "Hey Nebula" followed by your request in one utterance. Speech output is optional if speechModel is blank. This does not include a custom anime voice model. Java Sound microphone and playback support depends on the launcher and operating system; Android/Zalith compatibility has not been verified. No microphone is opened until voice configuration is complete and AI is enabled. Do not publish API keys.
