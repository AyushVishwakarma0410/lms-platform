import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import * as s from "../services";
import { Button, Notice } from "../components/ui";

export default function MyCourses() {
  const { user } = useAuth();
  const [rows, setRows] = useState(null);
  const [error, setError] = useState("");
  const fail = (e) => { setError(s.errorText(e)); setRows((r) => r || []); };

  useEffect(() => {
    (async () => {
      const student = await s.findStudent(user.email);
      if (!student) { setError("No student record exists for this account."); return setRows([]); }
      const [mine, courses] = await Promise.all([s.getEnrollments(student.id), s.getCourses()]);
      setRows(mine.map((e) => ({ ...e, title: courses.find((c) => c.id === e.courseId)?.title })));
    })().catch(fail);
  }, [user.email]);

  const drop = (id) => window.confirm("Drop this course?") &&
    s.remove("/enrollments", id).then(() => setRows((r) => r.filter((x) => x.id !== id))).catch(fail);

  if (!rows) return <p>Loading…</p>;
  return (
    <>
      <h1 className="mb-6 text-3xl font-semibold">My Courses</h1>
      <Notice>{error}</Notice>
      {!rows.length && <p className="text-slate-600">You have no enrollments yet. Pick one on the Courses page.</p>}
      <ul className="space-y-3">
        {rows.map((r) => (
          <li key={r.id} className="flex flex-wrap items-center gap-4 rounded-lg border bg-white p-5">
            <div className="flex-1">
              <h2 className="font-semibold">{r.title}</h2>
              <p className="text-sm text-slate-600">{r.status}, {r.progress ?? 0}% done{r.grade && `, grade ${r.grade}`}</p>
              <progress className="w-full max-w-xs" max="100" value={r.progress ?? 0} />
            </div>
            <Button variant="danger" onClick={() => drop(r.id)}>Drop</Button>
          </li>
        ))}
      </ul>
    </>
  );
}
