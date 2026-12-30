import { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import useLibrary from "../useLibrary";
import * as s from "../services";
import Cover from "../components/Cover";
import CourseForm from "../components/CourseForm";
import Materials from "../components/Materials";
import Work from "../components/Work";
import Roster from "../components/Roster";
import { Button, Notice } from "../components/ui";

export default function CoursePage() {
  const { id } = useParams();
  const go = useNavigate();
  const { user, courses, setCourses, student, enrollment, owns, join, error, fail } = useLibrary();
  const [tab, setTab] = useState("Materials");
  const [editing, setEditing] = useState(false);
  if (!courses) return <div className="skeleton" aria-label="Loading" />;
  const c = courses.find((x) => x.id === Number(id));
  if (!c) return <p>Course not found. <Link className="underline" to="/courses">Back to the library</Link></p>;
  const joined = enrollment(c.id);
  const manage = owns(c);
  const remove = () => window.confirm("Delete this course and its enrollments?") && s.deleteCourse(c.id).then(() => go("/courses")).catch(fail);

  return (
    <>
      <Link to="/courses" className="text-sm underline">Course library</Link>
      <Notice>{error}</Notice>
      <header className="card mb-6 mt-3">
        <Cover course={c} className="h-48" />
        <div className="p-6">
          <h1 className="text-4xl font-extrabold">{c.title}</h1>
          <p className="mt-2 max-w-2xl text-ink/70">{c.description}</p>
          <p className="mt-3 text-sm">{c.instructor} · {c.startDate} to {c.endDate} · {c.capacity} seats</p>
          <div className="mt-4 flex flex-wrap gap-2">
            {student && !joined && <Button onClick={() => join(c.id)}>Enroll in this course</Button>}
            {joined && <span className="rounded-full bg-sun px-4 py-2 text-sm font-semibold">Enrolled, {joined.progress ?? 0}% done</span>}
            {manage && <Button variant="quiet" onClick={() => setEditing(true)}>Edit course</Button>}
            {user.role === "ADMIN" && <Button variant="danger" onClick={remove}>Delete</Button>}
          </div>
        </div>
      </header>
      {editing && <CourseForm course={c} onCancel={() => setEditing(false)} onSaved={(n) => { setCourses((v) => v.map((x) => (x.id === n.id ? n : x))); setEditing(false); }} />}
      {(manage || joined) ? (
        <div className="card p-6">
          {(() => {
            const tabs = ["Materials", "Coursework", ...(manage ? ["Students"] : [])];
            return (
              <div className="relative mb-4 grid w-full max-w-md rounded-full bg-paper p-1" style={{ gridTemplateColumns: `repeat(${tabs.length}, 1fr)` }}>
                <span aria-hidden="true" className="absolute inset-y-1 left-1 rounded-full bg-teal-700 transition-transform duration-200 ease-out" style={{ width: `calc((100% - 0.5rem) / ${tabs.length})`, transform: `translateX(${tabs.indexOf(tab) * 100}%)` }} />
                {tabs.map((t) => <button key={t} type="button" aria-pressed={tab === t} onClick={() => setTab(t)} className={`relative z-10 rounded-full px-3 py-2 text-sm font-medium ${tab === t ? "text-white" : ""}`}>{t}</button>)}
              </div>
            );
          })()}
          {tab === "Materials" ? <Materials courseId={c.id} canManage={manage} /> : tab === "Coursework" ? <Work course={c} canManage={manage} /> : <Roster courseId={c.id} />}
        </div>
      ) : <p className="card p-6">Enroll to unlock the books, notes and videos.</p>}
    </>
  );
}
