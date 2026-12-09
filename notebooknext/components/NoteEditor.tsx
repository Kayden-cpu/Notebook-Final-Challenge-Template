"use client";
import { FormEvent, useState } from "react";
import { NOTE_COLORS, type Note, type NoteColor } from "@/lib/notes-api";

type Props = {
  note: Note | null; // null = creating a new note
  onSave: (title: string, content: string, color: NoteColor, pinned: boolean) => Promise<void>;
  onDelete: () => Promise<void>;
  onClose: () => void;
};

export default function NoteEditor({ note, onSave, onDelete, onClose }: Props) {
  const [title, setTitle] = useState(note?.title ?? "");
  const [content, setContent] = useState(note?.content ?? "");
  const [color, setColor] = useState<NoteColor>(note?.color ?? "gray");
  const [pinned, setPinned] = useState(note?.pinned ?? false);
  const [confirming, setConfirming] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");

  async function run(action: () => Promise<void>) {
    setBusy(true);
    setError("");
    try {
      await action();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Something went wrong.");
      setBusy(false);
    }
  }

  function submit(e: FormEvent) {
    e.preventDefault();
    if (!title.trim()) return setError("Give your note a title.");
    run(() => onSave(title.trim(), content, color, pinned));
  }

  return (
    <div className="overlay" onClick={onClose}>
      <form className={`editor color-${color}`} onSubmit={submit} onClick={(e) => e.stopPropagation()} role="dialog" aria-modal="true">
        <button type="button" className="close" onClick={onClose} aria-label="Close editor">×</button>
        <label htmlFor="title">Title
          <input id="title" value={title} maxLength={200} onChange={(e) => setTitle(e.target.value)} autoFocus />
        </label>
        <label htmlFor="content">Note
          <textarea id="content" rows={8} value={content} onChange={(e) => setContent(e.target.value)} />
        </label>
        <div className="swatches" role="radiogroup" aria-label="Color">
          <span>Color</span>
          {NOTE_COLORS.map((c) => (
            <button key={c} type="button" role="radio" aria-checked={color === c} aria-label={c}
              className={`swatch color-${c}${color === c ? " selected" : ""}`} onClick={() => setColor(c)} />
          ))}
          <button type="button" className={`pin pin-inline${pinned ? " pinned" : ""}`} aria-pressed={pinned}
            aria-label={pinned ? "Unpin note" : "Pin note"} title={pinned ? "Unpin" : "Pin to top"}
            onClick={() => setPinned(!pinned)}>📌</button>
        </div>
        {error && <div className="error" role="alert">{error}</div>}

        {confirming ? (
          <div className="confirm">
            <span>Delete this note? This can&apos;t be undone.</span>
            <button type="button" className="btn" onClick={() => setConfirming(false)} disabled={busy}>Keep</button>
            <button type="button" className="btn danger" onClick={() => run(onDelete)} disabled={busy}>
              {busy ? "Deleting…" : "Delete"}
            </button>
          </div>
        ) : (
          <div className="actions">
            {note && <button type="button" className="link danger-text" onClick={() => setConfirming(true)}>Delete note</button>}
            <span className="spacer" />
            <button type="button" className="btn" onClick={onClose}>Cancel</button>
            <button className="btn primary-btn" disabled={busy}>{busy ? "Saving…" : "Save"}</button>
          </div>
        )}
      </form>
    </div>
  );
}
