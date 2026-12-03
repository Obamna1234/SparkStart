# SparkStart: standing rules for Claude

These rules come from the repo owner and apply to every session that works on this repo.

## Secrets
- **Never output, upload, print, log, paste or "back up" any secret.** That includes keystores, passwords, key aliases paired with passwords, base64-encoded keys, API tokens and the values of any GitHub secret. Not in chat, files, commits, issues, PRs, artifacts, workflow logs or anywhere else.
- **Never commit** keystores (`*.jks`, `*.keystore`, `*.p12`, `*.pfx`), `.b64`/base64 dumps of keys, `keystore.properties`, or any password, even "temporary" or "test" ones. `.gitignore` blocks the common file types. Don't work around it.
- If a secret is ever found in the repo or its history, stop, tell the owner, and treat it as compromised.

## Signing
- Release signing secrets (`SPARKSTART_KEYSTORE_BASE64`, `SPARKSTART_KEYSTORE_PASSWORD`, `SPARKSTART_KEY_ALIAS`, `SPARKSTART_KEY_PASSWORD`) live **only** in the protected GitHub environment **`release`**.
- Only jobs running on **`main`** or on **`v*` release tags**, inside the `release` environment, may use them. Never reference them from pull-request jobs, other branches, other environments or repository-level secrets.
- Builds without the secrets are debug-signed test builds. They are **never published**.

## Releasing
- Every push builds and runs the tests. **Nothing is published automatically.**
- A GitHub Release is published only by pushing a `v*` tag, and only when **all** of these are true:
  1. The owner has explicitly said **"release it"** for that change.
  2. The latest `main` build is green (tests pass).
  3. An **independent security review** has been done for that release: a separate reviewer (e.g. a fresh agent that didn't write the change) checks the diff since the last release for secrets, new permissions, network access, data collection, workflow changes and dependency changes, and reports before tagging.
- Don't create tags, releases or pre-releases for any other reason.

## Content
- Don't reference the owner's employer, its contractors, site names, asset numbers, document numbers or staff in the app or the repo. Write the content as general practice.
- Accuracy matters (apprentice safety). Don't invent technical facts; flag anything uncertain with an `Ask(...)` block.
