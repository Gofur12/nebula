# Font licenses

All fonts offered by Nebula Client are licensed under the SIL Open Font License 1.1
(https://openfontlicense.org). They are redistributed unmodified.

| Category   | Fonts |
|------------|-------|
| Modern     | Inter, Roboto, Poppins, Montserrat, Outfit, Plus Jakarta Sans, Manrope, Urbanist, Sora |
| Futuristic | Orbitron, Rajdhani, Exo 2, Oxanium, Space Grotesk, Audiowide |
| Monospace  | JetBrains Mono, Fira Code, IBM Plex Mono, Space Mono |

Bundled in the repository: Poppins, Montserrat, Roboto (license texts: `OFL-*.txt`).
The others are fetched from the google/fonts repository by `scripts/fetch_fonts.py`
(run automatically by the GitHub Actions workflow) together with their `OFL.txt`.
Fonts that are not present fall back to Minecraft's default font.
