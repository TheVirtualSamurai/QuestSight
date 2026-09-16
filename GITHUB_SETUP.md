# GitHub Setup for QuestSight

Recommended repository settings:

- Repository name: `QuestSight`
- Visibility: Public
- Add README: On
- .gitignore: Android
- License: No license for now unless you deliberately decide to open-source the code under a
  specific license.

After creating the repository, upload the QuestSight project contents to the repository root.

GitHub Pages should publish from:

- Branch: `main`
- Folder: `/docs`

The privacy policy entry file is already:

`docs/index.html`

Before enabling public release, edit that file and replace:

`[ADD PUBLIC SUPPORT EMAIL BEFORE RELEASE]`

with the public support/contact address for The Virtual Samurai.

Do not commit:

- `local.properties`
- `.gradle/`
- `build/`
- `.idea/`
- signing keystores
- API keys

The included `.gitignore` covers the common Android build/local files and signing files.
