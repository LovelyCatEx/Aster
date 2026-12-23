import AsterCore
import Foundation

/// 通过 Kotlin 桥接读取共享数据库中的自动填充候选项。
enum CredentialStore {
    static func loadPasswordCandidates(completion: @escaping ([PasswordCandidate]) -> Void) {
        AutofillBridge.shared.loadPasswordCandidates { candidates, _ in
            DispatchQueue.main.async {
                completion(candidates ?? [])
            }
        }
    }

    static func loadOneTimeCodeCandidates(
        serviceIdentifier: String?,
        completion: @escaping ([OneTimeCodeCandidate]) -> Void
    ) {
        AutofillBridge.shared.loadOneTimeCodeCandidates(serviceIdentifier: serviceIdentifier) { candidates, _ in
            DispatchQueue.main.async {
                completion(candidates ?? [])
            }
        }
    }

    static func loadOneTimeCode(
        recordId: String?,
        serviceIdentifier: String?,
        completion: @escaping (String?) -> Void
    ) {
        AutofillBridge.shared.loadOneTimeCode(recordId: recordId, serviceIdentifier: serviceIdentifier) { code, _ in
            DispatchQueue.main.async {
                completion(code)
            }
        }
    }
}
