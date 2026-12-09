import SwiftUI
import FirebaseAuth

/// Shows the notes screen when a Firebase user exists, otherwise Login.
struct RootView: View {
    @Environment(AuthViewModel.self) private var auth
    var body: some View {
        if let user = auth.user {
            NotesView().id(user.uid) // fresh view model per user
        } else {
            LoginView()
        }
    }
}
