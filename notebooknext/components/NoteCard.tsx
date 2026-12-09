import type { Note } from "@/lib/notes-api";

/** One note in the grid: title plus a clamped preview, and a pin toggle. */
export default function NoteCard({ note, onOpen, onTogglePin }: {
  note: Note;
  onOpen: (note: Note) => void;
  onTogglePin: (note: Note) => void;
}) {
  return (
    <div className={`note-card color-${note.color}`}>
      <button type="button" className="note-open" onClick={() => onOpen(note)}>
        <h3>{note.title}</h3>
        {note.content && <p>{note.content}</p>}
      </button>
      <button type="button" className={`pin${note.pinned ? " pinned" : ""}`} aria-pressed={note.pinned}
        aria-label={note.pinned ? "Unpin note" : "Pin note"} onClick={() => onTogglePin(note)}>
        📌
      </button>
    </div>
  );
}
