import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import { AuthProvider, useAuth } from "./context/AuthContext";
import Layout from "./components/Layout";
import AuthPage from "./pages/AuthPage";
import Dashboard from "./pages/Dashboard";
import Courses from "./pages/Courses";
import Certificates from "./pages/Certificates";
import Progress from "./pages/Progress";
import Profile from "./pages/Profile";
import About from "./pages/About";
import { Apply, Review } from "./pages/Tutor";
import Verify from "./pages/Verify";
import CoursePage from "./pages/CoursePage";

import MyCourses from "./pages/MyCourses";
import Manage from "./pages/Manage";

const person = [["name", "Name"], ["email", "Email", "email"], ["password", "Password", "password"]];
const book = [["title", "Title"], ["author", "Author"], ["isbn", "ISBN"], ["publishedYear", "Year", "number"]];

function Books() {
  const staff = useAuth().user.role !== "STUDENT";
  return <Manage key="books" title="Books" path="/books" fields={book} canEdit={staff} readOnly={!staff} />;
}
function AdminOnly({ children }) {
  return useAuth().user.role === "ADMIN" ? children : <Navigate to="/dashboard" replace />;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<AuthPage key="in" />} />
          <Route path="/signup" element={<AuthPage key="up" isSignup />} />
          <Route path="/verify/:code" element={<Verify />} />
          <Route path="/apply" element={<Apply />} />
          <Route path="/review/:token" element={<Review />} />
          <Route element={<Layout />}>
            <Route path="/profile" element={<Profile />} />
            <Route path="/about" element={<About />} />
            <Route path="/certificates" element={<Certificates />} />
            <Route path="/progress" element={<Progress />} />
            <Route path="/dashboard" element={<Dashboard />} />
            <Route path="/courses" element={<Courses />} />
            <Route path="/courses/:id" element={<CoursePage />} />
            <Route path="/my-courses" element={<MyCourses />} />
            <Route path="/books" element={<Books />} />
            <Route path="/users" element={<AdminOnly><Manage key="users" title="Users" path="/users" fields={[...person, ["role", "Role"]]} /></AdminOnly>} />
            <Route path="/students" element={<AdminOnly><Manage key="students" title="Students" path="/students" fields={person} /></AdminOnly>} />
          </Route>
          <Route path="*" element={<Navigate to="/dashboard" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
