# Mobilawy Wrapped for iOS

A Swift Package (`MobilawyWrapped`) built with SwiftUI. iOS 16+, Swift 5.9+, no third-party dependencies.

## Add it to the app

Xcode → File → Add Package Dependencies → Add Local… → pick this `ios/` folder (or the Git URL once it's in your org). Then add the `MobilawyWrapped` library to the app target.

## Show it

```swift
import MobilawyWrapped

struct HomeView: View {
    @State private var wrapped: WrappedData?
    @State private var isPresented = false

    var body: some View {
        ScrollView {
            if let wrapped {
                WrappedBanner(year: wrapped.year) { isPresented = true }
            }
            // …the rest of Home
        }
        .fullScreenCover(isPresented: $isPresented) {
            if let wrapped {
                WrappedView(data: wrapped, configuration: config) { isPresented = false }
            }
        }
        .task { wrapped = try? await api.wrapped(year: 2026) }
    }
}

// Decoding: the JSON from the backend (see docs/DATA_CONTRACT.md)
let data = try WrappedData.decode(from: jsonData)
```

`WrappedView` fills the screen and draws its background edge to edge. Present it with `.fullScreenCover`. On iOS 18+ you can use a zoom transition from the banner; see `Example/`.

## Configure

```swift
let config = WrappedConfiguration(
    fonts: WrappedFonts(regularName: "EMprint-Regular", semiboldName: "EMprint-Semibold"),
    rankRevealThreshold: 25,     // "Top X%" only shows when X ≤ 25
    isQuizEnabled: true,
    onEvent: { event in Analytics.track(event) }
)
```

### Fonts

EMprint is not in this repo (licence). Add the `.otf` files to the app target, list them under `UIAppFonts` in Info.plist, and keep the PostScript names above. If a font can't be loaded, the system font is used.

### Analytics events

`opened(storyCount:)`, `storyViewed(kind, index:)`, `quizAnswered(correct:)`, `shareTapped(from:)`, `shareFinished(activity:completed:)`, `replayed`, `completed`, `closed(at:)`.

## Sharing

"Share My Wrapped" (and the "Share this story" pill) renders a 1080 × 1920 image, `WrappedShareImage.render(data:configuration:)`, and opens the system share sheet with the image, a caption and `shareLink`. Instagram, WhatsApp, Messages and "Save Image" all appear there.

**Info.plist:** add `NSPhotoLibraryAddUsageDescription`, because "Save Image" in the share sheet needs it.

### Optional: share straight to an Instagram Story

```swift
if InstagramStories.isAvailable, let image = WrappedShareImage.render(data: data) {
    InstagramStories.share(image: image, appID: "<META_APP_ID>")
}
```

This needs a Meta App ID and `instagram-stories` in `LSApplicationQueriesSchemes` in Info.plist.

## Example app

```bash
brew install xcodegen
cd ios/Example && xcodegen && open WrappedExample.xcodeproj
```

It loads the two sample users from `shared/samples/` and has a toggle between them.

## Code map

| Folder | What's inside |
|---|---|
| `Public/` | Everything the app uses: `WrappedView`, `WrappedBanner`, `WrappedConfiguration`, samples |
| `Model/` | `WrappedData` (Codable), story list builder, quiz answers, formatting and localization |
| `Player/` | `StoryPlayer` (timing, pause, next/back) and the top bar |
| `Stories/` | One file per story screen |
| `Design/` | Colours, fonts, the 375 × 812 canvas, motion, stickers, confetti |
| `Share/` | Share card image and share sheet, Instagram helper |

Layouts use design coordinates on a 375 × 812 canvas that scales to the screen. The values match the Figma/prototype numbers 1:1, so compare positions directly.

## Tests

```bash
cd ios && xcodebuild test -scheme MobilawyWrapped -destination 'platform=iOS Simulator,name=iPhone 16'
```

They cover decoding, which stories show for which data, quiz answers, tier progress, the offer fan, copy and the player.
