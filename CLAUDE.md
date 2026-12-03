# SparkStart: standing rules for Claude

These rules come from the repo owner and apply to every session that works on this repo.

## Secrets
- **Never output, upload, print, log, paste or "back up" any secret.** That includes keystores, passwords, key aliases paired with passwords, base64-encoded keys, API tokens and the values of any GitHub secret. Not in chat, files, commits, issues, PRs, artifacts, workflow logs or anywhere else.
- **Never commit** keystores (`*.jks`, `*.keystore`, `*.p12`, `*.pfx`), `.b64`/base64 dumps of keys, `keystore.properties`, or any password, even "temporary" or "test" ones. `.gitignore` blocks the common file types. Don't work around it.
- If a secret is ever found in the repo or its history, stop, tell the owner, and treat it as compromised.

## Signing
- Release signing secrets (`SPARKSTART_KEYSTORE_BASE64`, `SPARKSTART_KEYSTORE_PASSWORD`, `SPARKSTART_KEY_ALIAS`, `SPARKSTART_KEY_PASSWORD`) live **only** in the protected GitHub environment **`release`** (deployment rules: branch `main`, tags `v*`).
- Only the `release` job in `.github/workflows/build.yml` may use them. It runs only for `main`, inside the `release` environment, and checks the commit is on `main` before signing. Never reference the secrets from pull-request jobs, other branches, other workflows, other environments or repository-level secrets. Never use `pull_request_target` or `workflow_run`.
- The signed APK must match the pinned certificate in `.github/release-cert-sha256.txt` (public fingerprint, not a secret).
- Builds without the secrets are debug-signed test builds. They are **never published**.

## Releasing
- The app version lives in the `VERSION` file (e.g. `1.1.0`). **Changing `VERSION` on `main` is a release.** When a push to `main` carries a `VERSION` with no `v<version>` tag yet, CI runs every test, the emulator smoke test and the security checks on that exact commit. Only if all of them pass does it sign, create the `v<version>` tag and GitHub Release with its own token, and attach the signed APK. If anything fails, nothing is published.
- **Never change `VERSION` unless the owner has said "release it"** for that change. Every other push must leave `VERSION` alone.
- When the owner says "release it":
  1. Make sure the latest `main` run is green.
  2. Get an **independent security review** of the diff since the last release: a separate reviewer (e.g. a fresh agent that didn't write the change) checks for secrets, new permissions, network access, data collection, workflow changes and dependency changes. Fix anything it flags, and re-review if the fixes change the workflow.
  3. Bump `VERSION` (patch for fixes/content, minor for features), commit, push to `main`.
  4. Watch the run until it finishes, confirm the release and APK exist, and tell the owner it's published (or what failed).
- Don't create tags, releases or pre-releases any other way.

## Content
- Don't reference the owner's employer, its contractors, site names, asset numbers, document numbers or staff in the app or the repo. Write the content as general practice.
- Accuracy matters (apprentice safety). Don't invent technical facts; flag anything uncertain with an `Ask(...)` block.
