import SwiftUI

struct HomeView: View {
    @Environment(AppState.self) private var appState
    @State private var selectedTab = 0
    @State private var isValidating = true

    var body: some View {
        Group {
            if isValidating {
                LoadingOverlay(message: "验证登录状态...")
            } else {
                TabView(selection: $selectedTab) {
                    Tab("待办", systemImage: "checklist", value: 0) {
                        NavigationStack {
                            TodoListView()
                        }
                    }

                    Tab("打卡", systemImage: "checkmark.circle", value: 1) {
                        NavigationStack {
                            CheckInListView()
                        }
                    }

                    Tab("专注", systemImage: "timer", value: 2) {
                        NavigationStack {
                            FocusView()
                        }
                    }

                    Tab("设置", systemImage: "gearshape", value: 3) {
                        NavigationStack {
                            SettingsView()
                        }
                    }
                }
            }
        }
        .task {
            let valid = await appState.validateToken()
            isValidating = false
            if !valid {
                appState.logout()
            }
        }
    }
}
