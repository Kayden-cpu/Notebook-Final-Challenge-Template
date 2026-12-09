"use client";
import { signOut } from "firebase/auth";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { auth } from "@/lib/firebase";
import { useAuth } from "@/lib/auth-context";

const API = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:3000";

export default function Home() {
  const router = useRouter();
  const { user, loading } = useAuth();
  const [result, setResult] = useState("");

  useEffect(() => { if (!loading && !user) router.replace("/login"); }, [user, loading, router]);

  if (loading || !user) return <div className="card"><p>Loading…</p></div>;

  async function callApi(mode: "valid" | "none" | "invalid") {
    setResult("Calling API…");
    try {
      const headers: Record<string, string> = {};
      if (mode === "valid") headers.Authorization = `Bearer ${await user!.getIdToken()}`;
      if (mode === "invalid") headers.Authorization = "Bearer not-a-real-token";
      const res = await fetch(`${API}/authed`, { headers });
      setResult(`${res.status} ${await res.text()}`);
    } catch {
      setResult("Could not reach the API. Is it running?");
    }
  }

  return (
    <div className="card">
      <h1>Pocket Notebook</h1>
      <p>Signed in as <strong>{user.email}</strong></p>
      <button className="primary" onClick={() => callApi("valid")}>Call /authed (valid token)</button>
      <button className="link" onClick={() => callApi("none")}>Test with no token</button>
      <button className="link" onClick={() => callApi("invalid")}>Test with invalid token</button>
      {result && <div className="ok" style={{ wordBreak: "break-all" }}>{result}</div>}
      <button className="link" onClick={() => signOut(auth).then(() => router.replace("/login"))}>Log out</button>
    </div>
  );
}
