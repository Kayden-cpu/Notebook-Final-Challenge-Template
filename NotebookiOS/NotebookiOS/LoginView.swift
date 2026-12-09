import SwiftUI

struct LoginView: View {
    @Environment(AuthViewModel.self) private var auth
    @State private var email = ""
    @State private var password = ""
    @State private var showRegister = false

    var body: some View {
        ScrollView {
            VStack(spacing: 28) {
                BrandHeader(subtitle: "Log in to see your notes.").padding(.top, 60)

                VStack(spacing: 0) {
                    TextField("Email", text: $email)
                        .keyboardType(.emailAddress)
                        .textContentType(.emailAddress)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .padding(16)
                    Divider().padding(.leading, 16)
                    PasswordField(placeholder: "Password", text: $password).padding(16)
                }
                .background(Color(.secondarySystemGroupedBackground), in: RoundedRectangle(cornerRadius: 14, style: .continuous))

                if let error = auth.errorMessage {
                    Text(error).font(.callout).foregroundStyle(.red).frame(maxWidth: .infinity, alignment: .leading)
                }

                PrimaryButton(title: "Log in", loading: auth.isLoading) {
                    Task { await auth.login(email: email, password: password) }
                }

                Button("Create account") { auth.errorMessage = nil; showRegister = true }
                    .font(.title3).foregroundStyle(Color.brand)
            }
            .padding(.horizontal, 20)
        }
        .background(Color(.systemGroupedBackground))
        .sheet(isPresented: $showRegister) { RegisterView() }
    }
}
