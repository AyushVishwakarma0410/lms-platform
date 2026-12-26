import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

const TutorDashboard = () => {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);

  useEffect(() => {
    const storedUser = JSON.parse(localStorage.getItem("user"));
    if (!storedUser || storedUser.role !== "TUTOR") return navigate("/login");
    setUser(storedUser);
  }, [navigate]);

  if (!user)
    return (
      <div className="min-h-screen flex items-center justify-center text-xl text-gray-700">
        Loading...
      </div>
    );

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-100 via-white to-gray-200 p-8">

      {/* Header */}
      <div className="flex justify-between items-center mb-10">
        <h1 className="text-4xl font-extrabold text-gray-800 tracking-tight">
          👨‍🏫 Welcome, {user.name}
        </h1>

        <button
          onClick={() => {
            localStorage.removeItem("user");
            navigate("/login");
          }}
          className="bg-red-500 hover:bg-red-600 px-5 py-2.5 rounded-xl text-white shadow-md transition"
        >
          Logout
        </button>
      </div>

      {/* Grid Section */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-8">

        {/* Profile Card */}
        <div className="backdrop-blur-xl bg-white/70 border border-white/40 shadow-xl p-8 rounded-3xl hover:shadow-2xl transition duration-300">
          <h2 className="text-2xl font-semibold text-gray-800 mb-6">
            📄 Profile Information
          </h2>

          <div className="space-y-3 text-gray-700 text-lg">
            <p><strong>ID:</strong> {user.id}</p>
            <p><strong>Name:</strong> {user.name}</p>
            <p><strong>Email:</strong> {user.email}</p>
            <p><strong>Role:</strong> {user.role}</p>
          </div>
        </div>

        {/* Actions Card */}
        <div className="backdrop-blur-xl bg-white/70 border border-white/40 shadow-xl p-8 rounded-3xl hover:shadow-2xl transition duration-300">
          <h2 className="text-2xl font-semibold text-gray-800 mb-6">
            ⚙️ Tutor Actions
          </h2>

          <div className="space-y-4">

            <button
              onClick={() => navigate("/tutor/courses")}
              className="w-full bg-blue-600 hover:bg-blue-700 transition px-6 py-3 rounded-xl text-white text-lg font-medium shadow-md"
            >
              Manage Courses
            </button>

            <button
              onClick={() => navigate("/tutor/create-course")}
              className="w-full bg-green-600 hover:bg-green-700 transition px-6 py-3 rounded-xl text-white text-lg font-medium shadow-md"
            >
              Create New Course
            </button>

            <button
              onClick={() => navigate("/tutor/students")}
              className="w-full bg-indigo-600 hover:bg-indigo-700 transition px-6 py-3 rounded-xl text-white text-lg font-medium shadow-md"
            >
              View Enrolled Students
            </button>

            <button
              onClick={() => navigate("/tutor/profile")}
              className="w-full bg-gray-700 hover:bg-gray-800 transition px-6 py-3 rounded-xl text-white text-lg font-medium shadow-md"
            >
              Edit Profile
            </button>

          </div>
        </div>

      </div>

      {/* Footer */}
      <div className="text-center mt-12 text-gray-600 text-sm">
        © {new Date().getFullYear()} LMS Portal | Instructor Dashboard
      </div>

    </div>
  );
};

export default TutorDashboard;
