import { useEffect, useState } from "react";
import { useAuth } from "./context/AuthContext";
import * as s from "./services";

export default function useLibrary() {
  const { user } = useAuth();
  const [courses, setCourses] = useState(null);
  const [student, setStudent] = useState(null);
  const [mine, setMine] = useState([]);
  const [error, setError] = useState("");
  const fail = (e) => setError(s.errorText(e));

  useEffect(() => {
    s.getCourses().then(setCourses).catch((e) => { setCourses([]); fail(e); });
    s.findStudent(user.email).then(async (found) => {
      if (user.role !== "STUDENT" || !found) return;
      setStudent(found);
      setMine(await s.getEnrollments(found.id));
    }).catch(fail);
  }, [user.email, user.role]);

  const owns = (c) => user.role === "ADMIN" || c.tutorEmail === user.email;
  const enrollment = (id) => mine.find((e) => e.courseId === id);
  const join = (id) => s.enroll(student.id, id).then((e) => setMine((v) => [...v, e])).catch(fail);
  return { user, courses, setCourses, student, mine, enrollment, owns, join, error, fail };
}
