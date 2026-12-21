# Your 2026 Wrap-up for iOS

A Swift Package (`MobilawyWrapped`) built with SwiftUI. iOS 16+, Swift 5.9+, no third-party dependencies.

## Add it to the app

Xcode → File → Add Package Dependencies → Add Local… → pick this `ios/` folder (or the Git URL once it's in your org). Then add the `MobilawyWrapped` library to the app target.

## Show it

```swift
import MobilawyWrapped

struct RootView: View {
    @State private var wrapUp: WrappedData?
    @State private var isPresented = false

    var body: some View {
        TabView {
            ScrollView {
                if let wrapUp {
                    // In a carousel with the KM card (see Example/WrappedExample/HomeCarousel.swift).
                    // Alone, leave out `height`: the default is 98.
                    WrappedBanner(data: wrapUp, height: 117, configuration: config) { isPresented = true }
                }
                // …the rest of Home
            }
            // More (user profile): the same WrappedBanner under the user card, above "General".
            // See Example/WrappedExample/MoreView.swift.
        }
        // On the root view, so it can cover the tab bar.
        .wrappedCover(isPresented: $isPresented, data: wrapUp, configuration: config)
        .task { wrapUp = try? await api.wrapUp(year: 2026) }
    }
}

// Decoding: the JSON from the backend (see docs/DATA_CONTRACT.md)
let data = try WrappedData.decode(from: jsonData)
```

`.wrappedCover` plays the opening from the prototype: the banner's blue gradient grows until it fills the screen, then the stories start. To open the stories without the banner (e.g. from a push notification), present `WrappedView(data:configuration:onClose:)` with `.fullScreenCover`.

## Configure

```swift
let config = WrappedConfiguration(
    fonts: WrappedFonts(regularName: "EMprint-Regular", semiboldName: "EMprint-Semibold"),
    rankRevealThreshold: 25,     // "Top X%" only shows when X ≤ 25
    isQuizEnabled: true,         // turns both quizzes off
    onEvent: { event in Analytics.track(event) }
)
```

### Fonts

EMprint is not in this repo (licence). Add the `.otf` files to the app target, list them under `UIAppFonts` in Info.plist, and keep the PostScript names above. If a font can't be loaded, the system font is used.

### Analytics events

`opened(storyCount:)`, `storyViewed(kind, index:)`, `quizAnswered(kind, correct:)`, `shareTapped(from:)`, `shareFinished(activity:completed:)`, `replayed`, `completed`, `closed(at:)`.

## Sharing

"Share My Wrap-up", "Share this wish" and the "Share this story" pill all do the same: it renders a 1080 × 1920 image, `WrappedShareImage.render(data:configuration:)`, and opens the system share sheet with the image, a caption and `shareLink`. Instagram, WhatsApp, Messages and "Save Image" all appear there.

**Info.plist:** add `NSPhotoLibraryAddUsageDescription`, because "Save Image" in the share sheet needs it.

## Example app

```bash
brew install xcodegen
cd ios/Example && xcodegen && open WrappedExample.xcodeproj
```

It loads the two sample users from `shared/samples/` and has a toggle between them.

## Code map

| Folder | What's inside |
|---|---|
| `Public/` | Everything the app uses: `WrappedBanner`, `.wrappedCover`, `WrappedView`, `WrappedConfiguration`, samples |
| `Model/` | `WrappedData` (Codable), story list builder, quiz answers, formatting and localization |
| `Player/` | `StoryPlayer` (story clock, pause, next/back) and the top bar |
| `Stories/` | One file per story screen |
| `Design/` | Colours, fonts, the 375 × 812 canvas, motion, drawings (`ArtData.swift` is generated), stickers, confetti and fireworks |
| `Share/` | Share card image and share sheet, Instagram helper |

Layouts use design coordinates on a 375 × 812 canvas that scales to the screen. The values match the Figma/prototype numbers 1:1, so compare positions directly.

## Tests

```bash
cd ios && xcodebuild test -scheme MobilawyWrapped -destination 'platform=iOS Simulator,name=iPhone 16'
```

They cover decoding, which stories show for which data, quiz answers, copy, the share tiles, motion and the player.
