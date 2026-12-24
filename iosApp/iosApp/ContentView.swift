import SwiftUI
import UIKit
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {
    let tabIndex: Int
    let background: UIColor

    func makeUIViewController(context: Context) -> UIViewController {
        let controller = MainViewControllerKt.MainViewController(tabIndex: Int32(tabIndex))
        controller.view.backgroundColor = background
        return controller
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
        uiViewController.view.backgroundColor = background
        uiViewController.view.window?.backgroundColor = background
    }
}

struct ContentView: View {
    @Environment(\.scenePhase) private var scenePhase
    @State private var tabTitles: [String] = [
        "Vault", "Favorites", "Authenticator", "Cards", "Notes", "Generator", "Settings",
    ]
    @State private var selectedTab: Int = 0
    @State private var tabBarVisible: Bool = false
    @State private var themeMode: String = "system"
    @State private var primaryColor: Color = Color(red: 0x3A / 255, green: 0x9F / 255, blue: 1)
    @State private var backgroundColor: Color = Color(red: 0xF8 / 255, green: 0xF9 / 255, blue: 1)

    var body: some View {
        // 离开前台时用背景色遮挡内容，避免应用切换预览泄露保险库界面
        ZStack {
            // 底部导航使用 iOS 原生 TabView，iOS 26 上自动呈现液态玻璃样式
            TabView(selection: $selectedTab) {
                tab(index: 0, systemImage: "key", selectedSystemImage: "key.fill")
                tab(index: 1, systemImage: "star", selectedSystemImage: "star.fill")
                tab(index: 2, systemImage: "clock", selectedSystemImage: "clock.fill")
                tab(index: 3, systemImage: "creditcard", selectedSystemImage: "creditcard.fill")
                tab(index: 4, systemImage: "note.text", selectedSystemImage: "note.text")
                tab(index: 5, systemImage: "wand.and.stars", selectedSystemImage: "wand.and.stars")
                tab(index: 6, systemImage: "gearshape", selectedSystemImage: "gearshape.fill")
            }
            .tint(primaryColor)
            .preferredColorScheme(preferredScheme)
            if scenePhase != .active {
                backgroundColor.ignoresSafeArea()
            }
        }
        .background(backgroundColor.ignoresSafeArea())
        .onAppear {
            IosTabTitles.shared.onChange = { titles in
                if titles.count == tabTitles.count {
                    tabTitles = titles
                }
            }
            IosTheme.shared.onChange = { syncThemeFromBridge() }
            IosTabBar.shared.onChange = { syncTabBarFromBridge() }
        }
    }

    private func syncTabBarFromBridge() {
        let visible = IosTabBar.shared.visible
        DispatchQueue.main.async {
            tabBarVisible = visible
        }
    }

    private var preferredScheme: ColorScheme? {
        switch themeMode {
        case "dark":
            return .dark
        case "light":
            return .light
        default:
            return nil
        }
    }

    private func syncThemeFromBridge() {
        let theme = IosTheme.shared
        let mode = theme.themeMode
        let primary = color(fromArgb: theme.primaryArgb)
        let background = color(fromArgb: theme.backgroundArgb)
        DispatchQueue.main.async {
            themeMode = mode
            primaryColor = primary
            backgroundColor = background
        }
    }

    private func color(fromArgb argb: Int64) -> Color {
        let value = UInt32(truncatingIfNeeded: argb)
        let alpha = Double((value >> 24) & 0xFF) / 255
        let red = Double((value >> 16) & 0xFF) / 255
        let green = Double((value >> 8) & 0xFF) / 255
        let blue = Double(value & 0xFF) / 255
        return Color(.sRGB, red: red, green: green, blue: blue, opacity: alpha)
    }

    private func tab(index: Int, systemImage: String, selectedSystemImage: String) -> some View {
        // 原生底部导航会占用安全区，量出高度后推给 Compose 避让，避免内容叠在导航下方
        GeometryReader { proxy in
            ComposeView(tabIndex: index, background: UIColor(backgroundColor))
                .ignoresSafeArea()
                .onAppear {
                    syncBottomInset(proxy.safeAreaInsets.bottom)
                }
                .onChange(of: proxy.safeAreaInsets.bottom) { bottom in
                    syncBottomInset(bottom)
                }
        }
        .toolbar(tabBarVisible ? .visible : .hidden, for: .tabBar)
        .tag(index)
        .tabItem {
            Label {
                Text(tabTitles[index])
                    .font(.system(size: 10, weight: .medium))
            } icon: {
                Image(uiImage: smallSymbol(selectedTab == index ? selectedSystemImage : systemImage))
            }
        }
    }

    private func syncBottomInset(_ bottom: CGFloat) {
        IosNativeInset.shared.updateBottomInset(bottom: Double(bottom))
    }

    private func smallSymbol(_ name: String) -> UIImage {
        let configuration = UIImage.SymbolConfiguration(pointSize: 16, weight: .regular)
        return UIImage(systemName: name, withConfiguration: configuration)
            ?? UIImage(systemName: name)
            ?? UIImage()
    }
}
