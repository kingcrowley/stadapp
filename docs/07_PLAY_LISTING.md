# Stad — Play Store listing pack

What Google Play needs from **the app** before Stad can be published, for an **organisation** developer account (Little Devil Development) that is already set up. Researched 2026-12-14 from Google's Play Console Help pages (linked below); re-check them before submitting, because they change.

The listing text and graphics live in `fastlane/metadata/android/en-US/`, the layout F-Droid also reads, so one copy serves both stores.

## 1. Store listing (Grow › Store presence › Main store listing)

| Item | Play's rule | Stad | State |
|------|-------------|------|-------|
| App name | 30 characters max | `Stad: NFC App Blocker` (21) — `title.txt` | Ready |
| Short description | 80 max; no emoji, no "free", "best", "#1", no calls to action | `short_description.txt` (74) | Ready |
| Full description | 4,000 max; no keyword stuffing, no other products' names | `full_description.txt` (~2,000) | Ready, David to read |
| App icon | 512 × 512 32-bit PNG with alpha, ≤ 1 MB; full square, Play rounds the corners itself | `images/icon.png` | Ready |
| Feature graphic | 1024 × 500 JPEG or 24-bit PNG, no alpha; keep key elements central; no device frames or store badges; alt text ≤ 140 characters | `images/featureGraphic.png`. Alt text: "Stad's black stop-octagon logo with NFC waves on yellow, next to the words Stad, Tap to stop." | Ready |
| Phone screenshots | 2–8, JPEG or 24-bit PNG with **no alpha**, ≤ 8 MB each, 9:16 portrait, each side 320–3,840 px, long side ≤ 2.3 × short side; captions ≤ 20% of the image | **To take on David's phone from a release build**: 1. Home, unlocked, "3 apps blocked"; 2. App picker with ticks; 3. Pairing box ("Tap 1 of 2"); 4. Home, locked; 5. Block screen ("Instagram is blocked by Stad"). Save into `images/phoneScreenshots/` as `1.png`… | To do |
| Tablet / Chromebook screenshots | Only if Stad is offered on them | Skip: NFC hardware is required, so few tablets qualify | — |
| Preview video | Optional (YouTube, public or unlisted, no ads) | Skip for the listing; the Accessibility video below is separate | — |
| Category | One category plus tags | **Productivity** (tags: focus, digital wellbeing) | Choose in Console |
| Contact email | Required, shown publicly | `hello@stadapp.cc` (Cloudflare routing to David's inbox) | Ready |
| Website | Optional, recommended | `https://stadapp.cc` | Ready |
| Privacy policy | Required, a live public URL | `https://stadapp.cc/privacy` (must match the app: nothing collected) | Check it's live |

## 2. App content declarations (Policy › App content)

| Declaration | Answer for Stad |
|-------------|-----------------|
| Privacy policy | `https://stadapp.cc/privacy` |
| Ads | No ads |
| App access | All features work without an account, **but locking needs an NFC tag the reviewer won't have**. Say so here and point to the Accessibility video, which shows lock → block screen → unlock with a real tag. Release builds have no debug Lock button. |
| Content rating (IARC questionnaire) | Category "Utility / Productivity"; no violence, sex, gambling, user content or chat; expect *Everyone / PEGI 3* |
| Target audience | **13 and over**. Ticking any under-13 age group brings in the Families policy and its extra rules |
| Data safety | No data collected, no data shared. Stad has no internet permission; settings and the blocking history stay on the phone and are excluded from cloud backup (`data_extraction_rules.xml`) |
| Advertising ID | No (required question for apps targeting Android 13+) |
| Financial features | None (every app must answer) |
| Health, Government, News | Not a health, government or news app (answer only if Console asks) |
| **Accessibility API** (Permissions declaration) | See section 3 |

## 3. Accessibility API declaration

Stad is **not** an accessibility tool (and must never set `isAccessibilityTool`). Play asks for:

1. **Why** the AccessibilityService is used: tick *App functionality* only.
2. **Does it collect or share personal data through it?** No. It reads only the foreground app's package and activity name, keeps the last one in memory, never stores or sends it.
3. **A video link** (YouTube unlisted) that shows, in order:
   - opening Stad and reaching the disclosure (Home › **Turn on**);
   - the **whole** disclosure text, scrolling slowly if needed;
   - the **non-consent** flow first: **No thanks**, then bring the disclosure back by tapping **Turn on** again (once the service is on, Home hides **Turn on**, so this must come before consent);
   - the consent flow: **Agree** → Android's Accessibility settings → turning Stad on;
   - the core feature: tap the tag to lock, open a blocked app, block screen, tap to unlock. Add captions saying what's happening.
   - From 2.1 also mention that Stad may return to the home screen once when blocking restarts while locked.

Play's rules for the in-app disclosure (already met since slice 1.2, polished in 3.1): inside the app in normal use, not only in settings or the privacy policy; says what is accessed and why; needs an affirmative tap; separate from any other disclosure; the system's `accessibility_service_description` doesn't count.

## 4. The release itself

| Item | Rule | Stad |
|------|------|------|
| Format | Android App Bundle (`.aab`) signed with an upload key; Play App Signing holds the app key | Needs a release signing config (keystore kept off GitHub) and `./gradlew bundleRelease` |
| Target API | New apps and updates must target **Android 16 (API 36)** since 31 Aug 2026 | `targetSdk = 36` ✓ |
| Version | `versionCode` must rise every upload | Currently `0.0.1`; set 1.0.0 / code 1 for launch |
| Closed test with 12 testers for 14 days | Applies to **personal** accounts created after 13 Nov 2023 | **Not required** for an organisation account. Still worth an internal test track first to check the Play-installed build (Accessibility switch is not greyed out like on sideloaded installs) |
| Countries | Choose in Console | All, unless David wants to start with Ireland / UK |

## 5. Open before submitting

- [ ] Phone screenshots (section 1).
- [ ] Accessibility video recorded and uploaded unlisted (section 3).
- [ ] Release signing + first `.aab` (slice 3.2).
- [ ] Slice 3.1 onboarding: the disclosure flow the video shows should be the final one.
- [ ] `/privacy` and `/tag` live on stadapp.cc.
- [ ] Once published, the tag's AAR (slice 1.3) starts sending phones without Stad to the listing.

## Sources

- [Preview assets](https://support.google.com/googleplay/android-developer/answer/9866151) — icon, feature graphic, screenshots, short description rules
- [Create and set up your app](https://support.google.com/googleplay/android-developer/answer/113469) — name / description limits, contact details
- [Prepare your app for review](https://support.google.com/googleplay/android-developer/answer/9859455) — App content declarations
- [Use of the AccessibilityService API](https://support.google.com/googleplay/android-developer/answer/10964491) — declaration and video
- [Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878)
- [Testing requirements for new personal accounts](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Financial features declaration](https://support.google.com/googleplay/android-developer/answer/13849271)
