"use client";
import { signInWithEmailAndPassword } from "firebase/auth";
import { FirebaseError } from "firebase/app";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useEffect, useState } from "react";
import PasswordInput from "@/components/PasswordInput";
import Logo from "@/components/Logo";
import { auth } from "@/lib/firebase";
import { authErrorMessage, useAuth } from "@/lib/auth-context";

export default function LoginPage() {
  const router = useRouter();
  const { user, loading } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => { if (!loading && user) router.replace("/"); }, [user, loading, router]);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setError("");
    if (!email.trim() || !password) return setError("Enter your email and password.");
    setBusy(true);
    try {
      await signInWithEmailAndPassword(auth, email.trim(), password);
      router.replace("/");
    } catch (err) {
      setError(authErrorMessage(err instanceof FirebaseError ? err.code : ""));
      setBusy(false);
    }
  }

  return (
    <form className="card" onSubmit={onSubmit}>
      <Logo />
      <h1>Log in</h1>
      <p className="sub">Your notes, on every device.</p>
      <label htmlFor="email">Email
        <input id="email" type="email" value={email} autoComplete="email" onChange={(e) => setEmail(e.target.value)} required />
      </label>
      <PasswordInput id="password" label="Password" value={password} onChange={setPassword} autoComplete="current-password" invalid={!!error} />
      {error && <div className="error" role="alert">{error}</div>}
      <button className="primary" disabled={busy}>{busy ? "Logging in…" : "Log in"}</button>
      <p className="foot">No account yet? <Link href="/register">Create one</Link></p>
    </form>
  );
}
