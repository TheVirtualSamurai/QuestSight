# How to publish the QuestSight privacy policy

Meta requires the privacy-policy URL for a Quest app to be public, live, and HTTPS. The page must
be managed by the app team and must explain what user data the app collects/processes and how it
is used.

The easiest free method is GitHub Pages.

## Option A — GitHub Pages

1. Create or sign in to a GitHub account.
2. Create a new public repository. Example name: `questsight-privacy`.
3. Upload the included `privacy-policy.html`.
4. Rename it to `index.html`.
5. Before publishing, edit the contact section and replace:
   `[ADD PUBLIC SUPPORT EMAIL BEFORE RELEASE]`
   with the public support email you want users and reviewers to use.
6. In the repository, open:
   Settings -> Pages.
7. Under Build and deployment, choose:
   Deploy from a branch.
8. Choose the `main` branch and `/ (root)`, then Save.
9. GitHub will give you an HTTPS address similar to:
   `https://YOUR-GITHUB-NAME.github.io/questsight-privacy/`
10. Open that URL in a private/incognito browser window. It must load without requiring a login.
11. Put that exact URL in the Privacy Policy URL field for QuestSight in the Meta Horizon
    Developer Dashboard / app submission metadata.

## Option B — Your own website

Upload `privacy-policy.html` to your existing website and use a stable HTTPS URL such as:

`https://www.yourdomain.com/questsight/privacy-policy`

Do not use a URL that redirects only to your homepage.

## Option C — Google Sites

You can create a public Google Site, paste the policy text into a page titled
`QuestSight Privacy Policy`, publish it publicly, and use the published HTTPS page URL.

## Before submitting to Meta

- Add a real public support/contact email to the privacy policy.
- Make sure the policy page says `Privacy Policy`.
- Make sure it is public and requires no sign-in.
- Make sure HTTPS works.
- Make sure the URL goes directly to the privacy policy rather than to a general homepage.
- Keep the URL live and update the policy whenever QuestSight's data handling changes.
- Use the same URL in the Meta Horizon Developer Dashboard privacy-policy field.
- Review Meta's Data Use Checkup and data-handling questions if the platform features you use
  require them.

The included policy is a practical draft for the current QuestSight architecture and is not legal
advice. If the product becomes commercial or the data architecture changes, have the policy
reviewed for the jurisdictions where you distribute the app.
