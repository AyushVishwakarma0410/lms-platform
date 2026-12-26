import { useEffect, useState } from "react";
import * as s from "../services";
import { Button, Field, Notice } from "../components/ui";

export default function Manage({ title, path, fields, canEdit, readOnly }) {
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState(null);
  const [error, setError] = useState("");
  const fail = (e) => setError(s.errorText(e));
  const load = () => s.list(path).then(setRows).catch(fail);
  useEffect(() => { load(); }, []);

  const submit = (e) => {
    e.preventDefault(); setError("");
    s.save(path, form).then(() => { setForm(null); load(); }).catch(fail);
  };
  const del = (id) => window.confirm("Delete this record?") && s.remove(path, id).then(load).catch(fail);

  return (
    <>
      <h1 className="mb-6 text-3xl font-semibold">{title}</h1>
      <Notice>{error}</Notice>
      {!readOnly && !form && <Button className="mb-4" onClick={() => setForm({})}>Add new</Button>}
      {form && (
        <form onSubmit={submit} className="mb-6 grid gap-4 rounded-lg border bg-white p-5 sm:grid-cols-2">
          {fields.map(([key, label, type = "text"]) => (
            <Field key={key} label={label} type={type} value={form[key] ?? (key === "role" ? "STUDENT" : "")}
              placeholder={key === "role" ? "STUDENT, TUTOR or ADMIN" : undefined}
              onChange={(e) => setForm({ ...form, [key]: e.target.value })} />
          ))}
          <div className="flex gap-2 sm:col-span-2">
            <Button>Save</Button>
            <Button type="button" variant="quiet" onClick={() => setForm(null)}>Cancel</Button>
          </div>
        </form>
      )}
      <ul className="divide-y rounded-lg border bg-white empty:hidden">
        {rows.map((row) => (
          <li key={row.id} className="flex flex-wrap items-center gap-2 p-4">
            <span className="flex-1 text-sm">{fields.filter(([k]) => k !== "password").map(([k]) => row[k]).join(" · ")}</span>
            {canEdit && <Button variant="quiet" onClick={() => setForm(row)}>Edit</Button>}
            {!readOnly && <Button variant="danger" onClick={() => del(row.id)}>Delete</Button>}
          </li>
        ))}
      </ul>
    </>
  );
}
