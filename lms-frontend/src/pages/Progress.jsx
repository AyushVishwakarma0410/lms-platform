import { useEffect, useState } from "react";
import api from "../api/axiosConfig";
import { errorText } from "../services";
import { Notice } from "../components/ui";

export default function Progress() {
  const [groups, setGroups] = useState(null);
  const [error, setError] = useState("");
  const load = () => api.get("/progress").then((r) => setGroups(r.data)).catch((e) => { setError(errorText(e)); setGroups((g) => g || []); });
  useEffect(() => { load(); }, []);
  const toggle = (g) => api.patch(`/progress/course/${g.courseId}/certificates?on=${!g.certificates}`).then(load).catch((e) => setError(errorText(e)));
  if (!groups) return <p>Loading…</p>;

  return (
    <>
      <h1 className="mb-6 text-4xl font-extrabold">My students</h1>
      <Notice>{error}</Notice>
      {!groups.length && <p className="card p-8">You have no courses yet.</p>}
      <div className="space-y-6">
        {groups.map((g) => (
          <section key={g.courseId} className="card p-6">
            <div className="flex flex-wrap items-center gap-3">
              <h2 className="mr-auto text-2xl font-semibold">{g.title}</h2>
              <span className="text-sm">Certificates {g.certificates ? "on" : "off"}</span>
              <button type="button" role="switch" aria-checked={g.certificates} aria-label={`Certificates for ${g.title}`} onClick={() => toggle(g)}
                className={`h-7 w-12 rounded-full p-1 transition-colors ${g.certificates ? "bg-teal-700" : "bg-ink/20"}`}>
                <span className={`block h-5 w-5 rounded-full bg-white transition-transform ${g.certificates ? "translate-x-5" : ""}`} />
              </button>
            </div>
            <p className="mt-2 text-sm font-medium">{g.students.length} enrolled · {g.completionRate}% completed · average score {g.averageScore == null ? "none yet" : `${g.averageScore}%`}</p>
            {!g.students.length && <p className="mt-3 text-sm">No students enrolled.</p>}
            {g.students.map((s) => (
              <div key={s.email} className="mt-3 flex flex-wrap items-center gap-3 border-t pt-3 text-sm">
                <span className="min-w-48 flex-1">{s.name} <span className="text-ink/60">{s.email}</span></span>
                <progress aria-label={`${s.name} progress`} max="100" value={s.progress} />
                <span className="w-10 text-right">{s.progress}%</span>
              </div>
            ))}
          </section>
        ))}
      </div>
    </>
  );
}
