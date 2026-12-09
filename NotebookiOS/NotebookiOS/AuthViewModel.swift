import Foundation
import Observation
import FirebaseAuth

/// Holds the Firebase user and exposes login, register, logout and the /authed call.
@Observable
final class AuthViewModel {
    var user: User?
    var isLoading = false
    var errorMessage: String?
    var apiResult = ""

    private var handle: AuthStateDidChangeListenerHandle?
    private let apiBase = "http://localhost:3000"

    init() {
        // Fires on launch with the persisted user (if any) and on every login/logout.
        handle = Auth.auth().addStateDidChangeListener { [weak self] _, user in
            self?.user = user
        }
    }

    func login(email: String, password: String) async {
        errorMessage = nil
        guard !email.trimmingCharacters(in: .whitespaces).isEmpty, !password.isEmpty else {
            errorMessage = "Enter your email and password."
            return
        }
        isLoading = true
        defer { isLoading = false }
        do {
            try await Auth.auth().signIn(withEmail: email.trimmingCharacters(in: .whitespaces), password: password)
        } catch {
            errorMessage = Self.message(for: error)
        }
    }

    func register(email: String, password: String, confirm: String) async {
        errorMessage = nil
        guard email.contains("@"), email.contains(".") else { errorMessage = "Enter a valid email address."; return }
        guard password.count >= 6 else { errorMessage = "Password must be at least 6 characters."; return }
        guard password == confirm else { errorMessage = "Passwords do not match."; return }
        isLoading = true
        defer { isLoading = false }
        do {
            try await Auth.auth().createUser(withEmail: email.trimmingCharacters(in: .whitespaces), password: password)
        } catch {
            errorMessage = Self.message(for: error)
        }
    }

    func logout() {
        try? Auth.auth().signOut()
        apiResult = ""
    }

    enum TokenMode { case valid, none, invalid }

    func callAuthed(_ mode: TokenMode) async {
        apiResult = "Calling API…"
        var request = URLRequest(url: URL(string: "\(apiBase)/authed")!)
        switch mode {
        case .valid:
            guard let token = try? await user?.getIDToken() else { apiResult = "No token available."; return }
            request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        case .invalid:
            request.setValue("Bearer not-a-real-token", forHTTPHeaderField: "Authorization")
        case .none:
            break
        }
        do {
            let (data, response) = try await URLSession.shared.data(for: request)
            let status = (response as? HTTPURLResponse)?.statusCode ?? 0
            apiResult = "\(status) \(String(data: data, encoding: .utf8) ?? "")"
        } catch {
            apiResult = "Could not reach the API. Is it running?"
        }
    }

    private static func message(for error: Error) -> String {
        switch AuthErrorCode(rawValue: (error as NSError).code) {
        case .invalidCredential, .wrongPassword, .userNotFound: return "Wrong email or password."
        case .invalidEmail: return "Enter a valid email address."
        case .emailAlreadyInUse: return "An account with this email already exists."
        case .weakPassword: return "Password must be at least 6 characters."
        case .tooManyRequests: return "Too many attempts. Try again later."
        case .networkError: return "Network error. Check your connection."
        default: return "Something went wrong. Please try again."
        }
    }
}
