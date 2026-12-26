import { useState } from "react";
import { Button, Field, Notice } from "./ui";
import { saveCourse, errorText } from "../services";

const empty = { title: "", description: "", instructor: "", startDate: "", endDate: "", capacity: 30 };

export default function CourseForm({ course, onSaved, onCancel }) {
  const [form, setForm] = useState(course || empty);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const today = new Date().toLocaleDateString("en-CA"); // YYYY-MM-DD, local time
  const bind = (name) => ({ value: form[name] ?? "", onChange: (e) => setForm({ ...form, [name]: e.target.value }) });

  const submit = async (e) => {
    e.preventDefault();
    if (form.endDate < form.startDate) return setError("The end date is before the start date.");
    setBusy(true); setError("");
    try {
      onSaved(await saveCourse({ ...form, capacity: Number(form.capacity) }));
    } catch (err) {
      setError(errorText(err));
      setBusy(false);
    }
  };

  return (
    <form onSubmit={submit} className="mb-6 grid gap-4 rounded-lg border border-slate-200 bg-white p-5 sm:grid-cols-2">
      <h2 className="text-lg font-semibold sm:col-span-2">{course ? "Edit course" : "New course"}</h2>
      <div className="sm:col-span-2"><Notice>{error}</Notice></div>
      <Field label="Title" {...bind("title")} />
      <Field label="Instructor" {...bind("instructor")} />
      <div className="sm:col-span-2"><Field label="Description" {...bind("description")} /></div>
      <Field label="Start date" type="date" min={course ? undefined : today} {...bind("startDate")} />
      <Field label="End date" type="date" min={form.startDate || today} {...bind("endDate")} />
      <Field label="Capacity" type="number" min="1" {...bind("capacity")} />
      <div className="flex items-end justify-end gap-2">
        <Button type="button" variant="quiet" onClick={onCancel}>Cancel</Button>
        <Button disabled={busy}>Save course</Button>
      </div>
    </form>
  );
}
