import axios from "axios";
const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || "http://localhost:8080/api" });
const session = () => JSON.parse(localStorage.getItem("user"));

api.interceptors.request.use((config) => {
  const token = session()?.token;
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
api.interceptors.response.use(undefined, (error) => {
  if (error.response?.status === 401 && session()) {
    localStorage.removeItem("user");
    window.location.assign("/login");
  }
  return Promise.reject(error);
});
export default api;
