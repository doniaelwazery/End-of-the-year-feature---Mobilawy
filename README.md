# Mobilawy Wrapped 2026

The year-end "Wrapped" for Mobilawy users: a set of full-screen stories, like Instagram stories, that replay each user's year (fuel, oil changes, services, loyalty points, tier, offers, rank). It ends with a summary card the user can share.

This repo has two native versions of the same feature:

| Platform | Folder | Tech | Min OS |
|---|---|---|---|
| iOS | [`ios/`](ios/README.md) | Swift Package, SwiftUI | iOS 16 |
| Android | [`android/`](android/README.md) | Library module, Jetpack Compose | Android 7.0 (API 24) |

Both versions follow the approved design: **Proposal C "Wrapped"**, drawn on a 375 × 812 canvas.

## How it works

1. The app gets the user's yearly data from the backend as JSON. See the format in [docs/DATA_CONTRACT.md](docs/DATA_CONTRACT.md).
2. The app decodes it (`WrappedData.decode(...)`) and shows `WrappedView` (iOS) or `WrappedScreen` (Android).
3. **Every number and name comes from that data.** If a section is missing or zero, its story is skipped. A new user with no activity still gets a short intro and summary.

```
┌──────── Mobilawy app ────────┐       ┌──── this repo ────┐
│ GET /wrapped/2026 → JSON      │  ──►  │ WrappedData       │
│ Home: WrappedBanner (tap)     │  ──►  │ WrappedView/Screen│ ──► share image (1080×1920)
│ Analytics: onEvent callback   │  ◄──  │ WrappedEvent      │
└──────────────────────────────┘       └───────────────────┘
```

## Stories

| # | Story | Shown when |
|---|---|---|
| 1 | Intro | always |
| 2 | Quiz: guess your litres | `fuel.litres > 0` and the quiz is enabled |
| 3 | Fuel | `fuel.litres > 0` |
| 4 | Oil changes | `oil.changes > 0` |
| 5 | Maintenance | `services.visits > 0` and at least one service in `top` |
| 6 | Loyalty | any of points, coins or cashback > 0 |
| 7 | Tier | `tier` present |
| 8 | Offers | `offers.redeemed > 0` |
| 9–10 | Suspense, then Rank "Top X%" | `rank.topPercent` from 1 to `rankRevealThreshold` (default 25) |
| 11 | Summary + share | always |

**Controls:** tap the right side for the next story, tap the left side to go back, hold to pause, swipe down (or press Back on Android) to close. The player also pauses when the app goes to the background or the share sheet opens. With Reduce Motion on, the big animations are turned off.

## Repo layout

```
shared/samples/   Sample JSON users: heavy user (all stories) and light user
shared/brand/     Logo SVGs, the source of both platforms' logo assets
scripts/          Generators: plurals (iOS stringsdict + Android plurals.xml), logos
docs/             Data contract
ios/              Swift Package + Example app (XcodeGen)
android/          :wrapped library + :sample app
.github/          CI: builds and tests both platforms on every push
```

## Fonts (important)

The design uses **EMprint**, Mobilawy's brand font. This repo is public, so the font files are **not** included. Font licences usually don't allow redistribution. Add the font in the Mobilawy app and pass it in:

- iOS: `WrappedConfiguration(fonts: WrappedFonts(regularName: "EMprint-Regular", semiboldName: "EMprint-Semibold"))`. These are the defaults, so registering the fonts in the app is enough.
- Android: `WrappedConfig(fontFamily = FontFamily(Font(R.font.emprint_regular), Font(R.font.emprint_semibold, FontWeight.SemiBold)))`

Without the font, the system font is used and everything still works.

## Copy and localization

All text is in string resources: `ios/.../en.lproj/Localizable.strings` and `android/wrapped/src/main/res/values/strings.xml`. Both use the same keys. `**double asterisks**` mark highlighted words.

Plurals are defined once in `scripts/gen_plurals.py`. Run `python3 scripts/gen_plurals.py` after editing them to regenerate both platforms.

To add Arabic, add an `ar.lproj` / `values-ar` translation. Numbers and months are already formatted by the user's locale.

## Before release: checklist for the team

- [ ] Backend endpoint returning the [data contract](docs/DATA_CONTRACT.md)
- [ ] EMprint font added in the app and passed in
- [ ] Final copy reviewed (and Arabic translation if needed)
- [ ] `shareLink` points to a real landing page / deep link
- [ ] Analytics events mapped (`onEvent`)
- [ ] Optional: Instagram Stories direct share (needs a Meta App ID; see the platform READMEs)
- [ ] Banner on Home shown only during the campaign window (controlled by the app or a remote flag)
