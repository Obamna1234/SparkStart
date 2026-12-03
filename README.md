# ⚡ SparkStart

A free, offline Android app that teaches electrical basics to Australian apprentices in plain English, with interactive diagrams. Based on Australian practice and AS/NZS 3000 (the Wiring Rules).

**No account, no ads, no tracking, no internet permission.** Progress is saved on your phone only.

## What's inside

- **Core skills:** electricity basics, staying safe, supply and MEN earthing, protection devices, cables and circuits, testing equipment, motors/transformers/3-phase, and using the Wiring Rules
- **Industries:** Domestic, Commercial and Underground Mining (WA), each with Beginner 🟢, Intermediate 🟡 and Advanced 🔴 lessons
- **Every equipment lesson** covers ⚠️ hazards, 🚫 why you can't do it that way, and 🔧 how to find faults
- **25 interactive diagrams:** circuits, Ohm's law, MEN fault path, RCDs, breakers, multimeter, insulation tester, motors, star-delta, pilot core, NER, generator back-feed, half-split fault finding and more
- **Learning modes:** lessons with quick checks, put-in-order steps, flashcards (spaced repetition), quizzes, endless calculation practice
- **Progress:** XP, streak, resume where you left off, review completed lessons
- **🚩 Flags:** mark anything that looks wrong and copy the list to show your lecturer or supervisor

## ⚠️ Disclaimer

This is a study aid, not the Wiring Rules. It can't check its content against the actual text of AS/NZS 3000 (a paid, copyrighted standard). Anything tagged 📘 or 🧑‍🔧 must be checked in your own copy of the standard or with your site. It doesn't replace your RTO training, supervisor, site procedures or the standards. Never work live.

## Install

1. Open the [Releases](../../releases) page on your phone.
2. Download the latest `SparkStart-x.x.x.apk`.
3. Open it and allow "install unknown apps" for your browser when asked.

Installing a newer version over an older one keeps your progress.

> **Upgrading from 1.0.8 or earlier:** those builds were signed with an old key that has been retired. Uninstall the old app once, then install the new release. Your progress resets this one time only.

## How the build works

- **Every push to `main`, every pull request, and manual runs:** unit tests, a debug-signed *test* APK (kept 7 days as a build artifact, never published), an emulator smoke test that opens every lesson page and every diagram, and security checks.
- **Pushes to `main`:** once all of that passes, CI builds the release-signed APK inside the protected `release` environment and checks that it carries the pinned release certificate and asks for no permissions. That APK isn't uploaded anywhere unless it's a release.
- **Releases:** the version lives in the `VERSION` file. When `main` gets a new `VERSION` (one with no `v<version>` tag yet) and every check passes, CI creates the GitHub Release as a draft, checks the signed APK is attached, then publishes it (which creates the `v<version>` tag). It only publishes from the newest commit on `main`. If anything fails, nothing is published. A new version is only set when the owner says "release it".

## Signing

The signing key is **no longer in this repo**. The old committed key (`app/sparkstart.keystore`) and its password were retired and deleted, so don't trust any APK signed with it.

The release key lives only as secrets in the protected `release` GitHub environment (`main` branch only): `SPARKSTART_KEYSTORE_BASE64`, `SPARKSTART_KEYSTORE_PASSWORD`, `SPARKSTART_KEY_ALIAS`, `SPARKSTART_KEY_PASSWORD`. Without them you can only build debug test APKs. Only install SparkStart from this repo's Releases page.

## Adding or fixing content

All lesson content lives in `app/src/main/java/com/sparkstart/app/content/`. Each lesson is a list of pages made of blocks: `P` (text), `Tip`, `Hazard`, `WhyNot`, `faults(...)`, `Std` (standard reference), `Ask` (confirm on site), `Deep` (tap for more), `Vis` (interactive diagram), `quiz(...)` and `order(...)`.
