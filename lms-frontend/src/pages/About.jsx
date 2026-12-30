import { useEffect, useState } from "react";
import api from "../api/axiosConfig";
import { useAuth } from "../context/AuthContext";
import { errorText } from "../services";
import { Button, Notice } from "../components/ui";

const HELP_EMAIL = "helpdesk@example.com"; // change to your real address

export default function About() {
  const admin = useAuth().user.role === "ADMIN";
  const [threads, setThreads] = useState([]);
  const [who, setWho] = useState("");
  const [messages, setMessages] = useState([]);
  const [text, setText] = useState("");
  const [error, setError] = useState("");
  const fail = (e) => setError(errorText(e));
  const url = admin ? `/help/thread?email=${encodeURIComponent(who)}` : "/help";
  const load = () => {
    if (admin) api.get("/help/threads").then((r) => setThreads(r.data)).catch(fail);
    if (!admin || who) api.get(url).then((r) => setMessages(r.data)).catch(fail);
  };
  // Checks for new messages every 5 seconds
  useEffect(() => { load(); const t = setInterval(load, 5000); return () => clearInterval(t); }, [who]);
  const send = (e) => {
    e.preventDefault();
    api.post(url, { text }).then(() => { setText(""); load(); }).catch(fail);
  };

  return (
    <div className="max-w-2xl space-y-6">
      <section className="card p-6">
        <h1 className="text-3xl font-extrabold">About LAERVIK</h1>
        <p className="mt-3">A learning platform where verified tutors publish courses, students learn from books, notes and videos, and completed work earns a certificate.</p>
        <p className="mt-3">Help desk: <a className="underline" href={`mailto:${HELP_EMAIL}`}>{HELP_EMAIL}</a></p>
      </section>
      <section className="card p-6">
        <h2 className="mb-3 text-2xl font-semibold">Help desk chat</h2>
        <Notice>{error}</Notice>
        {admin && (
          <select aria-label="Conversation" className="mb-3 w-full rounded-lg border p-2" value={who} onChange={(e) => { setWho(e.target.value); setMessages([]); }}>
            <option value="">Choose a conversation</option>
            {threads.map((t) => <option key={t}>{t}</option>)}
          </select>
        )}
        <div className="max-h-80 space-y-2 overflow-y-auto" aria-live="polite">
          {messages.map((m) => (
            <p key={m.id} className={`w-fit max-w-[80%] whitespace-pre-wrap break-words rounded-2xl px-4 py-2 text-sm ${m.fromAdmin === admin ? "ml-auto bg-teal-700 text-white" : "bg-paper"}`}>{m.text}</p>
          ))}
        </div>
        {(!admin || who) && (
          <form onSubmit={send} className="mt-3 flex gap-2">
            <input aria-label="Message" required maxLength="2000" placeholder="Type your message" value={text} onChange={(e) => setText(e.target.value)} className="flex-1 rounded-full border px-4" />
            <Button>Send</Button>
          </form>
        )}
      </section>
    </div>
  );
}
