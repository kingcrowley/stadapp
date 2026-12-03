# Stad — Product Design

## Core loop

1. **Set up (unlocked):** pick apps to block, pair a tag, grant the Accessibility permission.
2. **Lock:** tap the tag. A short confirmation ("Locked · 6 apps blocked") and a vibration.
3. **Locked:** opening a blocked app shows the block screen instead. Everything else works.
4. **Unlock:** tap the same tag. Confirmation + vibration.

## Screens

| Screen | Slice | Contents |
|--------|-------|----------|
| Home | 0 → 2.1 | Lock state, number of blocked apps, blocking-service card (from 2.1 a red warning when locked but the service is off), notification-permission card on Android 13+ (Allow / Not now), tag card (pair / re-pair; while locked, explains the lost-tag route), NFC off / missing card, entry to the block list |
| App picker | 1.1 | Searchable list of launchable apps with checkboxes. Disabled while locked |
| Block screen | 1.2 | "X is blocked by Stad. Tap your tag to unlock." with the app's icon and **Go to home screen**; Back also goes home. Sneaky-look button in 2.3 |
| Pair tag | 1.3 | Dialog: "Hold your tag to the back of the phone." → "Tag written. Tap it once more to check it." → "Tag paired." Errors for a tag that can't be written, a random-ID tag, a moved tag and a different second tag. Re-pairing replaces the old tag (unlocked only) |
| Tap feedback | 1.3 | Tapping the paired tag anywhere: one buzz + "Locked" (with a warning if no apps are chosen or the blocking service is off), two buzzes + "Unlocked". Another tag: three buzzes + "That's not your Stad tag" |
| Tag tapped by a phone without Stad | 1.3 / 2.4 | Android opens Stad's Play listing (the tag's Android Application Record; "not found" until Stad is published). An iPhone is expected to show its NFC notification for `stadapp.cc/tag`, a page that explains Stad and that the tap did nothing (pending a real iPhone check: iOS may only act on a link that is the first record) |
| Settings | 2.3 | Sneaky look length and cooldown |
| Onboarding | 3.1 | Explains the Accessibility permission (Play's prominent disclosure), NFC check, first pairing |

## Rules

- **Nothing about blocking can be changed while locked.** The block list, the paired tag, and the sneaky-look settings are read-only until you unlock. Otherwise "unlock" is just "edit the list".
- **Only the paired tag unlocks.** Any other NFC tag is ignored (with a gentle "That's not your Stad tag" message).
- **Household tags.** Anyone can pair the same tag on their own phone. Each phone keeps its own lock: a tap locks or unlocks only the phone that tapped it (2.4).
- **Never blockable:** Stad itself, the launcher, the Phone/Dialer app, emergency services. A lock must never stop someone calling for help.
- **Lost tag:** there is no in-app bypass. The documented recovery path is turning off Stad's Accessibility service in system settings, which stops blocking at once (from 2.2 the blocking history notes it). Stad stays locked until the tag is tapped, so to start over with a new tag, clear Stad's storage or reinstall it. Onboarding states this plainly.

## Strict mode (Phase 2)

| Escape route | Response | Slice |
|--------------|----------|-------|
| Reboot | Lock state persisted; Android rebinds the service, which goes Home once if it can't tell what's in front; if the service is off, a notification says "Stad is locked, but blocking is off" | 2.1 |
| Force-stop Stad | Not automatically recoverable: since Android 15 a force-stopped app stays stopped until the user opens it, and the system may disable its Accessibility service. Stad can't block Force stop (Play policy); from 2.2 a force-stop while locked is recorded in the blocking history. The saved lock state survives, but blocking is off until the user opens Stad and, if Android disabled it, re-enables Stad's Accessibility service in system settings. From 2.1, Home shows a red "locked, but blocking is off" card with **Turn on**. Onboarding says this plainly rather than promising more | 2.1 / 2.2 |
| App update | State persisted; the rebound service sends the user Home once (so the app that was open goes to the background, even an unblocked one) and blocks whatever they open next; the boot check also runs on `MY_PACKAGE_REPLACED` | 2.1 |
| Uninstall Stad | Not prevented: Google Play forbids it (Accessibility API and Malware policies). The record goes with the app | 2.2 |
| Disable Accessibility service | Not prevented (Play policy). From 2.2, recorded: Home shows "While locked, blocking was off N times in the last 7 days" with when and how long | 2.2 |

## Sneaky look (slice 2.3)

- From the block screen, "Sneaky look" opens the blocked app for **N minutes** (default 5).
- Afterwards it re-locks automatically and the button is unavailable for **M hours** (default 3), shown as "Next sneaky look in 2h 14m".
- One peek covers all blocked apps (not per app).
- N and M can only be changed while unlocked.

## Accessibility (of Stad itself)

- All UI meets Material 3 contrast and 48dp touch targets; supports font scaling and TalkBack labels.
- Lock and unlock are confirmed by text **and** haptics, not colour alone.
- The block screen must be readable by TalkBack and offer a clear way back to the home screen.
