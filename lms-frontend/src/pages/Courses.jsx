import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import * as s from "../services";
import { Button, Notice } from "../components/ui";
import Roster from "../components/Roster";
import Materials from "../components/Materials";
import CourseForm from "../components/CourseForm";

export default function Courses() {
  const { user } = useAuth();
  const [courses, setCourses] = useState(null);
  const [student, setStudent] = useState(null);
  const [enrolled, setEnrolled] = useState([]);
  const [query, setQuery] = useState("");
  const [msg, setMsg] = useState({});
  const [open, setOpen] = useState(null);
  const [shelf, setShelf] = useState(null);
  const [editing, setEditing] = useState(null); // null: closed, {}: new, course: edit
  const fail = (e) => setMsg({ text: s.errorText(e) });

  useEffect(() => {
    s.getCourses().then(setCourses).catch((e) => { setCourses([]); fail(e); });
    if (user.role !== "STUDENT") return;
    s.findStudent(user.email).then(async (found) => {
      if (!found) return setMsg({ text: "No student record exists for this account, so enrolling is unavailable." });
      setStudent(found);
      const list = await s.getEnrollments(found.id);
      setEnrolled(list.map((x) => x.courseId));
    }).catch(fail);
  }, [user.email, user.role]);

  const join = (id) => s.enroll(student.id, id)
    .then(() => { setEnrolled((v) => [...v, id]); setMsg({ ok: true, text: "Enrolled" }); }).catch(fail);
  const remove = (id) => window.confirm("Delete this course and its enrollments?") &&
    s.deleteCourse(id).then(() => setCourses((v) => v.filter((c) => c.id !== id))).catch(fail);

  const canEdit = user.role === "ADMIN" || user.role === "TUTOR";
  const owns = (c) => user.role === "ADMIN" || c.tutorEmail === user.email;
  const saved = (course) => {
    setCourses((v) => v.some((c) => c.id === course.id) ? v.map((c) => (c.id === course.id ? course : c)) : [...v, course]);
    setEditing(null);
    setMsg({ ok: true, text: "Course saved" });
  };

  if (!courses) return <p>Loading courses…</p>;
  const shown = courses.filter((c) => c.title.toLowerCase().includes(query.toLowerCase()));

  return (
    <>
      <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-3xl font-semibold text-slate-900">Courses</h1>
        <input aria-label="Search courses" placeholder="Search by title" value={query} onChange={(e) => setQuery(e.target.value)} className="rounded-md border border-slate-300 px-3 py-2" />
      </div>
      <Notice ok={msg.ok}>{msg.text}</Notice>
      {canEdit && !editing && <Button className="mb-4" onClick={() => setEditing({})}>Add course</Button>}
      {editing && <CourseForm key={editing.id || "new"} course={editing.id ? editing : null} onSaved={saved} onCancel={() => setEditing(null)} />}
      {!shown.length && <p className="text-slate-600">No courses to show.</p>}
      <ul className="divide-y divide-slate-200 rounded-lg border border-slate-200 bg-white empty:hidden">
        {shown.map((c) => (
          <li key={c.id} className="flex flex-wrap items-center gap-4 p-5">
            <div className="min-w-0 flex-1">
              <h2 className="font-semibold text-slate-900">{c.title}</h2>
              <p className="text-sm text-slate-600">{c.description}</p>
              <p className="mt-1 text-sm text-slate-500">Taught by {c.instructor}, {c.startDate} to {c.endDate}, {c.capacity} seats</p>
            </div>
            {student && <Button disabled={enrolled.includes(c.id)} onClick={() => join(c.id)}>{enrolled.includes(c.id) ? "Enrolled" : "Enroll"}</Button>}
            {owns(c) && <Button variant="quiet" onClick={() => setEditing(c)}>Edit</Button>}
            {owns(c) && <Button variant="quiet" onClick={() => setOpen(open === c.id ? null : c.id)}>Students</Button>}
            {(owns(c) || enrolled.includes(c.id)) && <Button variant="quiet" onClick={() => setShelf(shelf === c.id ? null : c.id)}>Materials</Button>}
            {user.role === "ADMIN" && <Button variant="danger" onClick={() => remove(c.id)}>Delete</Button>}
            {open === c.id && <Roster courseId={c.id} />}
            {shelf === c.id && <Materials courseId={c.id} canManage={owns(c)} />}
          </li>
        ))}
      </ul>
    </>
  );
}
