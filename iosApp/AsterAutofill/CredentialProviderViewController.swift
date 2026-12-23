import AsterCore
import AuthenticationServices
import UIKit

final class CredentialProviderViewController: ASCredentialProviderViewController {
    private var candidates: [PasswordCandidate] = []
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
        requestParameters: ASCredentialRequest
    ) {
        loadPasswordCandidates()
    }

    override func prepareInterfaceToProvideCredential(for credentialIdentity: ASPasswordCredentialIdentity) {
        loadPasswordCandidates()
    }

    @available(iOS 17.0, *)
    override func prepareInterfaceToProvideCredential(for credentialRequest: ASCredentialRequest) {
        loadPasswordCandidates()
    }

    @available(iOS 17.0, *)
    override func provideCredentialWithoutUserInteraction(for credentialRequest: ASCredentialRequest) {
        if credentialRequest is ASOneTimeCodeCredentialRequest {
            CredentialStore.loadOneTimeCodes { [weak self] codes in
                guard let self else { return }
                guard let code = codes.first else {
                    self.extensionContext.cancelRequest(withError: ASExtensionError(.credentialIdentityNotFound))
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
        CredentialStore.loadPasswordCandidates { [weak self] candidates in
            guard let self else { return }
            self.candidates = candidates
            self.tableView.reloadData()
        }
    }
}

extension CredentialProviderViewController: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        candidates.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = UITableViewCell(style: .subtitle, reuseIdentifier: nil)
        let candidate = candidates[indexPath.row]
        cell.textLabel?.text = candidate.title
        cell.detailTextLabel?.text = candidate.username
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let candidate = candidates[indexPath.row]
        let credential = ASPasswordCredential(user: candidate.username, password: candidate.password)
        extensionContext.completeRequest(using: credential, completionHandler: nil)
    }
}
