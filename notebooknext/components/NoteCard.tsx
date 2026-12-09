import type { Note } from "@/lib/notes-api";

/** One note in the grid: title plus a clamped preview of the content. */
export default function NoteCard({ note, onOpen }: { note: Note; onOpen: (note: Note) => void }) {
  return (
    <button type="button" className={`note-card color-${note.color}`} onClick={() => onOpen(note)}>
      <h3>{note.title}</h3>
      {note.content && <p>{note.content}</p>}
    </button>
  );
}
