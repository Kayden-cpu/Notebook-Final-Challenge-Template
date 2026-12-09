import SwiftUI

struct RegisterView: View {
    @Environment(AuthViewModel.self) private var auth
    @Environment(\.dismiss) private var dismiss
    @State private var email = ""
    @State private var password = ""
    @State private var confirm = ""

    var body: some View {
        ScrollView {
            VStack(spacing: 28) {
                BrandHeader(subtitle: "Create your account.").padding(.top, 60)

                VStack(spacing: 0) {
                    TextField("Email", text: $email)
                        .keyboardType(.emailAddress)
                        .textContentType(.emailAddress)
                        .textInputAutocapitalization(.never)
                        .autocorrectionDisabled()
                        .padding(16)
                    Divider().padding(.leading, 16)
                    PasswordField(placeholder: "Password", text: $password).padding(16)
                    Divider().padding(.leading, 16)
                    PasswordField(placeholder: "Confirm password", text: $confirm).padding(16)
                }
                .background(Color(.secondarySystemGroupedBackground), in: RoundedRectangle(cornerRadius: 14, style: .continuous))

                if let error = auth.errorMessage {
                    Text(error).font(.callout).foregroundStyle(.red).frame(maxWidth: .infinity, alignment: .leading)
                }

                PrimaryButton(title: "Create account", loading: auth.isLoading) {
                    Task { await auth.register(email: email, password: password, confirm: confirm) }
                }

                Button("Back to login") { auth.errorMessage = nil; dismiss() }
                    .font(.title3).foregroundStyle(Color.brand)
            }
            .padding(.horizontal, 20)
        }
        .background(Color(.systemGroupedBackground))
    }
}
