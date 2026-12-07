# Mobilawy Wrapped for Android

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

// On Home
WrappedBanner(year = data.year, onClick = { navController.navigate("wrapped") })

// Full-screen destination
composable("wrapped") {
    WrappedScreen(data = data, config = config, onClose = { navController.popBackStack() })
}
```

`WrappedScreen` fills the window and draws behind the system bars. Call `enableEdgeToEdge()` in the activity, like the sample does. It handles Back (closes), pauses when the app goes to the background, and keeps its place on rotation or process death.

## Configure

```kotlin
val config = WrappedConfig(
    fontFamily = FontFamily(
        Font(R.font.emprint_regular, FontWeight.Normal),
        Font(R.font.emprint_semibold, FontWeight.SemiBold),
    ),
    rankRevealThreshold = 25, // "Top X%" only shows when X ≤ 25
    isQuizEnabled = true,
    onEvent = { event -> analytics.track(event) },
)
```

### Fonts

EMprint is not in this repo (licence). Put the font files in the app's `res/font/` and pass them as above. Without them, the system font is used. Pass the same `fontFamily` to `WrappedBanner`.

### Analytics events

`Opened`, `StoryViewed`, `QuizAnswered`, `ShareTapped`, `ShareFinished`, `Replayed`, `Completed`, `Closed`.

## Sharing

"Share My Wrapped" records a 1080 × 1920 image, saves it in the app cache and opens the Android share sheet with a caption and `shareLink`.

The library's manifest adds its own `FileProvider` (authority `${applicationId}.mobilawy.wrapped.files`), so there's nothing to set up and it won't clash with the app's provider.

### Optional: share straight to an Instagram Story

```kotlin
val uri = WrappedSharer.saveImage(context, bitmap, data.year)
WrappedSharer.instagramStoriesIntent(context, uri, facebookAppId = "<META_APP_ID>")
    ?.let(context::startActivity)
```

This needs a Meta App ID. The `<queries>` entry for Instagram is already in the library manifest.

## Sample app

Open `android/` in Android Studio and run **sample**. It has a fake Home with the banner and a switch between the heavy and light sample users. CI also uploads a debug APK on every push (Actions → Android → Artifacts).

## Code map

| Package | What's inside |
|---|---|
| `com.mobilawy.wrapped` | Public API: `WrappedScreen`, `WrappedBanner`, `WrappedConfig`, `WrappedEvent`, `WrappedData`; story list builder, quiz, formatting |
| `…player` | `StoryPlayerState` (timing, pause, next/back), top bar, share pill |
| `…stories` | The story screens |
| `…design` | Colours, the 375 × 812 canvas, motion, stickers, confetti |
| `…share` | Share card, image capture, share intents, FileProvider |

Layouts use design coordinates on a 375 × 812 canvas that scales to the screen (`Modifier.at(x, y)`). The values match the Figma/prototype numbers 1:1. Text inside the canvas ignores the system font size, because it is part of the artwork. TalkBack still reads every story.

## Build and test

```bash
cd android
./gradlew :wrapped:testDebugUnitTest :sample:assembleDebug
```
