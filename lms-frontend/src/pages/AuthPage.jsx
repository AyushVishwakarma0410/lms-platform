import { useState } from "react";
import { Link, Navigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { login, signup, errorText } from "../services";
import { Button, Field, Notice } from "../components/ui";

export default function AuthPage({ isSignup }) {
  const { user, signIn } = useAuth();
  const [form, setForm] = useState({ name: "", email: "", password: "", role: "STUDENT" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  if (user) return <Navigate to="/dashboard" replace />;

  const bind = (name) => ({ value: form[name], onChange: (e) => setForm({ ...form, [name]: e.target.value }) });
  const submit = async (e) => {
    e.preventDefault();
    setBusy(true); setError("");
    try {
      signIn(await (isSignup ? signup(form) : login({ email: form.email, password: form.password })));
    } catch (err) { setError(errorText(err)); }
    finally { setBusy(false); }
  };
  const action = isSignup ? "Create account" : "Log in";

  return (
    <div className="grid min-h-screen items-center bg-ink md:grid-cols-2">
      <div className="hidden px-14 text-white md:block">
        <p className="mb-6 text-xl font-semibold tracking-widest text-sun">LAERVIK: Learning Management System</p><p className="font-display text-6xl font-extrabold leading-tight">Learn something <span className="text-sun">worth keeping.</span></p>
        <p className="mt-5 text-lg text-white/70">Books, notes and video lessons for every course, on one shelf.</p>
      </div>
      <form onSubmit={submit} className="m-auto w-[min(24rem,92%)] space-y-4 rounded-3xl bg-paper p-8">
        <h1 className="text-2xl font-semibold text-slate-900">{action}</h1>
        <Notice>{error}</Notice>
        {isSignup && <Field label="Name" {...bind("name")} />}
        <Field label="Email" type="email" {...bind("email")} />
        <Field label="Password" type="password" minLength={isSignup ? 6 : undefined} {...bind("password")} />
        {isSignup && <Link className="block text-sm underline" to="/apply">Are you a tutor? Apply here</Link>}
        <Button className="w-full" disabled={busy}>{action}</Button>
        <Link className="block text-center text-sm text-teal-700 underline" to={isSignup ? "/login" : "/signup"}>
          {isSignup ? "I already have an account" : "Create an account"}
        </Link>
      </form>
    </div>
  );
}
