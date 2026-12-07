import SwiftUI
import UIKit

/// Renders the shareable 1080 × 1920 story image.
public enum WrappedShareImage {
    /// Returns nil only if rendering fails.
    @MainActor
    public static func render(data: WrappedData, configuration: WrappedConfiguration = WrappedConfiguration()) -> UIImage? {
        let format = WrappedFormatter(currency: data.currency)
        let card = ShareCardView(
            data: data,
            format: format,
            showsRank: StoryBuilder.showsRank(data, configuration: configuration)
        )
        .environment(\.wrappedFonts, configuration.fonts)

        let renderer = ImageRenderer(content: card)
        renderer.scale = 3
        renderer.isOpaque = true
        return renderer.uiImage
    }
}

/// Presents the native iOS share sheet (Instagram, WhatsApp, Messages, Save Image…).
///
/// The host app's Info.plist must contain `NSPhotoLibraryAddUsageDescription`
/// for "Save Image" to work; iOS then shows its own permission alert the first time.
enum WrappedShareSheet {
    @MainActor
    static func present(image: UIImage, data: WrappedData, completion: @escaping (_ activity: String?, _ completed: Bool) -> Void) {
        let caption = ShareCaption(
            text: L10n.format("share.text", String(data.year)),
            link: data.shareLink
        )
        let controller = UIActivityViewController(activityItems: [image, caption], applicationActivities: nil)
        controller.completionWithItemsHandler = { activity, completed, _, _ in
            completion(activity?.rawValue, completed)
        }

        guard let presenter = UIApplication.shared.topViewController else {
            completion(nil, false)
            return
        }
        if let popover = controller.popoverPresentationController {
            // iPad: anchor to the bottom centre, where the share button is.
            popover.sourceView = presenter.view
            popover.sourceRect = CGRect(x: presenter.view.bounds.midX, y: presenter.view.bounds.maxY - 140, width: 1, height: 1)
            popover.permittedArrowDirections = [.down]
        }
        presenter.present(controller, animated: true)
    }
}

/// Text + link that ride along with the image. Left out for Instagram, whose
/// share extension only takes the image.
final class ShareCaption: NSObject, UIActivityItemSource {
    private let text: String
    private let link: URL?

    init(text: String, link: URL?) {
        self.text = text
        self.link = link
    }

    func activityViewControllerPlaceholderItem(_ activityViewController: UIActivityViewController) -> Any {
        text
    }

    func activityViewController(_ activityViewController: UIActivityViewController, itemForActivityType activityType: UIActivity.ActivityType?) -> Any? {
        if let type = activityType?.rawValue.lowercased(), type.contains("instagram") { return nil }
        guard let link else { return text }
        return "\(text) \(link.absoluteString)"
    }
}

/// Opens the image straight in the Instagram Stories composer (optional, not used by default).
///
/// Requirements in the host app:
/// - `LSApplicationQueriesSchemes` contains `instagram-stories`
/// - a Meta (Facebook) App ID, passed as `appID`
public enum InstagramStories {
    @MainActor
    public static var isAvailable: Bool {
        guard let url = URL(string: "instagram-stories://share") else { return false }
        return UIApplication.shared.canOpenURL(url)
    }

    /// Returns false when Instagram is not installed or the image cannot be encoded.
    @MainActor
    @discardableResult
    public static func share(image: UIImage, appID: String) -> Bool {
        guard let url = URL(string: "instagram-stories://share?source_application=\(appID)"),
              UIApplication.shared.canOpenURL(url),
              let png = image.pngData() else { return false }
        UIPasteboard.general.setItems(
            [["com.instagram.sharedSticker.backgroundImage": png]],
            options: [.expirationDate: Date().addingTimeInterval(5 * 60)]
        )
        UIApplication.shared.open(url)
        return true
    }
}

extension UIApplication {
    /// The view controller currently on top, used to present the share sheet.
    var topViewController: UIViewController? {
        let scenes = connectedScenes.compactMap { $0 as? UIWindowScene }
        let scene = scenes.first { $0.activationState == .foregroundActive } ?? scenes.first
        let window = scene?.windows.first { $0.isKeyWindow } ?? scene?.windows.first
        var top = window?.rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }
}
