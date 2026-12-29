import { useState } from "react";
import useLibrary from "../useLibrary";
import CourseCard from "../components/CourseCard";
import CourseForm from "../components/CourseForm";
import { Button, Notice } from "../components/ui";

export default function Courses() {
  const { user, courses, setCourses, enrollment, owns, error } = useLibrary();
  const [query, setQuery] = useState("");
  const [adding, setAdding] = useState(false);
  if (!courses) return <p>Opening the library…</p>;
  const shown = courses.filter((c) => `${c.title} ${c.instructor}`.toLowerCase().includes(query.toLowerCase()));

  return (
    <>
      <div className="mb-8 flex flex-wrap items-center gap-3">
        <h1 className="mr-auto text-4xl font-extrabold">Course library</h1>
        <input aria-label="Search courses" placeholder="Search title or instructor" value={query} onChange={(e) => setQuery(e.target.value)} className="rounded-full border border-ink/20 bg-white px-5 py-2" />
        {user.role !== "STUDENT" && !adding && <Button onClick={() => setAdding(true)}>Add course</Button>}
      </div>
      <Notice>{error}</Notice>
      {adding && <CourseForm onCancel={() => setAdding(false)} onSaved={(c) => { setCourses((v) => [...v, c]); setAdding(false); }} />}
      {!shown.length && <p className="card p-10 text-center">No courses match. Try another search.</p>}
      <div className="grid gap-6 sm:grid-cols-2 xl:grid-cols-3">
        {shown.map((c) => <CourseCard key={c.id} course={c} tag={enrollment(c.id) ? "Enrolled" : user.role === "TUTOR" && owns(c) ? "Yours" : null} />)}
      </div>
    </>
  );
}
