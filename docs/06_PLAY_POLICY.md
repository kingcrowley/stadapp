# Stad — Play Store Policy

The biggest risk to release is Google Play's review of how Stad uses the **Accessibility API**. This document tracks what Play requires and how Stad meets it. Every slice that touches permissions must keep it accurate. Re-check the linked policy pages before Phase 3, because they change.

## Accessibility API

App blockers may use an AccessibilityService, but it is a restricted use:

| Requirement | How Stad meets it | Slice |
|-------------|-------------------|-------|
| Declare the Accessibility use in the Play Console (permission declaration form) with a video of the feature | Declaration + screen recording of lock → block screen → unlock. From 2.1 the declaration also says Stad may return to the home screen once when blocking restarts while locked (after a reboot or update) | 3.2 |
| **Prominent disclosure** in-app before the user enables the service: what is accessed, why, and that it is required | Dedicated onboarding screen before sending the user to system settings; must be shown in normal app flow, not only in a privacy policy | 3.1 |
| Affirmative user consent | "I understand" button on that screen; Stad never enables the service itself | 3.1 |
| Not used to collect personal or sensitive data | The service reads only the foreground app's package name and activity class, uses them to decide whether to block, keeps the last package in memory only, and never stores or logs it. Stad stores only the user's own settings on the device: the block list (1.1), the lock state (1.2), the paired tag's UID (1.3), the blocking history (when blocking was off while locked, 2.2) and sneaky-look timings (2.3). Nothing leaves the device; no network permission. The link to `stadapp.cc/tag` on tags (2.4) is opened by other phones' browsers, never by Stad | 1.2 |
| Never prevents disabling or uninstalling | Play: the Accessibility API "cannot be used to … prevent the ability for users to disable or uninstall any app or service". Stad only records, on the phone, when blocking was off while locked; the disclosure says so. Data safety stays "No data collected" | 2.2 |
| Service config is minimal | `res/xml/blocker_accessibility_service.xml` subscribes only to window-state changes, `canRetrieveWindowContent="false"`, not an `isAccessibilityTool` | 1.2 |
| Prominent disclosure before the permission | From 1.2: Home's **Turn on** opens a dialog saying what is accessed (which app and screen are open: the package name and the screen's activity name), why (to cover blocked apps), that it's required for blocking, and that nothing is stored or sent, with an explicit **Agree**; dismissing it is not consent and doesn't open settings. Stad never turns the service on itself. 3.1 polishes this into onboarding | 1.2 / 3.1 |

## Other permissions

| Permission | Play notes | Plan |
|-----------|-----------|------|
| `QUERY_ALL_PACKAGES` | Restricted; needs a declaration and justification | Not used. Slice 1.1 declares `<queries>` for LAUNCHER, HOME, DIAL, SENDTO and SETTINGS intents; slice 1.2 adds the `android.view.InputMethod` service intent, to find enabled keyboards so they are never blocked. No other queries |
| Device admin (uninstall protection) | Malware policy: "Don't use device admin features to block uninstallation" | Not used. Stad never prevents disabling, stopping or uninstalling itself (2.2) |
| `RECEIVE_BOOT_COMPLETED`, `NFC`, `VIBRATE` | Normal permissions | `NFC` and `VIBRATE` from 1.3 (tag reading/writing and tap feedback). The manifest requires NFC hardware, so Play only offers Stad to phones with NFC. `RECEIVE_BOOT_COMPLETED` from 2.1: check after boot that blocking is still on |
| `POST_NOTIFICATIONS` | Runtime permission (Android 13+), no declaration | From 2.1, for one notification: "Stad is locked, but blocking is off". Asked from a Home card with **Not now**; Stad works without it |

## Store listing and accounts

The full listing checklist, with the text and graphics, is `docs/07_PLAY_LISTING.md`.


- **Privacy policy URL** required: host at `https://stadapp.cc/privacy` (Scaleway bucket behind Cloudflare). Plain statement: no data collected or shared.
- **Data safety form:** "No data collected", "No data shared".
- **Target API level:** must meet Play's current target-SDK requirement at upload time. Since 31 Aug 2026 that is API 36 for new apps and updates; Stad targets 36.
- **Closed test rule:** only *personal* developer accounts created after 13 Nov 2023 must run a closed test with 12 testers for 14 days. Stad publishes from Little Devil Development's **organisation** account, so it doesn't apply; an internal test track is still the first step.
- **Name:** "Stad: NFC App Blocker". Avoid other products' names in the listing or keywords.

## F-Droid

- Must build from source with no proprietary dependencies (no Google Play Services, Firebase, or closed analytics). Keep it that way.
- Anti-features to expect: none planned.
