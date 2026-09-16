# QuestSight Public Release Checklist

This file is a practical release checklist for QuestSight v0.8.0. It is not legal advice.

## Required before Meta Horizon Store submission

- Create/finalize the Meta developer app entry.
- Verify the developer organization/account.
- Use a permanent release signing keystore and back it up securely.
- Validate the release AndroidManifest.xml against current Meta Horizon Store requirements.
- Complete Meta's Data Protection / Data Use Checkup where applicable.
- Host a public HTTPS privacy policy and place that URL in the Meta developer dashboard.
- The privacy policy should accurately explain:
  - microphone audio processing
  - headset/screen image processing
  - OpenAI API processing
  - API-key storage
  - local usage-meter storage
  - data retention, if any
  - how users can request deletion of developer-held data
- Provide a support/contact path for users.
- Confirm the final package/application ID before public release. Changing it later creates a
  separate Android app identity.
- Test permission prompts and behavior after the panel is closed/minimized.
- Test on every Quest model you intend to list as supported.
- Run Meta VRC / upload validation before production submission.

## OpenAI branding

QuestSight should remain the primary app brand.

Do not use "GPT" or "ChatGPT" in the app/product/company name. If OpenAI trademarks or logos are
used, follow the current OpenAI brand guidelines and do not imply endorsement or official status.

The current QuestSight UI uses its own "QS" identity and a small "Powered by OpenAI" attribution.

## External-service disclosure

QuestSight currently requires users to supply their own OpenAI API key. API activity can create
charges on that user's OpenAI API account.

Before store submission, review Meta's current app/payment policies to confirm the desired
distribution model is acceptable for an app that depends on a separately billed external API
service.

## Privacy architecture in this build

- OpenAI API key: encrypted locally using Android Keystore.
- QuestSight developer backend: none in v0.8.0.
- OpenAI requests: direct from Quest to OpenAI.
- Voice: audio is sent to OpenAI when transcription is used.
- Vision: headset frames are sent to OpenAI when visual processing is used.
- Full Vision: recurring visual samples are sent while enabled.
- Usage meter: stored locally on the headset.
- Conversation memory used by the app is in process memory and is not a developer cloud service.

If any of this architecture changes before release, update the in-app About text and public privacy
policy so they remain accurate.
