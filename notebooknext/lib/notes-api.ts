import { auth } from "./firebase";

export type Note = { id: string; title: string; content: string; createdAt: string; updatedAt: string };
export type NoteInput = { title: string; content: string };

const API = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:3000";

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const token = await auth.currentUser?.getIdToken();
  const res = await fetch(`${API}${path}`, {
    ...init,
    headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}`, ...init.headers },
  });
  if (!res.ok) throw new Error(res.status === 401 ? "Your session expired. Please log in again." : `Request failed (${res.status})`);
  return res.status === 204 ? (undefined as T) : res.json();
}

export const listNotes = () => request<Note[]>("/notes");
export const createNote = (n: NoteInput) => request<Note>("/notes", { method: "POST", body: JSON.stringify(n) });
export const updateNote = (id: string, n: NoteInput) =>
  request<Note>(`/notes/${id}`, { method: "PATCH", body: JSON.stringify(n) });
export const deleteNote = (id: string) => request<void>(`/notes/${id}`, { method: "DELETE" });
