import { useEffect, useState } from "react";
import * as s from "../services";
import { Button, Notice } from "./ui";

export default function Roster({ courseId }) {
  const [rows, setRows] = useState(null);
  const [msg, setMsg] = useState({});
  const fail = (e) => setMsg({ text: s.errorText(e) });

  useEffect(() => {
    Promise.all([s.list(`/enrollments/course/${courseId}`), s.list("/students")])
      .then(([es, students]) => setRows(es.map((e) => ({ ...e, name: students.find((x) => x.id === e.studentId)?.name }))))
      .catch(fail);
  }, [courseId]);

  const edit = (id, key, value) => setRows((r) => r.map((x) => (x.id === id ? { ...x, [key]: value } : x)));
  const update = ({ id, status, progress, grade, notes }) =>
    s.updateEnrollment(id, { status, progress: Number(progress || 0), grade, notes })
      .then(() => setMsg({ ok: true, text: "Saved" })).catch(fail);
  const box = "rounded-md border border-slate-300 px-2 py-1 text-sm";

  return (
    <div className="w-full">
      <Notice ok={msg.ok}>{msg.text}</Notice>
      {rows && !rows.length && <p className="text-sm text-slate-600">No students enrolled.</p>}
      {rows?.map((r) => (
        <div key={r.id} className="flex flex-wrap items-center gap-2 py-1">
          <span className="min-w-32 text-sm">{r.name}</span>
          <select aria-label="Status" className={box} value={r.status} onChange={(e) => edit(r.id, "status", e.target.value)}>
            {[...new Set([r.status, "ENROLLED", "IN_PROGRESS", "COMPLETED"])].map((v) => <option key={v}>{v}</option>)}
          </select>
          <input aria-label="Progress" type="number" min="0" max="100" className={`${box} w-20`} value={r.progress ?? 0} onChange={(e) => edit(r.id, "progress", e.target.value)} />
          <input aria-label="Grade" placeholder="Grade" className={`${box} w-20`} value={r.grade ?? ""} onChange={(e) => edit(r.id, "grade", e.target.value)} />
          <Button variant="quiet" onClick={() => update(r)}>Save</Button>
        </div>
      ))}
    </div>
  );
}
