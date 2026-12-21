# Your 2026 Wrap-up for Android

A library module (`:wrapped`) built with Jetpack Compose. minSdk 24, compileSdk 35, Kotlin 2.1, JDK 17. Dependencies are AndroidX, Compose and kotlinx.serialization only.

## Add it to the app

Copy the `wrapped/` module into the project (or publish it to your internal Maven), then:

```kotlin
// settings.gradle.kts
include(":wrapped")

// app/build.gradle.kts
dependencies { implementation(project(":wrapped")) }
```

The versions it uses are in `gradle/libs.versions.toml`.

## Show it

```kotlin
val data = WrappedData.decode(json) // the JSON from the backend (see docs/DATA_CONTRACT.md)

// Root of the activity
Box {
    AppScaffold {
        // On Home, in a carousel with the KM card (see sample/HomeCarousel.kt).
        // On More, or alone on Home, leave out `height`: the default is 98.dp (see sample/MoreScreen.kt).
        WrappedBanner(data = data, onClick = { showWrapUp = true }, height = 117.dp, config = config)
    }
    // Last, so it can cover the whole screen.
    WrappedCover(isPresented = showWrapUp, data = data, onClose = { showWrapUp = false }, config = config)
}
```

`WrappedCover` plays the opening from the prototype: the banner's blue gradient grows until it fills the screen, then the stories start. To open the stories without the banner (e.g. from a push notification), show `WrappedScreen(data, onClose, config = config)` as a full-screen destination.

The stories draw behind the system bars. Call `enableEdgeToEdge()` in the activity, like the sample does. Back closes them, they pause when the app goes to the background, and they keep the current story on rotation.

## Configure

```kotlin
val config = WrappedConfig(
    fontFamily = FontFamily(
        Font(R.font.emprint_regular, FontWeight.Normal),
        Font(R.font.emprint_semibold, FontWeight.SemiBold),
    ),
    rankRevealThreshold = 25, // "Top X%" only shows when X ≤ 25
    isQuizEnabled = true, // turns both quizzes off
    onEvent = { event -> analytics.track(event) },
)
```

### Fonts

EMprint is not in this repo (licence). Put the font files in the app's `res/font/` and pass them as above. Without them, the system font is used. Pass the same `config` to `WrappedBanner`.

### Analytics events

`Opened`, `StoryViewed`, `QuizAnswered`, `ShareTapped`, `ShareFinished`, `Replayed`, `Completed`, `Closed`.

## Sharing

"Share My Wrap-up", "Share this wish" and the "Share this story" pill all do the same: it records a 1080 × 1920 image, saves it in the app cache and opens the Android share sheet with a caption and `shareLink`.

The library's manifest adds its own `FileProvider` (authority `${applicationId}.mobilawy.wrapped.files`), so there's nothing to set up and it won't clash with the app's provider.

## Sample app

Open `android/` in Android Studio and run **sample**. It has a fake Home and a fake More tab, both with the banner, and a switch between the heavy and light sample users.

## Code map

| Package | What's inside |
|---|---|
| `com.mobilawy.wrapped` | Public API: `WrappedBanner`, `WrappedCover`, `WrappedScreen`, `WrappedConfig`, `WrappedEvent`, `WrappedData`; story list builder, quiz, formatting |
| `…player` | `StoryPlayerState` (story clock, pause, next/back), top bar, share pill |
| `…stories` | The story screens |
| `…design` | Colours, the 375 × 812 canvas, motion, drawings (`ArtData.kt` is generated), stickers, confetti and fireworks |
| `…share` | Share card, image capture, share intents, FileProvider |

Layouts use design coordinates on a 375 × 812 canvas that scales to the screen (`Modifier.at(x, y)`). The values match the Figma/prototype numbers 1:1. Text inside the canvas ignores the system font size, because it is part of the artwork. TalkBack still reads every story.

## Differences on older phones

- Blurred glows and soft shadows need Android 9; the suspense orb's blur needs Android 12. Below that, a simpler glow or no shadow is drawn.

## Build and test

```bash
cd android
./gradlew :wrapped:testDebugUnitTest :sample:assembleDebug
```
