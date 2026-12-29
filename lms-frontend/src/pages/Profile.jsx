import { useEffect, useState } from "react";
import api from "../api/axiosConfig";
import { useAuth } from "../context/AuthContext";
import { errorText } from "../services";
import { Button, Field, Notice } from "../components/ui";

export default function Profile() {
  const { user } = useAuth();
  const [p, setP] = useState(null);
  const [msg, setMsg] = useState({});
  useEffect(() => { api.get("/profile").then((r) => setP(r.data)).catch((e) => setMsg({ text: errorText(e) })); }, []);
  if (!p) return <Notice>{msg.text}</Notice>;
  const bind = (k) => ({ value: p[k] ?? "", onChange: (e) => setP({ ...p, [k]: e.target.value }), required: false });
  const save = (e) => {
    e.preventDefault();
    api.put("/profile", { ...p, dob: p.dob || null }).then(() => setMsg({ ok: true, text: "Profile saved" })).catch((err) => setMsg({ text: errorText(err) }));
  };

  return (
    <form onSubmit={save} className="card max-w-xl space-y-4 p-6">
      <h1 className="text-3xl font-extrabold">My profile</h1>
      <Notice ok={msg.ok}>{msg.text}</Notice>
      <Field label="Name" value={user.name} readOnly />
      <Field label="Email" value={user.email} readOnly />
      <Field label="Date of birth" type="date" {...bind("dob")} />
      <Field label="Phone number" type="tel" {...bind("phone")} />
      <Field label="Institution" {...bind("institution")} readOnly={user.role === "TUTOR"} />
      {p.institutionEmail && <Field label="Institution email" value={p.institutionEmail} readOnly />}
      <Button>Save profile</Button>
    </form>
  );
}
