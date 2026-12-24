# Font licenses

All fonts offered by Nebula Client are licensed under the SIL Open Font License 1.1
(https://openfontlicense.org). They are redistributed unmodified, except DM Sans (static Medium instance of the variable font).

| Category   | Fonts |
|------------|-------|
| Modern     | DM Sans, Inter, Roboto, Poppins, Outfit, Plus Jakarta Sans, Urbanist, Sora |
| Futuristic | Exo 2, Oxanium, Space Grotesk, Audiowide |
| Monospace  | JetBrains Mono, Fira Code, IBM Plex Mono, Space Mono |

Bundled in the repository: Poppins, Roboto, DM Sans (license texts: `OFL-*.txt`).
The others are fetched from the google/fonts repository by `scripts/fetch_fonts.py`
(run automatically by the GitHub Actions workflow) together with their `OFL.txt`.
Fonts that are not present fall back to Minecraft's default font.
