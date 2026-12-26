import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

const AdminDashboard = () => {
  const navigate = useNavigate();
  const [user, setUser] = useState(null);

  useEffect(() => {
    const storedUser = JSON.parse(localStorage.getItem("user"));
    if (!storedUser || storedUser.role !== "ADMIN") return navigate("/login");
    setUser(storedUser);
  }, [navigate]);

  if (!user)
    return (
      <div className="min-h-screen flex items-center justify-center text-xl text-gray-700">
        Loading...
      </div>
    );

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-100 via-white to-blue-100 p-10">

      {/* Header */}
      <div className="flex justify-between items-center mb-12">
        <h1 className="text-4xl font-extrabold text-gray-800 tracking-tight">
          🛠 Admin Dashboard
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

      {/* Main Grid */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-8">

        {/* Profile Card */}
        <div className="md:col-span-1 backdrop-blur-xl bg-white/70 border border-white/40 shadow-xl p-8 rounded-3xl hover:shadow-2xl transition duration-300">
          <h2 className="text-2xl font-semibold text-gray-800 mb-6">
            👤 Admin Profile
          </h2>

          <div className="space-y-3 text-gray-700 text-lg">
            <p><strong>ID:</strong> {user.id}</p>
            <p><strong>Name:</strong> {user.name}</p>
            <p><strong>Email:</strong> {user.email}</p>
            <p><strong>Role:</strong> {user.role}</p>
          </div>
        </div>

        {/* Actions Card */}
        <div className="md:col-span-2 backdrop-blur-xl bg-white/70 border border-white/40 shadow-xl p-8 rounded-3xl hover:shadow-2xl transition duration-300">

          <h2 className="text-2xl font-semibold text-gray-800 mb-6">
            ⚙️ Administrative Actions
          </h2>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">

            <button
              onClick={() => navigate("/admin/users")}
              className="bg-purple-600 hover:bg-purple-700 px-5 py-4 rounded-2xl text-white text-lg font-semibold shadow-md transition"
            >
              👥 Manage Users
            </button>

            <button
              onClick={() => navigate("/admin/courses")}
              className="bg-blue-600 hover:bg-blue-700 px-5 py-4 rounded-2xl text-white text-lg font-semibold shadow-md transition"
            >
              📚 Manage Courses
            </button>

            <button
              onClick={() => navigate("/admin/reports")}
              className="bg-green-600 hover:bg-green-700 px-5 py-4 rounded-2xl text-white text-lg font-semibold shadow-md transition"
            >
              📊 View Reports
            </button>

            <button
              onClick={() => navigate("/admin/approvals")}
              className="bg-yellow-500 hover:bg-yellow-600 px-5 py-4 rounded-2xl text-white text-lg font-semibold shadow-md transition"
            >
              📝 Approve Content
            </button>

            <button
              onClick={() => navigate("/admin/settings")}
              className="bg-gray-700 hover:bg-gray-800 px-5 py-4 rounded-2xl text-white text-lg font-semibold shadow-md transition"
            >
              ⚙️ System Settings
            </button>

            <button
              onClick={() => navigate("/admin/announcements")}
              className="bg-indigo-600 hover:bg-indigo-700 px-5 py-4 rounded-2xl text-white text-lg font-semibold shadow-md transition"
            >
              📢 Announcements
            </button>

          </div>
        </div>

      </div>

      {/* Footer */}
      <div className="text-center mt-14 text-gray-600 text-sm">
        © {new Date().getFullYear()} LMS Admin Panel | Control Center
      </div>

    </div>
  );
};

export default AdminDashboard;
