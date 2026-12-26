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
    <div className="flex min-h-screen items-center justify-center bg-slate-900 p-4">
      <form onSubmit={submit} className="w-full max-w-sm space-y-4 rounded-lg bg-white p-8">
        <h1 className="text-2xl font-semibold text-slate-900">{action}</h1>
        <Notice>{error}</Notice>
        {isSignup && <Field label="Name" {...bind("name")} />}
        <Field label="Email" type="email" {...bind("email")} />
        <Field label="Password" type="password" minLength={isSignup ? 6 : undefined} {...bind("password")} />
        {isSignup && (
          <Field label="Role">
            <select className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" {...bind("role")}>
              <option value="STUDENT">Student</option>
              <option value="TUTOR">Tutor</option>
            </select>
          </Field>
        )}
        <Button className="w-full" disabled={busy}>{action}</Button>
        <Link className="block text-center text-sm text-teal-700 underline" to={isSignup ? "/login" : "/signup"}>
          {isSignup ? "I already have an account" : "Create an account"}
        </Link>
      </form>
    </div>
  );
}
