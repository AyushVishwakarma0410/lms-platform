import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../../api/axiosConfig";

const CoursesPage = () => {
  const navigate = useNavigate();
  const [courses, setCourses] = useState([]);
  const [loading, setLoading] = useState(true);

  const user = JSON.parse(localStorage.getItem("user"));

  useEffect(() => {
    if (!user) return navigate("/login");

    api
      .get("/courses") // Fetch all courses from backend
      .then((res) => setCourses(res.data))
      .catch((err) => console.error(err))
      .finally(() => setLoading(false));
  }, [navigate, user]);

  const handleEnroll = (courseId) => {
    api
      .post(`/students/${user.id}/enroll/${courseId}`)
      .then(() => alert("Enrolled successfully!"))
      .catch((err) => console.error(err));
  };

  const handleDelete = (courseId) => {
    if (!window.confirm("Are you sure you want to delete this course?")) return;

    api
      .delete(`/courses/${courseId}`)
      .then(() => setCourses(courses.filter(c => c.id !== courseId)))
      .catch((err) => console.error(err));
  };

  if (loading) return <h1 className="text-center mt-20 text-xl">Loading...</h1>;

  return (
    <div className="p-6 bg-gray-100 min-h-screen">
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-3xl font-bold">Courses</h1>
        {(user.role === "TUTOR" || user.role === "ADMIN") && (
          <button
            onClick={() => navigate("/courses/new")}
            className="bg-green-500 hover:bg-green-600 text-white px-4 py-2 rounded-lg"
          >
            Add New Course
          </button>
        )}
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {courses.map((course) => (
          <div key={course.id} className="p-4 border rounded-lg shadow hover:shadow-lg transition">
            <h3 className="font-bold text-lg mb-2">{course.name}</h3>
            <p className="text-gray-600 mb-2">{course.description}</p>
            <p className="text-gray-500 mb-2"><strong>Instructor:</strong> {course.tutor?.name || "N/A"}</p>
            <div className="flex space-x-2">
              {user.role === "STUDENT" && (
                <button
                  onClick={() => handleEnroll(course.id)}
                  className="bg-blue-500 hover:bg-blue-600 text-white px-3 py-1 rounded"
                >
                  Enroll
                </button>
              )}
              {(user.role === "TUTOR" || user.role === "ADMIN") && (
                <>
                  <button
                    onClick={() => navigate(`/courses/${course.id}`)}
                    className="bg-yellow-500 hover:bg-yellow-600 text-white px-3 py-1 rounded"
                  >
                    Manage
                  </button>
                  {user.role === "ADMIN" && (
                    <button
                      onClick={() => handleDelete(course.id)}
                      className="bg-red-500 hover:bg-red-600 text-white px-3 py-1 rounded"
                    >
                      Delete
                    </button>
                  )}
                </>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default CoursesPage;
