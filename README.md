# Mobilawy · Your 2026 Wrap-up

The year-end recap for Mobilawy users: a set of full-screen stories, like Instagram stories, that replay each user's year (time on Mobilawy, car, fuel, oil changes, odometer, roadside help, loyalty, rank). It ends with a summary the user can share and a new year wish.

This repo has two native versions of the same feature:

| Platform | Folder | Tech | Min OS |
|---|---|---|---|
| iOS | [`ios/`](ios/README.md) | Swift Package, SwiftUI | iOS 16 |
| Android | [`android/`](android/README.md) | Library module, Jetpack Compose | Android 7.0 (API 24) |

Both follow the approved prototype: same 14 stories, copy, layout (375 × 812 canvas) and motion.

> The product name is "Your 2026 Wrap-up". Code names still start with `Wrapped` (`WrappedData`, `WrappedView`…). Users never see them.

## How it works

1. The app gets the user's yearly data from the backend as JSON. See the format in [docs/DATA_CONTRACT.md](docs/DATA_CONTRACT.md).
2. It decodes it (`WrappedData.decode(...)`) and shows `WrappedBanner` in two places:
   - **Home:** a carousel with two cards, the Wrap-up card and the KM reading card. Both are 117 pt/dp tall, the next card peeks in, and two dots sit below. If the KM card is dismissed, the banner is alone at 98 pt/dp.
   - **More** (the user profile): under the user card, above "General", with 24 pt/dp around it.

   The card looks the same before and after the user plays. A tap opens the stories: the blue card grows until it fills the screen.
3. **Every number and name comes from that data.** If a section is missing or zero, its story is skipped. A new user with no activity still gets the intro, summary and wish.

```
┌──────── Mobilawy app ────────┐       ┌───── this repo ─────┐
│ GET /wrapped/2026 → JSON      │  ──►  │ WrappedData         │
│ Home + More: banner (tap)     │  ──►  │ stories + summary   │ ──► share image (1080×1920)
│ Analytics: onEvent            │  ◄──  │ WrappedEvent        │
└──────────────────────────────┘       └─────────────────────┘
```

## Stories

| # | Story | Shown when | Moves on after | Share |
|---|---|---|---|---|
| 1 | Intro | always | 6.5 s | |
| 2 | Time on Mobilawy (or "You joined this year") | `user.memberSince` | 7 s | ✓ |
| 3 | Your car | `car` | 7.5 s | ✓ |
| 4 | Quiz: guess your fills | `fuel.fills > 0` | 2.2 s after the answer | |
| 5 | Fuel | `fuel.fills > 0` | 7 s | ✓ |
| 6 | Quiz: guess your oil changes | `oil.changes > 0` | 2.2 s after the answer | |
| 7 | Oil | `oil.changes > 0` | 6.8 s | ✓ |
| 8 | Odometer reading | `odometer.km > 0` | 7.5 s | ✓ |
| 9 | Roadside assistance | `roadside.requests > 0` | 7.5 s | ✓ |
| 10 | Loyalty | points and their money value > 0 | 7.5 s | ✓ |
| 11 | Suspense | same as 12 | 4.2 s | |
| 12 | Top X% | `rank.topPercent` from 1 to `rankRevealThreshold` (default 25) | 7 s | ✓ |
| 13 | Summary | always | waits | button |
| 14 | Happy new year + wish | always | waits | button |

**Controls:** tap the right side for the next story, tap the left side to go back, hold to pause, swipe down (or press Back on Android) to close. Pausing freezes every animation, not only the timer. It also pauses when the app goes to the background or the share sheet opens. With Reduce Motion on, stories show their final state.

**Quizzes** are just for fun: they reveal the right answer and give no coins or rewards.

**Sharing** always uses the device share sheet and the same image: the summary. It never contains money amounts.

## Motion

Every animation is a function of one story clock, with the same delays, durations and cubic-bezier curves as the prototype's CSS. To change a timing, look for the same numbers in the story file on each platform:

- iOS: `ios/Sources/MobilawyWrapped/Design/Motion.swift` (`posed`, `rise`, `pop`, `keyframes`)
- Android: `android/wrapped/.../design/Motion.kt` (same names)

## Repo layout

```
shared/samples/   Sample JSON users: heavy user (all stories) and light user
shared/art/       Car, jug, tow truck… as SVG, the source of both platforms' drawings
shared/brand/     Logo SVGs, the source of both platforms' logo assets
scripts/          gen_copy.py (all text), gen_art.py (drawings), logos
docs/             Data contract
ios/              Swift Package + Example app (XcodeGen)
android/          :wrapped library + :sample app
```

## Fonts (important)

The design uses **EMprint**, Mobilawy's brand font. This repo is public, so the font files are **not** included. Font licences usually don't allow redistribution. Add the font in the Mobilawy app and pass it in:

- iOS: `WrappedConfiguration(fonts: WrappedFonts(regularName: "EMprint-Regular", semiboldName: "EMprint-Semibold"))`. These are the defaults, so registering the fonts in the app is enough.
- Android: `WrappedConfig(fontFamily = FontFamily(Font(R.font.emprint_regular), Font(R.font.emprint_semibold, FontWeight.SemiBold)))`

Without the font, the system font is used and everything still works.

## Copy and localization

All text is defined once in `scripts/gen_copy.py`. Edit it there and run `python3 scripts/gen_copy.py`: it writes the iOS `.strings` / `.stringsdict` and the Android `strings.xml` / `plurals.xml`. `**double asterisks**` mark highlighted words.

To add Arabic, add an `ar.lproj` / `values-ar` translation. Numbers and months already follow the user's locale. The layout is not mirrored.

Drawings work the same way: edit `shared/art/*.svg`, then run `python3 scripts/gen_art.py`.

## Before release: checklist for the team

- [ ] Build and run both apps on real devices next to the prototype
- [ ] Backend endpoint returning the [data contract](docs/DATA_CONTRACT.md)
- [ ] EMprint font added in the app and passed in
- [ ] Final copy reviewed (and Arabic translation if needed)
- [ ] `shareLink` points to a real landing page / deep link
- [ ] Analytics events mapped (`onEvent`)
- [ ] Banner on Home and More shown only during the campaign window (controlled by the app or a remote flag)
