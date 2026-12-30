import { useEffect, useState } from "react";
import api from "../api/axiosConfig";
import { useAuth } from "../context/AuthContext";
import { errorText } from "../services";
import { Button, Field, Notice } from "./ui";

const box = "w-full rounded-lg border border-ink/20 px-3 py-2";
const newQuestion = () => ({ type: "CHOICE", fillAnswer: "", prompt: "", a: "", b: "", c: "", d: "", correct: 0 });

export default function Work({ course, canManage }) {
  const { user } = useAuth();
  const [board, setBoard] = useState(null);
  const [draft, setDraft] = useState(null);
  const [answers, setAnswers] = useState({});
  const [error, setError] = useState("");
  const [done, setDone] = useState("");
  const [busy, setBusy] = useState(false);
  const [closed, setClosed] = useState({});
  const [graded, setGraded] = useState(null);
  const load = () => api.get(`/work/course/${course.id}`).then((r) => setBoard(r.data));
  const run = (p, message = "") => { setError(""); setDone(""); setBusy(true); return p.then(load).then(() => setDone(message)).catch((e) => setError(errorText(e))).finally(() => setBusy(false)); };
  useEffect(() => { run(Promise.resolve()); }, [course.id]);
  const [pdfs, setPdfs] = useState([]);
  const [thinking, setThinking] = useState(false);
  useEffect(() => { if (canManage) api.get(`/materials/course/${course.id}`).then((r) => setPdfs(r.data.filter((m) => m.file && m.type !== "VIDEO"))).catch(() => {}); }, [course.id]);
  if (!board) return error ? <Notice>{error}</Notice> : <div className="space-y-3" aria-label="Loading"><div className="skeleton" /><div className="skeleton" /></div>;

  const draftFrom = (id) => {
    setThinking(true); setError("");
    api.post(`/ai/quiz/${id}`)
      .then((r) => setDraft({ kind: "QUIZ", title: "Quiz", instructions: "", questions: r.data.map((q) => ({ ...newQuestion(), ...q })) }))
      .catch((e) => setError(errorText(e))).finally(() => setThinking(false));
  };
  const setQ = (i, key, value) => setDraft({ ...draft, questions: draft.questions.map((q, j) => (j === i ? { ...q, [key]: value } : q)) });
  const create = (e) => {
    e.preventDefault();
    run((draft.id ? api.put(`/work/${draft.id}`, draft) : api.post(`/work/course/${course.id}`, draft.kind === "QUIZ" ? { ...draft, retake: draft.retake || "UNLIMITED" } : draft)).then(() => setDraft(null)), draft.id ? "Saved. Questions and marks stay locked once answered." : "Published");
  };
  const grade = (e, id) => {
    e.preventDefault();
    const f = new FormData(e.target);
    setGraded(null);
    run(api.patch(`/work/submissions/${id}`, { marks: Number(f.get("marks")), feedback: f.get("feedback") }), "✓ Marks saved and feedback sent to the student").then(() => setGraded(id));
  };

  return (
    <div className="space-y-4">
      <Notice>{error}</Notice>
      {done && <div key={done} className="toast"><Notice ok>{done}</Notice></div>}
            {board.certificate && !canManage && (
        <Button onClick={() => run(api.post(`/certificates/course/${course.id}`).then(() => window.location.assign("/certificates")))}>Request certificate</Button>
      )}
      {!board.tasks.length && <p className="text-sm">No quizzes or assignments yet.</p>}
      {[...board.tasks].sort((x, y) => (x.module || 1) - (y.module || 1)).map((t, index, all) => {
        const mine = !canManage && board.submissions.find((s) => s.taskId === t.id);
        const picks = answers[t.id] || [];
        const max = t.maxMarks || 100;
        const marksOf = (score) => Math.round((score * max) / 100);
        const pick = (i, v) => { const next = [...picks]; next[i] = v; setAnswers({ ...answers, [t.id]: next }); };
        const heading = index === 0 || (all[index - 1].module || 1) !== (t.module || 1);
        const used = mine?.attempts || 0;
        const askFirst = t.retake === "REQUEST" && used > 0 && mine.retake !== "ALLOWED";
        return (
          <div key={t.id}>
          {heading && (
            <h2 className="mb-2 mt-4 text-xl font-semibold">
              <button type="button" aria-expanded={!closed[t.module || 1]} onClick={() => setClosed({ ...closed, [t.module || 1]: !closed[t.module || 1] })}>
                <span className="chevron mr-2" aria-hidden="true">▾</span>Module {t.module || 1}
              </button>
            </h2>
          )}
          <div className="fold" data-closed={!!closed[t.module || 1]} inert={!!closed[t.module || 1]}><div>
          <article className="rounded-xl border border-ink/10 p-4">
            <div className="flex items-center gap-2">
              <h3 className="mr-auto font-semibold">{t.title} <span className="text-xs text-ink/60">{t.kind}{t.mandatory && ", mandatory"}{t.requiresPrevious && ", needs previous assignment"}</span></h3>
              {mine?.score != null && <span className="rounded-full bg-sun px-3 py-1 text-sm">{marksOf(mine.score)}/{max}</span>}
              {canManage && <Button variant="quiet" onClick={() => setDraft(t)}>Edit</Button>}
              {canManage && <Button variant="danger" onClick={() => window.confirm("Delete this and all its submissions?") && run(api.delete(`/work/${t.id}`))}>Delete</Button>}
            </div>
            <p className="whitespace-pre-wrap text-sm">{t.instructions}</p>
            <p className="text-xs text-ink/60">Max marks {max}, pass {t.passMarks ?? Math.ceil(max * (t.kind === "QUIZ" ? 0.6 : 0.4))}</p>
            {mine && !mine.graded && <p className="mt-2 text-sm font-medium text-teal-700"><svg className="tick mr-1 inline h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="3" aria-hidden="true"><path d="M5 13l4 4L19 7" /></svg>Submitted. Waiting for marking.</p>}
            {mine?.graded && mine.feedback && <p className="mt-2 text-sm">Feedback: {mine.feedback}</p>}
            <p className="text-xs text-ink/60">Module {t.module ?? 1}{t.dueDate && <span className={new Date(`${t.dueDate}T23:59:59`) < new Date() ? "font-semibold text-red-700" : new Date(`${t.dueDate}T23:59:59`) - new Date() < 3 * 864e5 ? "font-semibold text-amber-700" : ""}> · due {t.dueDate}</span>}{t.maxAttempts && ` · ${mine?.attempts ?? 0} of ${t.maxAttempts} attempts used`}</p>
            {!canManage && t.kind === "QUIZ" && t.questions.map((q, i) => (
              <fieldset key={i} className="mt-3 text-sm">
                <legend className="font-medium">{i + 1}. {q.prompt} ({q.marks || 1})</legend>
                {q.type === "FILL" && <input aria-label="Your answer" className={box} onChange={(e) => pick(i, e.target.value)} />}
                {q.type === "WRITTEN" && <textarea aria-label="Your answer" rows="3" maxLength="1000" className={box} onChange={(e) => pick(i, e.target.value)} />}
                {(q.type === "TRUEFALSE" ? [["true", "True"], ["false", "False"]] : !q.type || q.type === "CHOICE" ? [q.a, q.b, q.c, q.d].map((o, n) => [String(n), o]) : []).map(([value, label]) => (
                  <label key={value} className="block py-1"><input type="radio" name={`${t.id}-${i}`} className="mr-2" onChange={() => pick(i, value)} />{label}</label>
                ))}
              </fieldset>
            ))}
            {!canManage && t.kind === "ASSIGNMENT" && !mine?.graded && (
              <textarea aria-label="Your answer" className={`${box} mt-2`} rows="4" placeholder="Type your answer or paste a link" defaultValue={mine?.answer}
                  onChange={(e) => setAnswers({ ...answers, [t.id]: e.target.value })} />)}
            {!canManage && askFirst && (mine.retake === "REQUESTED"
              ? <p className="mt-2 text-sm">Retest requested. Waiting for your tutor.</p>
              : <div className="mt-2 flex items-center gap-2 text-sm">{mine.retake === "DENIED" && "Your last request was declined."}<Button variant="quiet" disabled={busy} onClick={() => run(api.post(`/work/submissions/${mine.id}/request-retake`), "Retest requested")}>Request retest</Button></div>)}
            {!canManage && !askFirst && !(t.kind === "ASSIGNMENT" && mine?.graded) && (
              <Button disabled={busy} className="mt-3" onClick={() => run(api.post(`/work/${t.id}/submit`,
                t.kind === "QUIZ" ? { choices: Array.from(t.questions, (_, i) => picks[i] ?? null) } : { text: answers[t.id] ?? mine?.answer }))}>{busy && <span className="spinner" aria-hidden="true" />}{busy ? "Working…" : "Submit"}</Button>
            )}
            {canManage && board.submissions.filter((s) => s.taskId === t.id).map((s) => (
              <form key={s.id} onSubmit={(e) => grade(e, s.id)} className={`mt-3 border-t pt-3 text-sm ${graded === s.id ? "saved" : ""}`}>
                <p className="font-medium">{s.name}: {s.graded ? `graded ${marksOf(s.score)}/${max}` : "waiting for marking"}</p>
                <p className="whitespace-pre-wrap break-words">{s.answer}</p>
                {s.retake === "REQUESTED" && (
                  <div className="mt-2 flex items-center gap-2 rounded-lg bg-paper p-2">
                    <span className="mr-auto">Asks for a retest</span>
                    <Button type="button" onClick={() => run(api.post(`/work/submissions/${s.id}/retake?allow=true`), "Retest allowed")}>Allow</Button>
                    <Button type="button" variant="danger" onClick={() => run(api.post(`/work/submissions/${s.id}/retake?allow=false`), "Request discarded")}>Discard</Button>
                  </div>
                )}
                <div className="mt-2 flex gap-2">
                  <input name="marks" aria-label="Marks" type="number" min="0" max={max} required placeholder={`of ${max}`} defaultValue={s.graded ? marksOf(s.score) : ""} className="w-24 rounded-lg border px-2" />
                  <input name="feedback" aria-label="Feedback" placeholder="Feedback" defaultValue={s.feedback ?? ""} className={box} />
                  <Button>{s.graded ? "Update" : "Grade"}</Button>
                </div>
              </form>
            ))}
          </article>
          </div></div>
          </div>
        );
      })}
      {board.locked.map((l, i) => <p key={i} className="rounded-lg bg-paper p-3 text-sm">🔒 Module {l.module}: {l.title}. {l.reason}.</p>)}
      {canManage && !draft && pdfs.length > 0 && (
        <select aria-label="Draft a quiz with AI" className={box} value="" disabled={thinking} onChange={(e) => draftFrom(e.target.value)}>
          <option value="">{thinking ? "Reading the PDF…" : "Draft a quiz with AI from a PDF"}</option>
          {pdfs.map((m) => <option key={m.id} value={m.id}>{m.title}</option>)}
        </select>
      )}
      {canManage && !draft && (
        <div className="flex gap-2">
          <Button onClick={() => setDraft({ kind: "QUIZ", title: "", instructions: "", questions: [newQuestion()] })}>New quiz</Button>
          <Button variant="quiet" onClick={() => setDraft({ kind: "ASSIGNMENT", title: "", instructions: "", questions: [] })}>New assignment</Button>
        </div>
      )}
      {draft && (
        <form onSubmit={create} className="space-y-3 rounded-xl bg-paper p-4">
          <Field label="Title" value={draft.title} onChange={(e) => setDraft({ ...draft, title: e.target.value })} />
          <div className="grid gap-3 sm:grid-cols-3">
            <Field label="Module" type="number" min="1" required={false} value={draft.module ?? 1} onChange={(e) => setDraft({ ...draft, module: e.target.value })} />
            <Field label="Deadline" type="date" required={false} value={draft.dueDate ?? ""} onChange={(e) => setDraft({ ...draft, dueDate: e.target.value || null })} />
            {draft.kind === "QUIZ" && (
              <Field label="Retests">
                <select className={box} value={draft.retake || "UNLIMITED"} onChange={(e) => setDraft({ ...draft, retake: e.target.value })}>
                  <option value="UNLIMITED">As many times as the student wants</option>
                  <option value="REQUEST">Student must request, I decide</option>
                  <option value="LIMITED">Fixed number of attempts</option>
                </select>
              </Field>
            )}
            {draft.retake === "LIMITED" && <Field label="Attempt limit" type="number" min="1" required={false} value={draft.maxAttempts ?? ""} onChange={(e) => setDraft({ ...draft, maxAttempts: e.target.value || null })} />}
          </div>
          <div className="grid gap-3 sm:grid-cols-2">
            {draft.kind === "ASSIGNMENT" && <Field label="Maximum marks" type="number" min="1" required={false} value={draft.maxMarks ?? ""} placeholder="100" onChange={(e) => setDraft({ ...draft, maxMarks: e.target.value || null })} />}
            <Field label="Passing marks" type="number" min="0" required={false} value={draft.passMarks ?? ""} onChange={(e) => setDraft({ ...draft, passMarks: e.target.value || null })} />
          </div>
          <textarea aria-label="Instructions" placeholder="Instructions" className={box} value={draft.instructions} onChange={(e) => setDraft({ ...draft, instructions: e.target.value })} />
          {draft.kind === "QUIZ" && <label className="block text-sm"><input type="checkbox" className="mr-2" checked={!!draft.mandatory} onChange={(e) => setDraft({ ...draft, mandatory: e.target.checked })} />Mandatory for course completion</label>}
          <label className="block text-sm"><input type="checkbox" className="mr-2" checked={!!draft.requiresPrevious} onChange={(e) => setDraft({ ...draft, requiresPrevious: e.target.checked })} />Requires the previous assignment to be passed</label>
          {draft.questions.map((q, i) => (
            <div key={i} className="grid gap-2 sm:grid-cols-2">
              <input aria-label="Question" placeholder={`Question ${i + 1}`} required className={`${box} sm:col-span-2`} value={q.prompt} onChange={(e) => setQ(i, "prompt", e.target.value)} />
              <select aria-label="Question type" className={box} value={q.type || "CHOICE"} onChange={(e) => setQ(i, "type", e.target.value)}>
                <option value="CHOICE">Choose the correct</option><option value="FILL">Fill in the blank</option>
                <option value="TRUEFALSE">True or false</option><option value="WRITTEN">Written answer</option>
              </select>
              <input aria-label="Marks" type="number" min="1" placeholder="Marks (1)" className={box} value={q.marks ?? ""} onChange={(e) => setQ(i, "marks", e.target.value)} />
              {(!q.type || q.type === "CHOICE") && (
                <>
                  {["a", "b", "c", "d"].map((k) => <input key={k} aria-label={`Option ${k}`} placeholder={`Option ${k.toUpperCase()}`} required className={box} value={q[k]} onChange={(e) => setQ(i, k, e.target.value)} />)}
                  <label className="text-sm">Correct option <select value={q.correct} onChange={(e) => setQ(i, "correct", Number(e.target.value))}>{["A", "B", "C", "D"].map((l, n) => <option key={l} value={n}>{l}</option>)}</select></label>
                </>
              )}
              {q.type === "FILL" && <input placeholder="Correct answer" required className={box} value={q.fillAnswer || ""} onChange={(e) => setQ(i, "fillAnswer", e.target.value)} />}
              {q.type === "TRUEFALSE" && <select aria-label="Correct answer" required className={box} value={q.fillAnswer || ""} onChange={(e) => setQ(i, "fillAnswer", e.target.value)}><option value="">Correct answer</option><option value="true">True</option><option value="false">False</option></select>}
              {q.type === "WRITTEN" && (
                <>
                  <textarea placeholder="Expected answer" required className={box} value={q.modelAnswer || ""} onChange={(e) => setQ(i, "modelAnswer", e.target.value)} />
                  <select aria-label="Who marks it" className={box} value={q.grader || "TUTOR"} onChange={(e) => setQ(i, "grader", e.target.value)}><option value="TUTOR">I will mark it</option><option value="AI">AI marks it</option></select>
                </>
              )}
            </div>
          ))}
          <Notice>{error}</Notice>
          <div className="flex gap-2">
            {draft.kind === "QUIZ" && <Button type="button" variant="quiet" onClick={() => setDraft({ ...draft, questions: [...draft.questions, newQuestion()] })}>Add question</Button>}
            <Button>{draft.id ? "Save changes" : "Publish"}</Button>
            <Button type="button" variant="quiet" onClick={() => setDraft(null)}>Cancel</Button>
          </div>
        </form>
      )}
    </div>
  );
}
