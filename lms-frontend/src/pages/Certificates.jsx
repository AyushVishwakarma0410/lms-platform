import { useEffect, useState } from "react";
import api from "../api/axiosConfig";
import { useAuth } from "../context/AuthContext";
import { errorText } from "../services";
import { Button, Notice } from "../components/ui";

export default function Certificates() {
  const { user } = useAuth();
  const student = user.role === "STUDENT";
  const [rows, setRows] = useState([]);
  const [error, setError] = useState("");
  const [printing, setPrinting] = useState(null);
  const fail = (e) => setError(errorText(e));
  const load = () => api.get("/certificates").then((r) => setRows(r.data)).catch(fail);
  useEffect(() => { load(); }, []);
  useEffect(() => { if (printing) window.print(); }, [printing]);

  const decide = (id, approve, file) => {
    const body = new FormData();
    body.append("approve", approve);
    if (file) body.append("file", file);
    if (!approve) {
      const reason = window.prompt("Reason for rejecting?");
      if (reason === null) return;
      body.append("reason", reason);
    }
    setError("");
    api.post(`/certificates/${id}/decide`, body).then(load).catch(fail);
  };
  const download = (c) => api.get(`/certificates/${c.id}/file`, { responseType: "blob" }).then(({ data }) => {
    Object.assign(document.createElement("a"), { href: URL.createObjectURL(data), download: `${c.courseTitle} certificate.pdf` }).click();
  }).catch(fail);

  return (
    <>
      <h1 className="mb-6 text-4xl font-extrabold">{student ? "My certificates" : "Certificate requests"}</h1>
      <Notice>{error}</Notice>
      {!rows.length && <p className="card p-8">{student ? "Complete a course, then request its certificate from Coursework." : "No requests yet."}</p>}
      <div className="space-y-4">
        {rows.map((c) => (
          <article key={c.id} className="card p-5">
            <h2 className="text-xl font-semibold">{c.courseTitle}</h2>
            <p className="text-sm">{!student && `${c.name} (${c.email}) · completed all required work · `}{(!student || c.status === "ISSUED") && `${c.percentage}% · `}{c.status}{c.reason && `: ${c.reason}`}</p>
            {c.code && <p className="break-all text-xs">Verify: {window.location.origin}/verify/{c.code}</p>}
            <div className="mt-3 flex flex-wrap items-center gap-2">
              {c.status === "ISSUED" && (c.uploaded ? <Button onClick={() => download(c)}>Download PDF</Button> : <Button onClick={() => setPrinting({ ...c })}>Print or save as PDF</Button>)}
              {!student && c.status === "REQUESTED" && (
                <>
                  <CourseAction certificate={c} decide={decide} />
                  <Button variant="danger" onClick={() => decide(c.id, false)}>Reject</Button>
                </>
              )}
            </div>
          </article>
        ))}
      </div>
      {printing && (
        <div id="certificate" className="mt-8 border-8 border-double border-ink bg-paper p-10 text-center">
          <p className="font-display text-3xl font-extrabold">Certificate of Completion</p>
          <p className="mt-6 font-display text-4xl text-teal-700">{printing.name}</p>
          <p className="mt-3">completed <strong>{printing.courseTitle}</strong>, taught by {printing.instructor}, with {printing.percentage}%.</p>
          <p className="mt-6 break-all text-xs">Issued {printing.issuedOn} · {window.location.origin}/verify/{printing.code}</p>
        </div>
      )}
    </>
  );
}

function CourseAction({ certificate, decide }) {
  const [mode, setMode] = useState(null);
  useEffect(() => { api.get(`/courses/${certificate.courseId}`).then((r) => setMode(r.data.certificateMode || "LMS")); }, []);
  if (!mode) return null;
  if (mode === "LMS") return <Button onClick={() => decide(certificate.id, true)}>Approve</Button>;
  return <label className="text-sm">Upload certificate PDF <input type="file" accept=".pdf" onChange={(e) => e.target.files[0] && decide(certificate.id, true, e.target.files[0])} /></label>;
}
