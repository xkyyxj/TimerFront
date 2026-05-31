import SwiftUI

struct LoginView: View {
    @Environment(AppState.self) private var appState
    @State private var phoneNumber = ""
    @State private var verifyCode = ""
    @State private var isLoading = false
    @State private var errorMessage: String?
    @State private var countdown = 0
    @State private var showRegister = false
    @State private var timer: Timer?

    private let authService = AuthService()

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                Spacer()

                // Logo
                Image(systemName: "timer")
                    .font(.system(size: 64))
                    .foregroundStyle(
                        LinearGradient(
                            colors: [Color(hex: "6C63FF"), Color(hex: "3B82F6")],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing
                        )
                    )
                    .padding(.bottom, 12)

                Text("Timer")
                    .font(.system(size: 32, weight: .bold))
                    .foregroundStyle(
                        LinearGradient(
                            colors: [Color(hex: "6C63FF"), Color(hex: "3B82F6")],
                            startPoint: .leading,
                            endPoint: .trailing
                        )
                    )
                    .padding(.bottom, 40)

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
                .padding(.bottom, 16)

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
                .padding(.bottom, 24)

                // Error message
                if let error = errorMessage {
                    Text(error)
                        .font(.caption)
                        .foregroundColor(.red)
                        .padding(.horizontal, 24)
                        .padding(.bottom, 8)
                }

                // Login button
                Button(action: login) {
                    Text("登录")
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
                .padding(.bottom, 16)

                // Register link
                Button("没有账号？立即注册") {
                    showRegister = true
                }
                .font(.subheadline)
                .foregroundColor(Color(hex: "6C63FF"))

                Spacer()
            }
            .overlay {
                if isLoading {
                    LoadingOverlay()
                }
            }
            .sheet(isPresented: $showRegister) {
                RegisterView()
            }
        }
    }

    private func requestCode() {
        guard phoneNumber.count >= 11 else { return }
        isLoading = true
        errorMessage = nil

        Task {
            do {
                _ = try await authService.requestLoginCode(phone: phoneNumber)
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

    private func login() {
        guard phoneNumber.count >= 11, verifyCode.count >= 4 else { return }
        isLoading = true
        errorMessage = nil

        Task {
            do {
                let response = try await authService.login(phone: phoneNumber, verifyCode: verifyCode)
                await MainActor.run {
                    isLoading = false
                    if response.code == "0",
                       let data = response.data as? LoginTokenResponseDTO {
                        appState.login(token: data.token)
                    } else {
                        errorMessage = response.message ?? "登录失败"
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
