"use client";
import { signOut } from "firebase/auth";
import { useRouter } from "next/navigation";
import { useCallback, useEffect, useState } from "react";
import Logo from "@/components/Logo";
import NoteCard from "@/components/NoteCard";
import NoteEditor from "@/components/NoteEditor";
import { auth } from "@/lib/firebase";
import { useAuth } from "@/lib/auth-context";
import { createNote, deleteNote, listNotes, Note, NoteColor, updateNote } from "@/lib/notes-api";

export default function Home() {
  const router = useRouter();
  const { user, loading } = useAuth();
  const [notes, setNotes] = useState<Note[]>([]);
  const [status, setStatus] = useState<"loading" | "ready" | "error">("loading");
  const [error, setError] = useState("");
  const [editing, setEditing] = useState<Note | "new" | null>(null);

  useEffect(() => { if (!loading && !user) router.replace("/login"); }, [user, loading, router]);

  const load = useCallback(
    () =>
      listNotes()
        .then((n) => { setNotes(n); setStatus("ready"); })
        .catch((e) => { setError(e instanceof Error ? e.message : "Could not load notes."); setStatus("error"); }),
    []
  );

  useEffect(() => { if (user) load(); }, [user, load]);

  if (loading || !user) return <div className="card"><p>Loading…</p></div>;

  async function save(title: string, content: string, color: NoteColor, pinned: boolean) {
    if (editing === "new") await createNote({ title, content, color, pinned });
    else if (editing) await updateNote(editing.id, { title, content, color, pinned });
    setEditing(null);
    await load();
  }

  async function togglePin(n: Note) {
    try {
      await updateNote(n.id, { pinned: !n.pinned });
      await load();
    } catch (e) {
      setError(e instanceof Error ? e.message : "Could not update the note.");
      setStatus("error");
    }
  }

  async function remove() {
    if (editing && editing !== "new") await deleteNote(editing.id);
    setEditing(null);
    await load();
  }

  return (
    <div className="app">
      <header className="topbar">
        <Logo />
        <span className="spacer" />
        <button className="btn primary-btn" onClick={() => setEditing("new")}>+ New note</button>
        <button className="link" onClick={() => signOut(auth).then(() => router.replace("/login"))}>Log out</button>
      </header>

      <main className="content">
        {status === "loading" && <p className="state">Loading your notes…</p>}
        {status === "error" && (
          <div className="state">
            <p className="error">{error}</p>
            <button className="btn" onClick={() => { setStatus("loading"); load(); }}>Try again</button>
          </div>
        )}
        {status === "ready" && notes.length === 0 && (
          <div className="state">
            <h2>No notes yet</h2>
            <p>Create your first note to get started.</p>
            <button className="btn primary-btn" onClick={() => setEditing("new")}>+ New note</button>
          </div>
        )}
        {status === "ready" && notes.length > 0 && (
          <>
            {notes.some((n) => n.pinned) && (
              <>
                <h2 className="section-label">Pinned</h2>
                <div className="grid">
                  {notes.filter((n) => n.pinned).map((n) => <NoteCard key={n.id} note={n} onOpen={setEditing} onTogglePin={togglePin} />)}
                </div>
                <h2 className="section-label">Others</h2>
              </>
            )}
            <div className="grid">
              {notes.filter((n) => !n.pinned).map((n) => <NoteCard key={n.id} note={n} onOpen={setEditing} onTogglePin={togglePin} />)}
            </div>
          </>
        )}
      </main>

      {editing && (
        <NoteEditor key={editing === "new" ? "new" : editing.id} note={editing === "new" ? null : editing}
          onSave={save} onDelete={remove} onClose={() => setEditing(null)} />
      )}
    </div>
  );
}
