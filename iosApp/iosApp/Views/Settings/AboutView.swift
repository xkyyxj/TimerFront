import SwiftUI

struct AboutView: View {
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        List {
            Section {
                VStack(spacing: 12) {
                    Image(systemName: "timer")
                        .font(.system(size: 56))
                        .foregroundStyle(
                            LinearGradient(
                                colors: [Color(hex: "6C63FF"), Color(hex: "3B82F6")],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing
                            )
                        )

                    Text("Timer")
                        .font(.title)
                        .fontWeight(.bold)

                    Text("v1.0.0")
                        .font(.subheadline)
                        .foregroundColor(.secondary)

                    Text("一款简洁高效的个人时间管理工具\n帮助你专注做事、管理待办、养成好习惯")
                        .font(.subheadline)
                        .foregroundColor(.secondary)
                        .multilineTextAlignment(.center)
                        .lineSpacing(4)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 8)
            }

            Section("应用信息") {
                InfoRow(label: "开发框架", value: "Kotlin Multiplatform + SwiftUI")
                InfoRow(label: "支持平台", value: "Android, iOS, Windows, macOS, Linux, Web")
                InfoRow(label: "最后更新", value: "2025年5月")
            }

            Section("联系我们") {
                HStack {
                    Text("邮箱")
                    Spacer()
                    Text("support@timer-app.com")
                        .foregroundColor(.secondary)
                }

                HStack {
                    Text("网站")
                    Spacer()
                    Text("www.timer-app.com")
                        .foregroundColor(.secondary)
                }
            }

            Section {
                Text("Copyright 2025 Timer Team")
                    .font(.caption)
                    .foregroundColor(.secondary)
                    .frame(maxWidth: .infinity, alignment: .center)
            }
        }
        .navigationTitle("关于")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button("关闭") { dismiss() }
            }
        }
    }
}

struct InfoRow: View {
    let label: String
    let value: String

    var body: some View {
        HStack {
            Text(label)
            Spacer()
            Text(value)
                .foregroundColor(.secondary)
        }
    }
}
