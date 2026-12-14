# Stad — Roadmap

## Philosophy

Build vertical slices. Every slice ends with something you can install on a phone and try, plus JVM unit tests for its core logic. Don't build systems in isolation.

## Phase 0: Foundation — done (PR #1)

**Goal:** an empty, buildable app with docs and CI.

- [x] Repo, GPL-3.0 license, README
- [x] Docs set (this folder) + CLAUDE.md + changelog
- [x] Kotlin + Jetpack Compose skeleton (`cc.stadapp.stad`, min SDK 26, target 36)
- [x] `LockState` domain type with unit tests
- [x] CI: build + unit tests + lint on every PR, debug APK artifact
- [x] Claude PR review + `@claude` workflows

**Milestone:** the debug APK from CI installs on your phone and shows the Stad home screen; the first PR goes green and gets a Claude review.

## Phase 1: Core loop

### 1.1 — Block list (merged, PR #2)
Pick apps from the installed launchable apps; the selection persists (DataStore).
**Test:** pick apps, kill and reopen Stad, the selection is still there.

### 1.2 — Blocking engine (merged, PR #3)
AccessibilityService + block screen. A temporary debug-only "Lock now / Unlock" toggle drives `LockState` so blocking is testable **before tags arrive**.
**Test:** lock with the debug toggle, open a blocked app, see the block screen; unlock, it opens normally.

### 1.3 — NFC lock and unlock (merged, PR #4)
Pair a tag by UID; tapping the paired tag toggles `LockState`; other tags are ignored. Debug toggle removed from release builds.
**Milestone:** tap the tag → Instagram is blocked; tap again → it opens.

## Phase 2: Strict mode

### 2.1 — Lock survives (merged, PR #5)
Reboot and app update leave the lock in place. While Stad's Accessibility service stays on, blocking resumes by itself, and the app already on screen is covered too (the service goes Home once on connect while locked). If the service is off, the lock survives but blocking waits for the user to turn it back on. A force-stop always turns Stad's Accessibility service off; the saved lock survives, and Home (plus a notification after boot or update) says "Stad is locked, but blocking is off" with a way to turn it back on.
**Milestone:** locked, reboot → Instagram is still blocked; force-stop → open Stad → red warning → Turn on → blocked again.

### 2.2 — Blocking history (escape log) (merged, PR #6)
Google Play forbids apps blocking their own uninstall, the Accessibility switch or Force stop (Accessibility API and Malware policies; see the 2.2 spec). So the Play build stays easy to turn off, and instead records when blocking was off while locked and shows it on Home ("While locked, blocking was off 2 times in the last 7 days").
**Milestone:** locked, turn the service off for a few minutes and back on → Home shows when and for how long.

### 2.4 — Tag invite (merged, PR #7; iPhone check still to do)
Tags also carry a link to `https://stadapp.cc/tag` as their last record, so an iPhone tap opens a page about Stad. Android phones without Stad already go to the Play listing through the tag's Android Application Record. Spec: `docs/superpowers/specs/2026-12-01-slice2.4-tag-invite-design.md`.
**Milestone:** a freshly paired tag still locks and unlocks with no link prompt; an iPhone tap opens the Stad page.

### 2.3 — Sneaky look
Timed peek (default 5 min) with a cooldown (default 3 h), both configurable while unlocked.

## Phase 3: Release

### 3.0 — Website (merged, PR #8)
stadapp.cc as a small static site in `website/`: home page, privacy policy, 404, shared CSS, self-hosted Overpass font, octagon logo. No JavaScript, no third-party requests. Hosting (Scaleway bucket behind Cloudflare) is set up by hand and also serves 2.4's `/tag`.

### 3.1 — Onboarding and policy
Permission onboarding, Play's prominent disclosure for the Accessibility API, keep the stadapp.cc privacy policy (from 3.0) current, real launcher icon (done early: adaptive octagon icon on yellow, PR for the Play listing pack).

### 3.2 — Ship it
Play Console listing ("Stad: NFC App Blocker"), Accessibility declaration, internal test track (the 12-tester closed test doesn't apply to an organisation account), production release, F-Droid submission.

## Later ideas (unscheduled)

- Strict F-Droid build: a separate flavour, not on Play, that blocks uninstall, the Accessibility switch and App info while locked (decided 2026-11-21; Android's safe mode still beats it)

- Schedules (auto-lock at bedtime)
- Multiple tags / profiles (work vs home)
- QR code as an alternative to NFC
- Home-screen widget showing lock state
