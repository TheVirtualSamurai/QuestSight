# QuestSight

QuestSight is an independent AI vision and voice assistant for Meta Quest, created by **The Virtual Samurai**.

It can use the current headset view together with typed or spoken questions, supports hands-free
voice modes, optional spoken replies, Full Vision scene memory, barge-in interruption, and a
local API-usage meter.

> QuestSight is an independent third-party application. It is not ChatGPT and is not affiliated
> with, endorsed by, sponsored by, or an official application of OpenAI or Meta.

## Features

- On-demand visual assistance
- Full Vision recurring scene sampling
- Manual push-to-talk
- â€œHey GPTâ€ wake-phrase mode
- Live Conversation mode
- Voice replies
- Barge-in interruption
- Adjustable floating-window transparency
- Local usage meter
- In-app Help, About, privacy and attribution information

## Requirements

- Meta Quest / Horizon OS
- OpenAI API key supplied by the user
- OpenAI API billing is separate from a ChatGPT subscription

## Privacy

The current build communicates directly from the headset to OpenAI and does not use a
QuestSight-owned cloud backend.

The privacy-policy source is in:

`docs/index.html`

When GitHub Pages is enabled for the `/docs` folder, that file becomes the public QuestSight
Privacy Policy page.

**Before public release:** edit the privacy policy and replace
`[ADD PUBLIC SUPPORT EMAIL BEFORE RELEASE]` with the public support/contact address for
The Virtual Samurai.

## Building

1. Open the repository root in Android Studio.
2. Allow Gradle to sync.
3. Select the connected Meta Quest device.
4. Select the `app` run configuration.
5. Press Run.

## Creator

**The Virtual Samurai**

## OpenAI

QuestSight uses the OpenAI API. OpenAI, ChatGPT, GPT and related marks are trademarks of OpenAI.

## Meta

Meta, Meta Quest and Horizon OS are trademarks of their respective owner(s).

---

## Changelog

### QuestSight v0.22.0 changes â€” free-setup walkthrough wizard

- The Free Starter buttons no longer dump you on a raw key page. Each opens an in-app walkthrough for that service: what you get free â†’ Step 1 create the free account (button opens the signup/key page) â†’ Step 2 create & copy the key (service-specific instructions) â†’ Step 3 paste it in the wizard, Test connection, then â€œSave & useâ€ â€” which saves provider+key+free model encrypted and drops you straight into the app.
- Tried a no-account instant option (Pollinations): its anonymous tier is text-only right now (vision requests error server-side, ~1 reply/45s), so it was not wired in as a vision provider. The walkthrough routes are the reliable free vision on-ramps.
- Version bumped to **0.22.0**.

### QuestSight v0.21.0 changes â€” free starter, automatic free fallback, free built-in voice

