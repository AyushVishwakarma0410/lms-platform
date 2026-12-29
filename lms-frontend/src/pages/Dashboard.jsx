import { Link } from "react-router-dom";
import useLibrary from "../useLibrary";
import CourseCard from "../components/CourseCard";
import { Notice } from "../components/ui";

export default function Dashboard() {
  const { user, courses, mine, enrollment, owns, error } = useLibrary();
  if (!courses) return <p>Loading…</p>;
  const isStudent = user.role === "STUDENT";
  const shelf = courses.filter((c) => (isStudent ? enrollment(c.id) : owns(c)));
  const average = mine.length ? Math.round(mine.reduce((t, e) => t + (e.progress ?? 0), 0) / mine.length) : 0;
  const stats = isStudent
    ? [["Enrolled", shelf.length], ["Average progress", `${average}%`], ["In the library", courses.length]]
    : [[user.role === "ADMIN" ? "Courses" : "Your courses", shelf.length], ["In the library", courses.length]];

  return (
    <>
      <Notice>{error}</Notice>
      <section className="rounded-3xl bg-ink p-8 text-white md:p-12">
        <h1 className="text-4xl font-extrabold md:text-5xl">Hello, <span className="text-sun">{user.name}</span></h1>
        <p className="mt-3 text-white/70">{isStudent ? "Pick up where you left off." : "Here is your teaching desk."}</p>
        <div className="mt-8 flex flex-wrap gap-10">
          {stats.map(([label, value]) => <div key={label}><p className="font-display text-4xl font-semibold">{value}</p><p className="text-sm text-white/60">{label}</p></div>)}
        </div>
      </section>
      <h2 className="mb-4 mt-10 text-2xl font-semibold">{isStudent ? "Your shelf" : "Courses you manage"}</h2>
      {!shelf.length && <p className="card p-8">Nothing here yet. <Link to="/courses" className="underline">Open the course library</Link></p>}
      <div className="grid gap-6 sm:grid-cols-2 xl:grid-cols-3">{shelf.map((c) => <CourseCard key={c.id} course={c} />)}</div>
    </>
  );
}
