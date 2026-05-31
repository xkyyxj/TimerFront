import Foundation
import Shared

@Observable
class AppState {
    var isLoggedIn: Bool = false
    var isLoading: Bool = false
    var errorMessage: String?

    private let settingsFactory = SettingsFactory.shared

    init() {
        isLoggedIn = settingsFactory.isLogged()
    }

    func login(token: String) {
        settingsFactory.saveToken(token: token)
        isLoggedIn = true
    }

    func logout() {
        settingsFactory.clearToken()
        isLoggedIn = false
    }

    func validateToken() async -> Bool {
        do {
            let response: CommonResponseDTO = try await KMPServiceRunner.run {
                NetService.shared.get(path: ConstantValue.LOGIN_VERIFY, queryParams: nil)
            }
            let valid = response.code == "0"
            if !valid {
                logout()
            }
            return valid
        } catch {
            logout()
            return false
        }
    }
}
