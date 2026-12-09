import SwiftUI

/// Create (note == nil) or edit a note.
struct NoteEditorView: View {
    let note: Note?
    let viewModel: NotesViewModel
    @Environment(\.dismiss) private var dismiss
    @State private var title: String
    @State private var content: String
    @State private var saving = false
    @State private var error: String?
    @State private var confirmDelete = false

    init(note: Note?, viewModel: NotesViewModel) {
        self.note = note
        self.viewModel = viewModel
        _title = State(initialValue: note?.title ?? "")
        _content = State(initialValue: note?.content ?? "")
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack {
                Button { dismiss() } label: { Label("Notes", systemImage: "chevron.left") }
                    .foregroundStyle(Color.brand)
                Spacer()
                if note != nil {
                    Button(role: .destructive) { confirmDelete = true } label: { Image(systemName: "trash") }
                        .accessibilityLabel("Delete note")
                }
            }
            TextField("Title", text: $title)
                .font(.system(size: 28, weight: .bold))
            TextEditor(text: $content)
                .scrollContentBackground(.hidden)
                .padding(8)
                .background(Color(.secondarySystemGroupedBackground), in: RoundedRectangle(cornerRadius: 12, style: .continuous))
            if let error { Text(error).font(.callout).foregroundStyle(.red) }
            PrimaryButton(title: "Save", loading: saving) { Task { await save() } }
        }
        .padding(20)
        .background(Color(.systemGroupedBackground))
        .confirmationDialog("Delete this note?", isPresented: $confirmDelete, titleVisibility: .visible) {
            Button("Delete", role: .destructive) { Task { await remove() } }
            Button("Keep", role: .cancel) {}
        } message: { Text("This can't be undone.") }
    }

    private func save() async {
        guard !title.trimmingCharacters(in: .whitespaces).isEmpty else { error = "Give your note a title."; return }
        saving = true
        defer { saving = false }
        do {
            try await viewModel.save(id: note?.id, title: title.trimmingCharacters(in: .whitespaces), content: content)
            dismiss()
        } catch { self.error = NotesViewModel.text(for: error) }
    }

    private func remove() async {
        guard let note else { return }
        do {
            try await viewModel.delete(id: note.id)
            dismiss()
        } catch { self.error = NotesViewModel.text(for: error) }
    }
}
