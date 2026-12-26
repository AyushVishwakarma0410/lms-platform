import { useState } from "react";

const ExploreCoursesPage = () => {
  const [search, setSearch] = useState("");

  // Showcase Courses (Static but Realistic)
  const courses = [
    {
      id: 1,
      name: "Full-Stack Web Development",
      instructor: "Dr. Aakash Sharma",
      description:
        "Master frontend (React), backend (Spring Boot), and database design.",
    },
    {
      id: 2,
      name: "Data Structures & Algorithms in Java",
      instructor: "Prof. Meera Jain",
      description:
        "Complete roadmap for interviews — arrays, hashing, trees, DP, graphs.",
    },
    {
      id: 3,
      name: "Machine Learning with Python",
      instructor: "Rahul Verma",
      description:
        "Learn ML fundamentals including regression, classification, clustering.",
    },
    {
      id: 4,
      name: "Cyber Security & Ethical Hacking",
      instructor: "Siddharth Khanna",
      description:
        "Network security, reconnaissance, OWASP Top 10, penetration testing.",
    },
    {
      id: 5,
      name: "Java Spring Boot Advanced",
      instructor: "Anjali Gupta",
      description:
        "Build enterprise-level REST APIs with security, JPA, microservices.",
    },
    {
      id: 6,
      name: "Cloud Computing with AWS",
      instructor: "Priya Nair",
      description:
        "EC2, Lambda, S3, RDS, IAM, deployment pipelines, serverless design.",
    },
  ];

  const filtered = courses.filter((c) =>
    c.name.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="min-h-screen bg-gradient-to-br from-purple-100 via-white to-blue-100 p-10">
      <h1 className="text-4xl font-extrabold text-gray-800 mb-10 text-center">
        🌟 Explore Courses
      </h1>

      {/* Search Bar */}
      <div className="max-w-2xl mx-auto mb-10">
        <input
          type="text"
          placeholder="Search courses..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          className="w-full px-5 py-3 border border-gray-300 rounded-2xl shadow focus:ring-2 focus:ring-indigo-400 transition"
        />
      </div>

      {/* Courses */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-8">
        {filtered.map((course) => (
          <div
            key={course.id}
            className="backdrop-blur-xl bg-white/70 border border-white/40 shadow-xl hover:shadow-2xl transition p-6 rounded-3xl"
          >
            <h2 className="text-xl font-bold mb-2 text-gray-800">
              {course.name}
            </h2>
            <p className="text-gray-600 mb-2">{course.description}</p>
            <p className="text-gray-500 mb-4">
              <strong>Instructor:</strong> {course.instructor}
            </p>

            <button className="bg-indigo-600 hover:bg-indigo-700 text-white px-4 py-2 rounded-xl w-full shadow">
              Enroll Now
            </button>
          </div>
        ))}
      </div>

      {/* Footer */}
      <p className="mt-16 text-center text-gray-600 text-sm">
        © {new Date().getFullYear()} LMS – Explore & Learn
      </p>
    </div>
  );
};

export default ExploreCoursesPage;
