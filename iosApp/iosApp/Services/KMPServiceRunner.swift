import Foundation
import Shared

enum KMPServiceError: LocalizedError {
    case unknown
    case kotlinError(String)

    var errorDescription: String? {
        switch self {
        case .unknown: return "未知错误"
        case .kotlinError(let msg): return msg
        }
    }
}

/// Bridges Kotlin suspend functions to Swift async/await.
/// Kotlin suspend functions are exported to Swift with a completionHandler parameter.
struct KMPServiceRunner {

    /// Generic bridge for Kotlin suspend functions that return a value.
    static func call<T>(_ block: @escaping (@escaping (T?, Error?) -> Void) -> Void) async throws -> T {
        try await withCheckedThrowingContinuation { continuation in
            block { result, error in
                if let error = error {
                    continuation.resume(throwing: KMPServiceError.kotlinError(error.localizedDescription))
                } else if let result = result {
                    continuation.resume(returning: result)
                } else {
                    continuation.resume(throwing: KMPServiceError.unknown)
                }
            }
        }
    }

    /// Bridge for Kotlin suspend functions that return void.
    static func callVoid(_ block: @escaping (@escaping (Error?) -> Void) -> Void) async throws {
        try await withCheckedThrowingContinuation { (continuation: CheckedContinuation<Void, Error>) in
            block { error in
                if let error = error {
                    continuation.resume(throwing: KMPServiceError.kotlinError(error.localizedDescription))
                } else {
                    continuation.resume()
                }
            }
        }
    }
}
