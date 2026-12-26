import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Dashboard() {
  const { user } = useAuth();
  return (
    <>
      <h1 className="text-3xl font-semibold text-slate-900">Welcome, {user.name}</h1>
      <p className="mt-2 text-slate-600">{user.email}, signed in as {user.role.toLowerCase()}</p>
      <Link to="/courses" className="mt-6 inline-block rounded-md bg-teal-700 px-4 py-2 text-sm font-medium text-white">View courses</Link>
    </>
  );
}
