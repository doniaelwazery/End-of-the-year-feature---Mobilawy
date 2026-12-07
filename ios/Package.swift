// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "MobilawyWrapped",
    defaultLocalization: "en",
    platforms: [.iOS(.v16)],
    products: [
        .library(name: "MobilawyWrapped", targets: ["MobilawyWrapped"])
    ],
    targets: [
        .target(
            name: "MobilawyWrapped",
            resources: [.process("Resources")]
        ),
        .testTarget(
            name: "MobilawyWrappedTests",
            dependencies: ["MobilawyWrapped"],
            resources: [.copy("Fixtures")]
        )
    ]
)
