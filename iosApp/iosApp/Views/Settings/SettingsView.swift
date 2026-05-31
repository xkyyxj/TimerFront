import SwiftUI
import Shared

struct SettingsView: View {
    @Environment(AppState.self) private var appState
    @State private var userInfo: UserInfoDTO?
    @State private var isDarkMode = false
    @State private var showFeedback = false
    @State private var showAbout = false
    @State private var showPrivacy = false
    @State private var showLogoutConfirm = false

    private let settingsFactory = SettingsFactory.shared
    private let userOperation = UserOperationImpl()

    var body: some View {
        List {
            // User header
            Section {
                HStack(spacing: 14) {
                    Circle()
                        .fill(
                            LinearGradient(
                                colors: [Color(hex: "6C63FF"), Color(hex: "3B82F6")],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )
                        .frame(width: 56, height: 56)
                        .overlay {
                            Image(systemName: "person.fill")
                                .font(.title2)
                                .foregroundColor(.white)
                        }

                    VStack(alignment: .leading, spacing: 4) {
                        Text(userInfo?.username ?? "用户")
                            .font(.headline)
                        Text(userInfo?.phone ?? "")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                    }
                }
                .padding(.vertical, 4)
            }

            // General settings
            Section("通用设置") {
                HStack {
                    Label("外观", systemImage: "moon.circle")
                    Spacer()
                    Toggle("", isOn: $isDarkMode)
                        .tint(Color(hex: "6C63FF"))
                        .onChange(of: isDarkMode) { _, newValue in
                            settingsFactory.saveDarkMode(enabled: newValue)
                        }
                }

                NavigationLink {
                    Text("通知设置")
                        .navigationTitle("通知")
                } label: {
                    Label("通知", systemImage: "bell")
                }

                HStack {
                    Label("语言", systemImage: "globe")
                    Spacer()
                    Text("简体中文")
                        .foregroundColor(.secondary)
                }
            }

            // Security
            Section("安全与隐私") {
                Button {
                    showPrivacy = true
                } label: {
                    Label("隐私政策", systemImage: "lock.shield")
                        .foregroundColor(.primary)
                }
            }

            // Support
            Section("支持与反馈") {
                Button {
                    showFeedback = true
                } label: {
                    Label("用户反馈", systemImage: "envelope")
                        .foregroundColor(.primary)
                }

                Button {
                    showAbout = true
                } label: {
                    Label("关于", systemImage: "info.circle")
                        .foregroundColor(.primary)
                }
            }

            // Logout
            Section {
                Button(role: .destructive) {
                    showLogoutConfirm = true
                } label: {
                    HStack {
                        Spacer()
                        Text("退出登录")
                            .fontWeight(.medium)
                        Spacer()
                    }
                }
            }
        }
        .navigationTitle("设置")
        .sheet(isPresented: $showFeedback) {
            NavigationStack {
                FeedbackView()
            }
        }
        .sheet(isPresented: $showAbout) {
            NavigationStack {
                AboutView()
            }
        }
        .sheet(isPresented: $showPrivacy) {
            NavigationStack {
                PrivacyPolicyView()
            }
        }
        .alert("确认退出", isPresented: $showLogoutConfirm) {
            Button("取消", role: .cancel) {}
            Button("退出", role: .destructive) {
                appState.logout()
            }
        } message: {
            Text("确定要退出登录吗？")
        }
        .task {
            await loadUserInfo()
        }
        .onAppear {
            isDarkMode = settingsFactory.isDarkMode()
        }
    }

    private func loadUserInfo() async {
        do {
            userInfo = try await userOperation.getUserInfo()
        } catch {
            print("获取用户信息失败: \(error)")
        }
    }
}
