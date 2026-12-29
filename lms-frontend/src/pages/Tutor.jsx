import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import api from "../api/axiosConfig";
import { errorText } from "../services";
import { Button, Field, Notice } from "../components/ui";

const fields = [["name", "Full name"], ["email", "Your email", "email"], ["password", "Password", "password"], ["dob", "Date of birth", "date"],
  ["phone", "Phone number", "tel"], ["institution", "Institution name"], ["institutionEmail", "Institution's official email", "email"]];

export function Apply() {
  const [form, setForm] = useState({});
  const [msg, setMsg] = useState({});
  const submit = (e) => {
    e.preventDefault();
    api.post("/auth/tutor/apply", form).then((r) => setMsg({ ok: true, text: r.data })).catch((err) => setMsg({ text: errorText(err) }));
  };
  return (
    <form onSubmit={submit} className="card mx-auto my-10 max-w-md space-y-4 p-8">
      <h1 className="text-3xl font-extrabold">Apply to teach</h1>
      <Notice ok={msg.ok}>{msg.text}</Notice>
      {!msg.ok && fields.map(([k, label, type = "text"]) => <Field key={k} label={label} type={type} minLength={k === "password" ? 6 : undefined} value={form[k] ?? ""} onChange={(e) => setForm({ ...form, [k]: e.target.value })} />)}
      {!msg.ok && <Button className="w-full">Send for verification</Button>}
      <Link to="/login" className="block text-center text-sm underline">Back to log in</Link>
    </form>
  );
}

export function Review() {
  const { token } = useParams();
  const [a, setA] = useState(null);
  const [msg, setMsg] = useState({});
  useEffect(() => { api.get(`/auth/tutor/review/${token}`).then((r) => setA(r.data)).catch(() => setMsg({ text: "Request not found" })); }, [token]);
  const decide = (approve) => api.post(`/auth/tutor/review/${token}?approve=${approve}`)
    .then((r) => { setMsg({ ok: true, text: r.data }); setA(null); }).catch((e) => setMsg({ text: errorText(e) }));
  return (
    <div className="card mx-auto my-10 max-w-md space-y-3 p-8">
      <h1 className="text-2xl font-extrabold">Verify a tutor</h1>
      <Notice ok={msg.ok}>{msg.text}</Notice>
      {a && (
        <>
          {fields.filter(([k]) => k !== "password").map(([k, label]) => <p key={k} className="text-sm"><strong>{label}:</strong> {a[k]}</p>)}
          {a.status === "PENDING" ? <div className="flex gap-2"><Button onClick={() => decide(true)}>Approve</Button><Button variant="danger" onClick={() => decide(false)}>Reject</Button></div> : <p>Status: {a.status}</p>}
        </>
      )}
    </div>
  );
}
