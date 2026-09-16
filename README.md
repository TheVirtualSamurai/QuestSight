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
- “Hey GPT” wake-phrase mode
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
