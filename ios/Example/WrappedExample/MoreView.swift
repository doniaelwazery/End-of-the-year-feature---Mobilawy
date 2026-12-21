import SwiftUI

/// Stands in for Mobilawy's More tab (the user profile). It shows where the banner
/// goes: under the user card, above "General", with 24pt around it.
struct MoreView<Banner: View>: View {
    private let banner: Banner
    @State private var notifications = true

    init(@ViewBuilder banner: () -> Banner) {
        self.banner = banner()
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                userCard
                banner
                section("General") {
                    row("My vehicles", icon: "car.fill")
                    row("Maintenance logs", icon: "wrench.and.screwdriver.fill")
                    row("Spare Parts", icon: "gearshape.fill")
                }
                oilCard
                section("Settings") {
                    Toggle(isOn: $notifications) { label("Notifications", icon: "bell.fill") }
                        .tint(MoreColor.blue)
                        .padding(.horizontal, 20)
                        .frame(height: 60)
                    row("Change Language", icon: "globe")
                    row("Terms & Conditions", icon: "doc.text.fill")
                    row("Privacy Policy", icon: "checkmark.shield.fill")
                }
            }
            .padding(20)
        }
        .background(MoreColor.page.ignoresSafeArea())
    }

    private var userCard: some View {
        HStack(spacing: 16) {
            Text("MR")
                .font(.title2.weight(.semibold))
                .foregroundColor(MoreColor.blue)
                .frame(width: 68, height: 68)
                .background(Circle().fill(MoreColor.page))
                .overlay(Circle().stroke(MoreColor.blue, lineWidth: 2))
            VStack(alignment: .leading, spacing: 4) {
                Text("Mohamad Rashed").font(.headline).foregroundColor(MoreColor.blue)
                Text("01000000000").font(.subheadline).foregroundColor(.secondary)
                Text("Gold")
                    .font(.caption.weight(.semibold))
                    .foregroundColor(.black)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 3)
                    .background(Capsule().fill(MoreColor.gold))
            }
            Spacer(minLength: 0)
        }
        .padding(16)
        .background(RoundedRectangle(cornerRadius: 12).fill(Color.white))
    }

    private var oilCard: some View {
        HStack {
            VStack(alignment: .leading, spacing: 4) {
                Text("Find Your Perfect Oil").font(.subheadline.weight(.semibold))
                Text("Find the right oil match for your car.").font(.footnote)
            }
            Spacer(minLength: 0)
            Image(systemName: "chevron.right")
        }
        .foregroundColor(.white)
        .padding(16)
        .background(RoundedRectangle(cornerRadius: 12).fill(MoreColor.blue))
    }

    private func section<Rows: View>(_ title: String, @ViewBuilder rows: () -> Rows) -> some View {
        VStack(alignment: .leading, spacing: 16) {
            Text(title).font(.subheadline.weight(.semibold)).foregroundColor(.black)
            VStack(spacing: 0) { rows() }
                .background(RoundedRectangle(cornerRadius: 12).fill(Color.white))
        }
    }

    private func row(_ title: String, icon: String) -> some View {
        HStack {
            label(title, icon: icon)
            Spacer(minLength: 0)
            Image(systemName: "chevron.right").foregroundColor(.gray)
        }
        .padding(.horizontal, 20)
        .frame(height: 60)
    }

    private func label(_ title: String, icon: String) -> some View {
        HStack(spacing: 8) {
            Image(systemName: icon).foregroundColor(.gray).frame(width: 24)
            Text(title).font(.subheadline).foregroundColor(.black)
        }
    }
}

private enum MoreColor {
    static let blue = Color(red: 12 / 255, green: 71 / 255, blue: 157 / 255)
    static let gold = Color(red: 217 / 255, green: 181 / 255, blue: 96 / 255)
    static let page = Color(red: 241 / 255, green: 242 / 255, blue: 242 / 255)
}
