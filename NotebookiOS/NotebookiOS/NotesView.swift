import SwiftUI

struct NotesView: View {
    @Environment(AuthViewModel.self) private var auth
    @State private var viewModel = NotesViewModel()
    @State private var editing: Editing?

    /// Identifiable wrapper so one sheet handles both "new" and "existing".
    private struct Editing: Identifiable {
        let note: Note?
        var id: String { note?.id ?? "new" }
    }

    private let columns = [GridItem(.adaptive(minimum: 160), spacing: 12)]

    private func sectionLabel(_ text: String) -> some View {
        Text(text.uppercased()).font(.caption).bold().foregroundStyle(.secondary)
    }

    private func grid(_ notes: [Note]) -> some View {
        LazyVGrid(columns: columns, spacing: 12) {
            ForEach(notes) { note in
                NoteCard(note: note, onTogglePin: { Task { await viewModel.togglePin(note) } })
                    .onTapGesture { editing = Editing(note: note) }
            }
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                HStack {
                    Button("Log out", role: .destructive) { auth.logout() }
                    Spacer()
                    Button { editing = Editing(note: nil) } label: { Image(systemName: "plus").font(.title2) }
                        .foregroundStyle(Color.brand)
                        .accessibilityLabel("New note")
                }
                Text("Notes").font(.system(size: 36, weight: .bold))

                if viewModel.isLoading {
                    ProgressView().frame(maxWidth: .infinity).padding(.top, 60)
                } else if let message = viewModel.errorMessage {
                    VStack(spacing: 12) {
                        Text(message).foregroundStyle(.red)
                        Button("Try again") { Task { await viewModel.load() } }
                    }.frame(maxWidth: .infinity).padding(.top, 40)
                } else if viewModel.notes.isEmpty {
                    VStack(spacing: 8) {
                        Text("No notes yet").font(.title3).bold()
                        Text("Tap + to create your first note.").foregroundStyle(.secondary)
                    }.frame(maxWidth: .infinity).padding(.top, 60)
                } else {
                    let pinned = viewModel.notes.filter(\.pinned)
                    if !pinned.isEmpty {
                        sectionLabel("Pinned")
                        grid(pinned)
                        sectionLabel("Others")
                    }
                    grid(viewModel.notes.filter { !$0.pinned })
                }
            }
            .padding(20)
        }
        .background(Color(.systemGroupedBackground))
        .task { await viewModel.load() }
        .sheet(item: $editing) { item in NoteEditorView(note: item.note, viewModel: viewModel) }
    }
}
