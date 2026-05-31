import SwiftUI
import Shared

struct FeedbackView: View {
    @Environment(\.dismiss) private var dismiss
    @State private var feedbackType = "BUG"
    @State private var content = ""
    @State private var contactInfo = ""
    @State private var isLoading = false
    @State private var showSuccess = false
    @State private var errorMessage: String?

    private let feedbackService = FeedbackServiceImpl()

    private let typeOptions = [
        ("BUG", "问题反馈"),
        ("FEATURE", "功能建议"),
        ("OTHER", "其他")
    ]

    var body: some View {
        Form {
            Section("反馈类型") {
                ForEach(typeOptions, id: \.0) { value, label in
                    Button {
                        feedbackType = value
                    } label: {
                        HStack {
                            Text(label)
                                .foregroundColor(.primary)
                            Spacer()
                            if feedbackType == value {
                                Image(systemName: "checkmark")
                                    .foregroundColor(Color(hex: "6C63FF"))
                            }
                        }
                    }
                }
            }

            Section("问题描述") {
                TextEditor(text: $content)
                    .frame(minHeight: 120)
                    .onChange(of: content) { _, newValue in
                        if newValue.count > 500 {
                            content = String(newValue.prefix(500))
                        }
                    }

                HStack {
                    Spacer()
                    Text("\(content.count) / 500")
                        .font(.caption)
                        .foregroundColor(content.count > 500 ? .red : .secondary)
                }
            }

            Section("联系方式（选填）") {
                TextField("手机号或邮箱，方便我们联系你", text: $contactInfo)
                    .textContentType(.emailAddress)
                    .onChange(of: contactInfo) { _, newValue in
                        if newValue.count > 40 {
                            contactInfo = String(newValue.prefix(40))
                        }
                    }
            }

            Section {
                Button(action: submit) {
                    HStack {
                        Spacer()
                        if isLoading {
                            ProgressView()
                        } else {
                            Text("提交反馈")
                                .fontWeight(.semibold)
                        }
                        Spacer()
                    }
                }
                .disabled(content.trimmingCharacters(in: .whitespaces).isEmpty || content.count > 500 || isLoading)
            }
        }
        .navigationTitle("用户反馈")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarLeading) {
                Button("关闭") { dismiss() }
            }
        }
        .alert("感谢你的反馈！", isPresented: $showSuccess) {
            Button("确定") { dismiss() }
        } message: {
            Text("我们会尽快处理你的反馈")
        }
        .alert("提交失败", isPresented: .constant(errorMessage != nil)) {
            Button("确定") { errorMessage = nil }
        } message: {
            Text(errorMessage ?? "")
        }
    }

    private func submit() {
        guard !content.trimmingCharacters(in: .whitespaces).isEmpty else { return }
        isLoading = true
        errorMessage = nil

        Task {
            do {
                let dto = FeedbackDTO()
                dto.type = feedbackType
                dto.content = content
                dto.contactInfo = contactInfo.isEmpty ? nil : contactInfo

                let response = try await feedbackService.submitFeedback(feedback: dto)
                await MainActor.run {
                    isLoading = false
                    if response.code == "0" {
                        showSuccess = true
                    } else {
                        errorMessage = response.message ?? "提交失败，请稍后再试"
                    }
                }
            } catch {
                await MainActor.run {
                    isLoading = false
                    errorMessage = "网络异常，请检查网络连接"
                }
            }
        }
    }
}
