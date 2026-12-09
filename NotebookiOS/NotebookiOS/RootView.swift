import SwiftUI

/// Shows Home when a Firebase user exists, otherwise Login.
struct RootView: View {
    @Environment(AuthViewModel.self) private var auth
    var body: some View {
        if auth.user != nil { HomeView() } else { LoginView() }
    }
}
