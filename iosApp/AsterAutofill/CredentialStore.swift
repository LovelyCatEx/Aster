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

    static func loadOneTimeCodes(completion: @escaping ([String]) -> Void) {
        AutofillBridge.shared.loadOneTimeCodes { codes, _ in
            DispatchQueue.main.async {
                completion(codes ?? [])
            }
        }
    }
}
