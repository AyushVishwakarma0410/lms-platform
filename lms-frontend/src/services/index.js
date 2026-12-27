import api from "../api/axiosConfig";
const data = (r) => r.data;

export const login = (body) => api.post("/auth/login", body).then(data);
export const signup = (body) => api.post("/auth/signup", body).then(data);
export const getCourses = () => api.get("/courses").then(data);
export const deleteCourse = (id) => api.delete(`/courses/${id}`);
export const getEnrollments = (sid) => api.get(`/enrollments/student/${sid}`).then(data);
export const enroll = (studentId, courseId) => api.post("/enrollments", { studentId, courseId }).then(data);
// The login response carries the student's id
export const findStudent = async () => {
  const id = JSON.parse(localStorage.getItem("user"))?.studentId;
  return id ? { id } : null;
};

export const errorText = (e) => {
  const body = e.response?.data;
  const text = body?.message || (typeof body === "string" ? body : "");
  if (!text) return "Something went wrong. Check that the server is running.";
  // Spring validation errors are very long: keep only the readable messages
  const found = [...text.matchAll(/default message \[([^\[\]]* [^\[\]]*)\]\]/g)].map((m) => m[1]);
  return found.length ? found.join(". ") : text;
};

export const saveCourse = (c) =>
  (c.id ? api.put(`/courses/${c.id}`, c) : api.post("/courses", c)).then(data);

export const list = (path) => api.get(path).then(data);
export const save = (path, item) => (item.id ? api.put(`${path}/${item.id}`, item) : api.post(path, item)).then(data);
export const remove = (path, id) => api.delete(`${path}/${id}`);
export const updateEnrollment = (id, body) => api.patch(`/enrollments/${id}`, body).then(data);
