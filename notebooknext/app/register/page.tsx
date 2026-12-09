"use client";
import { createUserWithEmailAndPassword } from "firebase/auth";
import { FirebaseError } from "firebase/app";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { FormEvent, useEffect, useState } from "react";
import PasswordInput from "@/components/PasswordInput";
import Logo from "@/components/Logo";
import { auth } from "@/lib/firebase";
import { authErrorMessage, useAuth } from "@/lib/auth-context";

export default function RegisterPage() {
  const router = useRouter();
  const { user, loading } = useAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  useEffect(() => { if (!loading && user) router.replace("/"); }, [user, loading, router]);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setError("");
    if (!/^\S+@\S+\.\S+$/.test(email.trim())) return setError("Enter a valid email address.");
    if (password.length < 6) return setError("Password must be at least 6 characters.");
    if (password !== confirm) return setError("Passwords do not match.");
    setBusy(true);
    try {
      await createUserWithEmailAndPassword(auth, email.trim(), password);
      router.replace("/");
    } catch (err) {
      setError(authErrorMessage(err instanceof FirebaseError ? err.code : ""));
      setBusy(false);
    }
  }

  return (
    <form className="card" onSubmit={onSubmit}>
      <Logo />
      <h1>Create account</h1>
      <p className="sub">Your notes, on every device.</p>
      <label htmlFor="email">Email
        <input id="email" type="email" value={email} autoComplete="email" onChange={(e) => setEmail(e.target.value)} required />
      </label>
      <PasswordInput id="password" label="Password" value={password} onChange={setPassword} autoComplete="new-password" />
      <PasswordInput id="confirm" label="Confirm password" value={confirm} onChange={setConfirm} autoComplete="new-password" />
      {error && <div className="error" role="alert">{error}</div>}
      <button className="primary" disabled={busy}>{busy ? "Creating account…" : "Create account"}</button>
      <p className="foot">Already have an account? <Link href="/login">Back to login</Link></p>
    </form>
  );
}
