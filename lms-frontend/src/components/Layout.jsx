import { Navigate, NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { Button } from "./ui";

export default function Layout() {
  const { user, signOut } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  const link = ({ isActive }) => `rounded-md px-3 py-2 text-sm ${isActive ? "bg-teal-700 text-white" : "text-slate-300 hover:bg-slate-800"}`;
  return (
    <div className="min-h-screen bg-slate-50 md:flex">
      <aside className="flex items-center gap-2 bg-slate-900 p-4 flex-wrap md:w-56 md:flex-nowrap md:flex-col md:items-stretch">
        <p className="mr-auto text-lg font-semibold text-white md:mb-6 md:mr-0">LMS</p>
        <NavLink to="/dashboard" className={link}>Home</NavLink>
        <NavLink to="/courses" className={link}>Courses</NavLink>
        {user.role === "STUDENT" && <NavLink to="/my-courses" className={link}>My Courses</NavLink>}
        <NavLink to="/books" className={link}>Books</NavLink>
        {user.role === "ADMIN" && <NavLink to="/users" className={link}>Users</NavLink>}
        {user.role === "ADMIN" && <NavLink to="/students" className={link}>Students</NavLink>}
        <Button variant="quiet" className="!text-slate-300 hover:!bg-slate-800 md:mt-auto" onClick={signOut}>Log out</Button>
      </aside>
      <main className="mx-auto w-full max-w-5xl p-6 md:p-10"><Outlet /></main>
    </div>
  );
}
