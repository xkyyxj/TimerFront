import SwiftUI

struct RegisterView: View {
    @Environment(AppState.self) private var appState
    @Environment(\.dismiss) private var dismiss
    @State private var phoneNumber = ""
    @State private var verifyCode = ""
    @State private var isLoading = false
    @State private var errorMessage: String?
    @State private var countdown = 0
    @State private var timer: Timer?

    private let authService = AuthService()

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 24) {
                    // Header
                    VStack(spacing: 8) {
                        Image(systemName: "person.badge.plus")
                            .font(.system(size: 48))
                            .foregroundStyle(
                                LinearGradient(
                                    colors: [Color(hex: "6C63FF"), Color(hex: "3B82F6")],
                                    startPoint: .topLeading,
                                    endPoint: .bottomTrailing
                                )
                            )
                        Text("创建账号")
                            .font(.title2)
                            .fontWeight(.bold)
                    }
                    .padding(.top, 40)

                    // Phone number
                    VStack(alignment: .leading, spacing: 8) {
                        Text("手机号")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                        HStack {
                            Image(systemName: "phone")
                                .foregroundColor(.secondary)
                                .frame(width: 20)
                            TextField("请输入手机号", text: $phoneNumber)
                                .keyboardType(.phonePad)
                                .textContentType(.telephoneNumber)
                        }
                        .padding()
                        .background(Color(.systemGray6))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    .padding(.horizontal, 24)

                    // Verify code
                    VStack(alignment: .leading, spacing: 8) {
                        Text("验证码")
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                        HStack {
                            Image(systemName: "lock")
                                .foregroundColor(.secondary)
                                .frame(width: 20)
                            TextField("请输入验证码", text: $verifyCode)
                                .keyboardType(.numberPad)
                                .textContentType(.oneTimeCode)

                            Button(action: requestCode) {
                                Text(countdown > 0 ? "\(countdown)s" : "获取验证码")
                                    .font(.subheadline)
                                    .fontWeight(.medium)
                                    .foregroundColor(countdown > 0 ? .secondary : Color(hex: "6C63FF"))
                            }
                            .disabled(countdown > 0 || phoneNumber.count < 11)
                        }
                        .padding()
                        .background(Color(.systemGray6))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    .padding(.horizontal, 24)

                    if let error = errorMessage {
                        Text(error)
                            .font(.caption)
                            .foregroundColor(.red)
                            .padding(.horizontal, 24)
                    }

                    // Register button
                    Button(action: register) {
                        Text("注册")
                            .font(.headline)
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding()
                            .background(
                                LinearGradient(
                                    colors: [Color(hex: "6C63FF"), Color(hex: "3B82F6")],
                                    startPoint: .leading,
                                    endPoint: .trailing
                                )
                            )
                            .clipShape(RoundedRectangle(cornerRadius: 14))
                    }
                    .disabled(phoneNumber.count < 11 || verifyCode.count < 4 || isLoading)
                    .padding(.horizontal, 24)

                    Spacer()
                }
            }
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("取消") { dismiss() }
                }
            }
            .overlay {
                if isLoading {
                    LoadingOverlay()
                }
            }
        }
    }

    private func requestCode() {
        guard phoneNumber.count >= 11 else { return }
        isLoading = true
        errorMessage = nil

        Task {
            do {
                _ = try await authService.requestRegisterCode(phone: phoneNumber)
                await MainActor.run {
                    isLoading = false
                    startCountdown()
                }
            } catch {
                await MainActor.run {
                    isLoading = false
                    errorMessage = "获取验证码失败，请重试"
                }
            }
        }
    }

    private func register() {
        guard phoneNumber.count >= 11, verifyCode.count >= 4 else { return }
        isLoading = true
        errorMessage = nil

        Task {
            do {
                let response = try await authService.register(phone: phoneNumber, verifyCode: verifyCode)
                await MainActor.run {
                    isLoading = false
                    if response.code == "200",
                       let data = response.data as? LoginTokenResponseDTO {
                        appState.login(token: data.token)
                        dismiss()
                    } else {
                        errorMessage = response.message ?? "注册失败"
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

    private func startCountdown() {
        countdown = 60
        timer?.invalidate()
        timer = Timer.scheduledTimer(withTimeInterval: 1.0, repeats: true) { _ in
            Task { @MainActor in
                if countdown > 0 {
                    countdown -= 1
                } else {
                    timer?.invalidate()
                    timer = nil
                }
            }
        }
    }
}
