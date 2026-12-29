import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import api from "../api/axiosConfig";

export default function Verify() {
  const { code } = useParams();
  const [c, setC] = useState(undefined);
  useEffect(() => { api.get(`/certificates/verify/${code}`).then((r) => setC(r.data)).catch(() => setC(null)); }, [code]);
  return (
    <div className="card mx-auto mt-20 max-w-md p-8 text-center">
      {c === undefined ? "Checking…" : c ? <><h1 className="text-2xl font-extrabold">Valid certificate</h1><p className="mt-3">{c.name} completed {c.courseTitle} with {c.instructor} on {c.issuedOn}.</p></> : "No certificate was found for this code."}
    </div>
  );
}
