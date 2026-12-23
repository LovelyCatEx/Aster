import AsterCore
import AuthenticationServices
import UIKit

final class CredentialProviderViewController: ASCredentialProviderViewController {
    private enum Mode {
        case password
        case oneTimeCode
    }

    private var mode: Mode = .password
    private var passwordCandidates: [PasswordCandidate] = []
    private var oneTimeCodeCandidates: [OneTimeCodeCandidate] = []
    private let tableView = UITableView(frame: .zero, style: .insetGrouped)

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .systemGroupedBackground
        tableView.dataSource = self
        tableView.delegate = self
        tableView.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(tableView)
        NSLayoutConstraint.activate([
            tableView.topAnchor.constraint(equalTo: view.topAnchor),
            tableView.bottomAnchor.constraint(equalTo: view.bottomAnchor),
            tableView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            tableView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
        ])
    }

    override func prepareCredentialList(for serviceIdentifiers: [ASCredentialServiceIdentifier]) {
        loadPasswordCandidates()
    }

    @available(iOS 17.0, *)
    override func prepareCredentialList(
        for serviceIdentifiers: [ASCredentialServiceIdentifier],
        requestParameters: ASPasskeyCredentialRequestParameters
    ) {
        loadPasswordCandidates()
    }

    @available(iOS 18.0, *)
    override func prepareOneTimeCodeCredentialList(for serviceIdentifiers: [ASCredentialServiceIdentifier]) {
        loadOneTimeCodeCandidates(serviceIdentifier: serviceIdentifiers.first?.identifier)
    }

    override func prepareInterfaceToProvideCredential(for credentialIdentity: ASPasswordCredentialIdentity) {
        loadPasswordCandidates()
    }

    @available(iOS 17.0, *)
    override func prepareInterfaceToProvideCredential(for credentialRequest: ASCredentialRequest) {
        if #available(iOS 18.0, *), credentialRequest.type == .oneTimeCode {
            let identity = credentialRequest.credentialIdentity as? ASOneTimeCodeCredentialIdentity
            loadOneTimeCodeCandidates(serviceIdentifier: identity?.serviceIdentifier.identifier)
            return
        }
        loadPasswordCandidates()
    }

    @available(iOS 17.0, *)
    override func provideCredentialWithoutUserInteraction(for credentialRequest: ASCredentialRequest) {
        if #available(iOS 18.0, *), credentialRequest.type == .oneTimeCode {
            let identity = credentialRequest.credentialIdentity as? ASOneTimeCodeCredentialIdentity
            CredentialStore.loadOneTimeCode(
                recordId: identity?.recordIdentifier,
                serviceIdentifier: identity?.serviceIdentifier.identifier
            ) { [weak self] code in
                guard let self else { return }
                guard let code else {
                    self.extensionContext.cancelRequest(withError: ASExtensionError(.userInteractionRequired))
                    return
                }
                self.extensionContext.completeOneTimeCodeRequest(
                    using: ASOneTimeCodeCredential(code: code),
                    completionHandler: nil
                )
            }
            return
        }
        extensionContext.cancelRequest(withError: ASExtensionError(.userInteractionRequired))
    }

    private func loadPasswordCandidates() {
        mode = .password
        CredentialStore.loadPasswordCandidates { [weak self] candidates in
            guard let self else { return }
            self.passwordCandidates = candidates
            self.tableView.reloadData()
        }
    }

    @available(iOS 18.0, *)
    private func loadOneTimeCodeCandidates(serviceIdentifier: String?) {
        mode = .oneTimeCode
        CredentialStore.loadOneTimeCodeCandidates(serviceIdentifier: serviceIdentifier) { [weak self] candidates in
            guard let self else { return }
            self.oneTimeCodeCandidates = candidates
            self.tableView.reloadData()
            self.refreshIdentityStore(candidates)
        }
    }

    /// 把验证器条目的站点写入凭证身份库，供系统后续按站点匹配验证码请求。
    @available(iOS 18.0, *)
    private func refreshIdentityStore(_ candidates: [OneTimeCodeCandidate]) {
        let identities: [ASOneTimeCodeCredentialIdentity] = candidates.flatMap { candidate in
            candidate.serviceIdentifiers.compactMap { domain in
                let serviceIdentifier = ASCredentialServiceIdentifier(identifier: domain, type: .domain)
                return ASOneTimeCodeCredentialIdentity(
                    serviceIdentifier: serviceIdentifier,
                    label: candidate.label,
                    recordIdentifier: candidate.recordId
                )
            }
        }
        guard !identities.isEmpty else { return }
        ASCredentialIdentityStore.shared.replaceCredentialIdentities(identities) { _, _ in }
    }
}

extension CredentialProviderViewController: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        switch mode {
        case .password:
            return passwordCandidates.count
        case .oneTimeCode:
            return oneTimeCodeCandidates.count
        }
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = UITableViewCell(style: .subtitle, reuseIdentifier: nil)
        switch mode {
        case .password:
            let candidate = passwordCandidates[indexPath.row]
            cell.textLabel?.text = candidate.title
            cell.detailTextLabel?.text = candidate.username
        case .oneTimeCode:
            let candidate = oneTimeCodeCandidates[indexPath.row]
            cell.textLabel?.text = candidate.label
            cell.detailTextLabel?.text = candidate.serviceIdentifiers.joined(separator: ", ")
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        switch mode {
        case .password:
            let candidate = passwordCandidates[indexPath.row]
            let credential = ASPasswordCredential(user: candidate.username, password: candidate.password)
            extensionContext.completeRequest(using: credential, completionHandler: nil)
        case .oneTimeCode:
            guard #available(iOS 18.0, *) else { return }
            let candidate = oneTimeCodeCandidates[indexPath.row]
            CredentialStore.loadOneTimeCode(recordId: candidate.recordId, serviceIdentifier: nil) { [weak self] code in
                guard let self, let code else { return }
                self.extensionContext.completeOneTimeCodeRequest(
                    using: ASOneTimeCodeCredential(code: code),
                    completionHandler: nil
                )
            }
        }
    }
}
