import SwiftUI

extension Color {
    static let brand = Color(red: 0.23, green: 0.29, blue: 0.85) // indigo from the design
}

struct BrandHeader: View {
    let subtitle: String
    var body: some View {
        VStack(spacing: 14) {
            Image(systemName: "text.book.closed")
                .font(.system(size: 44, weight: .semibold))
                .foregroundStyle(.white)
                .frame(width: 96, height: 96)
                .background(Color.brand, in: RoundedRectangle(cornerRadius: 26, style: .continuous))
            Text("Pocket Notebook").font(.system(size: 32, weight: .bold))
            Text(subtitle).font(.title3).foregroundStyle(.secondary)
        }
    }
}

struct PasswordField: View {
    let placeholder: String
    @Binding var text: String
    @State private var show = false
    var body: some View {
        HStack {
            Group {
                if show { TextField(placeholder, text: $text) } else { SecureField(placeholder, text: $text) }
            }
            .textInputAutocapitalization(.never)
            .autocorrectionDisabled()
            Button { show.toggle() } label: { Image(systemName: show ? "eye.slash" : "eye") }
                .foregroundStyle(.secondary)
                .accessibilityLabel(show ? "Hide password" : "Show password")
        }
    }
}

struct PrimaryButton: View {
    let title: String
    let loading: Bool
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            Group { if loading { ProgressView().tint(.white) } else { Text(title).font(.headline) } }
                .frame(maxWidth: .infinity, minHeight: 50)
        }
        .foregroundStyle(.white)
        .background(Color.brand, in: RoundedRectangle(cornerRadius: 14, style: .continuous))
        .disabled(loading)
    }
}
