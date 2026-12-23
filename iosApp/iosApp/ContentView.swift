import SwiftUI
import UIKit
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {
    let tabIndex: Int

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(tabIndex: Int32(tabIndex))
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
    }
}

struct ContentView: View {
    @State private var tabTitles: [String] = ["Vault", "Favorites", "Security", "Settings"]
    @State private var selectedTab: Int = 0

    var body: some View {
        // 底部导航使用 iOS 原生 TabView，iOS 26 上自动呈现液态玻璃样式
        TabView(selection: $selectedTab) {
            tab(index: 0, systemImage: "key", selectedSystemImage: "key.fill")
            tab(index: 1, systemImage: "star", selectedSystemImage: "star.fill")
            tab(index: 2, systemImage: "checkmark.shield", selectedSystemImage: "checkmark.shield.fill")
            tab(index: 3, systemImage: "gearshape", selectedSystemImage: "gearshape.fill")
        }
        .onAppear {
            IosTabTitles.shared.onChange = { titles in
                if titles.count == tabTitles.count {
                    tabTitles = titles
                }
            }
            IosTabSelection.shared.onChange = { index in
                let tab = index.intValue
                if tab >= 0 && tab < tabTitles.count {
                    selectedTab = tab
                }
            }
        }
    }

    private func tab(index: Int, systemImage: String, selectedSystemImage: String) -> some View {
        ComposeView(tabIndex: index)
            .ignoresSafeArea(edges: .top)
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

    private func smallSymbol(_ name: String) -> UIImage {
        let configuration = UIImage.SymbolConfiguration(pointSize: 16, weight: .regular)
        return UIImage(systemName: name, withConfiguration: configuration)
            ?? UIImage(systemName: name)
            ?? UIImage()
    }
}
