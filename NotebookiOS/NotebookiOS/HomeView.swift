import SwiftUI
import FirebaseAuth

struct HomeView: View {
    @Environment(AuthViewModel.self) private var auth

    var body: some View {
        VStack(spacing: 20) {
            BrandHeader(subtitle: "Signed in as").padding(.top, 60)
            Text(auth.user?.email ?? "").font(.headline)

            PrimaryButton(title: "Call /authed (valid token)", loading: false) {
                Task { await auth.callAuthed(.valid) }
            }
            Button("Test with no token") { Task { await auth.callAuthed(.none) } }
            Button("Test with invalid token") { Task { await auth.callAuthed(.invalid) } }
            if !auth.apiResult.isEmpty {
                Text(auth.apiResult).font(.footnote).foregroundStyle(.secondary).multilineTextAlignment(.center)
            }
            Spacer()
            Button("Log out", role: .destructive) { auth.logout() }.padding(.bottom, 24)
        }
        .padding(.horizontal, 20)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(Color(.systemGroupedBackground))
    }
}
