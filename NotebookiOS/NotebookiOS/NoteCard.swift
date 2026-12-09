import SwiftUI

/// Reusable card: title plus a clamped preview of the content.
struct NoteCard: View {
    let note: Note

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(note.title).font(.headline).lineLimit(2)
            if !note.content.isEmpty {
                Text(note.content).font(.subheadline).foregroundStyle(.secondary).lineLimit(4)
            }
        }
        .multilineTextAlignment(.leading)
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(Color(.secondarySystemGroupedBackground), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
        .contentShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
    }
}
