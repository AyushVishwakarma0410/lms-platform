import { useEffect, useState } from "react";
import api from "../api/axiosConfig";
import { errorText } from "../services";
import { Button, Field, Notice } from "./ui";

const blank = { title: "", type: "NOTES", url: "", file: null };
const youtubeId = (url) => url.match(/(?:v=|youtu\.be\/)([\w-]{11})/)?.[1];

export default function Materials({ courseId, canManage }) {
  const [items, setItems] = useState(null);
  const [form, setForm] = useState(blank);
  const [videos, setVideos] = useState({});
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  const fail = (e) => setError(errorText(e));
  const load = () => api.get(`/materials/course/${courseId}`).then((r) => setItems(r.data)).catch(fail);
  useEffect(() => { load(); }, [courseId]);

  const add = async (e) => {
    e.preventDefault();
    const element = e.target;
    const body = new FormData();
    Object.entries(form).forEach(([k, v]) => v && body.append(k, v));
    setBusy(true); setError("");
    try {
      await api.post(`/materials/course/${courseId}`, body);
      setForm(blank); element.reset(); await load();
    } catch (err) { fail(err); }
    setBusy(false);
  };

  // Files need the login token, so fetch them first and then show or download them
  const open = async (m) => {
    try {
      const { data } = await api.get(`/materials/${m.id}/file`, { responseType: "blob" });
      const link = URL.createObjectURL(data);
      if (m.type === "VIDEO") return setVideos((v) => ({ ...v, [m.id]: link }));
      const a = Object.assign(document.createElement("a"), { href: link, download: `${m.title}.pdf` });
      a.click();
      URL.revokeObjectURL(link);
    } catch (err) { fail(err); }
  };
  const del = (id) => window.confirm("Delete this material?") && api.delete(`/materials/${id}`).then(load).catch(fail);
  const box = "mt-1 w-full rounded-md border border-slate-300 px-3 py-2";

  return (
    <section className="w-full border-t pt-4">
      <Notice>{error}</Notice>
      {items && !items.length && <p className="text-sm text-slate-600">No materials yet.</p>}
      {items?.map((m) => (
        <div key={m.id} className="py-2">
          <div className="flex flex-wrap items-center gap-2">
            <span className="flex-1 text-sm">Module {m.module ?? 1} · {m.type}: {m.title}</span>
            {m.file && <Button variant="quiet" onClick={() => open(m)}>{m.type === "VIDEO" ? "Play" : "Download"}</Button>}
            {canManage && <Button variant="danger" onClick={() => del(m.id)}>Delete</Button>}
          </div>
          {m.url && <iframe className="mt-2 aspect-video w-full max-w-xl" title={m.title} allowFullScreen referrerPolicy="strict-origin-when-cross-origin" src={`https://www.youtube-nocookie.com/embed/${youtubeId(m.url)}`} />}
          {videos[m.id] && <video className="mt-2 w-full max-w-xl" controls src={videos[m.id]} />}
        </div>
      ))}
      {canManage && (
        <form onSubmit={add} className="mt-4 grid gap-3 sm:grid-cols-2">
          <Field label="Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
          <Field label="Type">
            <select className={box} value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
              <option value="NOTES">Notes (PDF)</option>
              <option value="BOOK">Book (PDF)</option>
              <option value="VIDEO">Video</option>
            </select>
          </Field>
          <Field label={form.type === "VIDEO" ? "MP4 file" : "PDF file"} type="file" required={false} accept={form.type === "VIDEO" ? ".mp4" : ".pdf"} onChange={(e) => setForm({ ...form, file: e.target.files[0] })} />
          {form.type === "VIDEO" && <Field label="Or a YouTube link" required={false} value={form.url} onChange={(e) => setForm({ ...form, url: e.target.value })} />}
          <Field label="Module number" type="number" min="1" value={form.module ?? 1} onChange={(e) => setForm({ ...form, module: e.target.value })} />
          <Button className="justify-self-start" disabled={busy}>{busy ? "Uploading…" : "Add material"}</Button>
        </form>
      )}
    </section>
  );
}
