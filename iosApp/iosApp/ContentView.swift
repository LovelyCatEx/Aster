import UIKit
import SwiftUI
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {
    }
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            // 让 Compose 铺满整屏，系统栏留白由 Compose 侧的 Scaffold 与 WindowInsets 处理
            .ignoresSafeArea()
    }
}
