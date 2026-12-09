import SwiftUI

/// Reusable card: title plus a clamped preview of the content.
struct NoteCard: View {
    let note: Note
    var onTogglePin: (() -> Void)? = nil

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(note.title).font(.headline).lineLimit(2)
            if !note.content.isEmpty {
                Text(note.content).font(.subheadline).foregroundStyle(Color.black.opacity(0.65)).lineLimit(4)
            }
        }
        .foregroundStyle(Color(red: 0.09, green: 0.09, blue: 0.11))
        .multilineTextAlignment(.leading)
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(NoteColor.named(note.color).fill, in: RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(alignment: .topTrailing) {
            if let onTogglePin {
                Button(action: onTogglePin) {
                    Image(systemName: note.pinned ? "pin.fill" : "pin")
                        .padding(12)
                        .opacity(note.pinned ? 1 : 0.4)
                }
                .buttonStyle(.plain)
                .accessibilityLabel(note.pinned ? "Unpin note" : "Pin note")
            }
        }
        .contentShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
    }
}
