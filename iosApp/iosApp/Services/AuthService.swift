import Foundation
import Shared

struct AuthService {
    private let netService = NetService.shared
    private let settingsFactory = SettingsFactory.shared

    func requestLoginCode(phone: String) async throws -> CommonResponseDTO {
        let body: [String: Any] = ["phone": phone, "loginType": "1"]
        return try await netService.post(
            path: ConstantValue.LOGIN_VERIFY.replacingOccurrences(of: "/verify", with: "/fetchVerifyCode"),
            body: body
        )
    }

    func requestRegisterCode(phone: String) async throws -> CommonResponseDTO {
        let body: [String: Any] = ["phone": phone]
        return try await netService.post(
            path: "/api/auth/fetchVerifyCode",
            body: body
        )
    }

    func login(phone: String, verifyCode: String) async throws -> CommonResponseDTO {
        let body: [String: Any] = [
            "phone": phone,
            "verifyCode": verifyCode,
            "loginType": 1
        ]
        return try await netService.post(path: ConstantValue.LOGIN, body: body)
    }

    func register(phone: String, verifyCode: String) async throws -> CommonResponseDTO {
        let body: [String: Any] = [
            "phone": phone,
            "verifyCode": verifyCode
        ]
        return try await netService.post(path: "/api/auth/register", body: body)
    }
}