- **Free starter (one tap):** Settings now has a â€œFree starterâ€ card with buttons for OpenRouter free models, the Google Gemini free tier, and the Groq free tier. Tapping one selects that provider with a free, vision-capable model preset (`openrouter/free`, `gemini-2.5-flash-lite`, Llama 4 Scout on Groq) and opens the free-key signup page. Paste the key, Test, Save â€” done. (An account/key signup can't be skipped, but everything after it is one tap.)
- **Automatic switching when a free quota runs out:** if a free endpoint replies quota/rate-limited (429/402/403), QuestSight tries your other saved free services (next OpenRouter free model, Gemini free tier, Groq free tier) and, on the first that answers, makes it the selected provider/model for next time. Paid providers never trigger this, so paid keys can't surprise-spend.
- **Free talk-back:** spoken replies now use the headset's built-in on-device text-to-speech voice first (Quest: HzOS voice â€” no key, no network, no credits). Paid OpenAI speech remains only as a backup if the built-in voice is unavailable. Microphone transcription (Talk/Hey GPT/Live) still uses OpenAI.
- Version bumped to **0.21.0**.

### QuestSight v0.20.1 changes â€” descriptive controls + live credit warnings

- Top-bar controls now say what they actually cost: Vision segments read â€œAsk onlyâ€ (pay per look) vs â€œFull ~5sâ€ (a view sent every ~5 seconds, burns credits); Hey GPT explains speech is transcribed (paid) while listening; Live Conversation says transcription + reply are paid every turn; Voice replies notes the per-reply speech cost; Barge-in is marked free.
- A warning strip appears under the top bar while FULL Vision, Live Conversation, or Hey GPT is on, stating in plain language that API credits are being used and how to stop it. The same strip shows under the bespoke themes.
- Vision page, Voice page, and Help text updated with the same per-mode cost explanations. Version bumped to **0.20.1**.

### QuestSight v0.20.0 changes â€” bring your own AI provider

- Chat and vision are no longer OpenAI-only. In Settings, pick a provider and save **that provider's own API key and model** (each provider keeps its own encrypted key + model):
  - **OpenAI (GPT)** â€” unchanged Responses API path; default `gpt-4o-mini`.
  - **OpenRouter** â€” one key for GPT, Claude, Gemini and hundreds of other models; type any OpenRouter model id (e.g. `anthropic/claude-sonnet-4`, `google/gemini-2.5-flash`).
  - **Anthropic (Claude direct)** â€” native Messages API; default `claude-sonnet-4-5`.
  - **Google Gemini** â€” direct via Google's OpenAI-compatible endpoint; default `gemini-2.5-flash`.
  - **Custom (OpenAI-compatible)** â€” paste any gateway's base URL (ending in `/v1`), key and model; works with gateways and self-hosted/local servers reachable from the headset.
- Existing OpenAI installs are untouched: a previously saved OpenAI key/model is picked up automatically under the OpenAI provider.
- Voice transcription and spoken replies remain OpenAI services and use the key saved under the OpenAI provider, whichever chat provider is selected. Typed questions work with any provider.
- Usage meter now understands both Responses-style (`input_tokens`) and chat-completions-style (`prompt_tokens`) token counts.
- Privacy policy / About / Help text updated to describe provider selection. Version bumped to **0.20.0**.

### QuestSight v19 changes

- Replaced the loud v18 bee-doop with a softer, cleaner two-note confirmation chime.
- Reduced acknowledgement playback volume to 45%.
- Chime is about 0.58 seconds long.
- Existing acknowledgement sound toggle remains ON by default.
- Version 0.19.0.

### QuestSight v18 changes

- Fixes the silent acknowledgement-sound regression from v17.
- Replaced SoundPool playback with MediaPlayer for more reliable Quest audio routing.
- Stronger, longer ~0.92 second BEE-DOOP sound.
- Acknowledgement setting remains ON by default.
- Version 0.18.0.

### QuestSight v17 changes

- Replaced the tiny 120 ms acknowledgement beep with a much more noticeable **two-note "bee-doop" chime**.
- Sound is about **0.7 seconds long** with a high first note and lower second note.
- Uses a bundled WAV played at full app sound-effect volume rather than Android's tiny stock acknowledgement tone.
- The existing Settings on/off switch remains, and the sound is still **ON by default**.
- Increased microphone-ignore time around the acknowledgement sound so the headset is less likely to transcribe its own chime.
- Version bumped to **0.17.0**.

### QuestSight v16 â€” Hey GPT acknowledgement sound

- Added a short local confirmation tone when a valid **Hey GPT** request is accepted.
- The tone plays before QuestSight begins generating the answer so you know your request was received.
- Added **Settings â†’ Hey GPT acknowledgement sound** switch.
- The switch defaults to **ON**.
- The cue is local Android audio and does not require an API call.
- Unrelated speech that does not contain the wake phrase does not trigger the confirmation tone.
- In two-step wake use (say â€œHey GPTâ€, then ask the question), the wake phrase is acknowledged and the follow-up request is acknowledged when accepted.
- Version bumped to 0.16.0.

### QuestSight v15 changes

- Adds bespoke full-screen interfaces for the remaining visual themes.
- **Virtual Samurai** now has its own synthwave/neon UI using the supplied Virtual Samurai art assets directly.
- **Arcane Mage** now uses a grimoire / magical codex interface with sigils, rune navigation, and spellbook-style panels.
- **Sci-Fi HUD** now uses a tactical headset interface with grid/radar graphics, system modules, and angular HUD controls.
- **Minimal Dark** now has its own stripped-down OLED interface rather than sharing the default layout.
- Skyrim/Nordic, Cyberpunk, and Wasteland/Pip-Boy bespoke UIs from v14 are retained.
- Default QuestSight remains the clean glass interface.
- Version bumped to 0.15.0.

### QuestSight v14 â€” Bespoke Theme UIs

This build replaces the shared-layout approach for the three major game-inspired themes with separate UI renderers:

- **Nordic Fantasy** â€” torn parchment/journal layout, map-paper panels, handwritten/cursive navigation, ink controls, compass/map treatment.
- **Cyberpunk** â€” angular segmented HUD, neon cyan/magenta edges, game-menu style navigation, glowing modules, grid/scan accents.
- **Wasteland Terminal** â€” Pip-Boy-style monochrome green CRT terminal, scanlines, top tabs, terminal readouts and command-style controls.

The underlying QuestSight vision/voice/chat logic remains shared.

### QuestSight v14 changes

- Makes the theme system much more visually distinct and detailed.
- **Nordic Fantasy** now uses a parchment / ancient-map style treatment with compass-rose and hand-drawn map graphics.
- **Cyberpunk** now uses neon edge framing, glowing accents, a skyline, and stronger cyberpunk HUD styling.
- Adds a **ThemeFrameOverlay** so each theme has more than just a backdrop color swap.
- Theme panel base color now changes by theme.
- Version bumped to 0.15.0.

### QuestSight v12 changes

- Upgrades the theme system from simple color treatment to **graphic-heavy themed backdrops**.
- The **Virtual Samurai** theme now directly uses the supplied reference graphics as integrated app artwork.
- Each other theme now has a stronger themed scene/background treatment instead of just palette changes.
- Version bumped to 0.12.0.

### QuestSight v11 changes

- Adds a full multi-theme system with:
  - QuestSight / Default
  - Nordic Fantasy
  - Wasteland Terminal
  - Cyberpunk
  - Sci-Fi HUD
  - Arcane Mage
  - Minimal Dark
  - Virtual Samurai
- Adds an in-app **Appearance theme** picker in Settings.
- The **Virtual Samurai** theme uses the neon cyan / magenta synthwave direction you provided.
- Replaces the fixed background treatment with a theme-aware backdrop and matching decorative brand badge.
- The current theme is shown in the About section.
- Version bumped to 0.11.0.

