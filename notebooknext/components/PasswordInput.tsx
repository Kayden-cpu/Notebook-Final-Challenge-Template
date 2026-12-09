"use client";
import { useState } from "react";

export default function PasswordInput(props: {
  id: string; label: string; value: string; onChange: (v: string) => void; autoComplete: string; invalid?: boolean;
}) {
  const [show, setShow] = useState(false);
  return (
    <label htmlFor={props.id}>
      {props.label}
      <div className="pw">
        <input id={props.id} type={show ? "text" : "password"} value={props.value} aria-invalid={props.invalid || undefined}
          autoComplete={props.autoComplete} onChange={(e) => props.onChange(e.target.value)} required />
        <button type="button" className="toggle" onClick={() => setShow(!show)}
          aria-label={show ? "Hide password" : "Show password"}>{show ? "Hide" : "Show"}</button>
      </div>
    </label>
  );
}
