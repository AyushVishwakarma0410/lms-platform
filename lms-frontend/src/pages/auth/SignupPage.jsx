import React, { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import api from "../../api/axiosConfig";

const SignupPage = () => {
  const navigate = useNavigate();

  // -------------------------
  // REQUIRED missing state
  // -------------------------
  const [formData, setFormData] = useState({
    name: "",
    email: "",
    password: "",
    role: "STUDENT",
  });

  const [loading, setLoading] = useState(false);

  // Message system
  const [message, setMessage] = useState("");
  const [messageType, setMessageType] = useState("");

  // Password-specific error
  const [passwordError, setPasswordError] = useState("");

  // -------------------------
  // Handle Input Change
  // -------------------------
  const handleChange = (e) => {
    const { name, value } = e.target;

    setMessage("");
    setMessageType("");

    if (name === "password") setPasswordError("");

    setFormData({
      ...formData,
      [name]: value,
    });
  };

  // -------------------------
  // Handle Form Submit
  // -------------------------
  const handleSubmit = async (e) => {
    e.preventDefault();

    setMessage("");
    setPasswordError("");

    // Frontend validation
    if (formData.password.length < 6) {
      setPasswordError("Password must be at least 6 characters long.");
      setMessageType("error");
      setMessage("Please correct the password field error.");
      return;
    }

    setLoading(true);

    try {
      const response = await api.post("/auth/signup", formData);
      const user = response.data;

      const successMsg = `Success! Account created for ${user.email}. Redirecting to login...`;

      setMessage(successMsg);
      setMessageType("success");

      localStorage.setItem("user", JSON.stringify(user));

      setTimeout(() => navigate("/login"), 1500);
    } catch (error) {
      console.error("Signup Error:", error);

      const errorMsg =
        error.response?.data?.message ||
        error.response?.data ||
        "Signup failed! Please check your input and try again.";

      setMessage(errorMsg);
      setMessageType("error");
    } finally {
      setLoading(false);
    }
  };

  // -------------------------
  // Component UI
  // -------------------------
  return (
    <div className="flex items-center justify-center min-h-screen bg-gradient-to-br from-indigo-800 to-purple-900">
      <div className="bg-white p-8 rounded-2xl shadow-2xl w-96">
        <h2 className="text-3xl font-bold text-center text-gray-800 mb-6">
          Create Account
        </h2>

        {/* Message box */}
        {message && (
          <div
            className={`mb-4 p-3 text-center rounded-lg font-medium ${
              messageType === "error"
                ? "bg-red-100 text-red-600"
                : "bg-green-100 text-green-700"
            }`}
          >
            {message}
          </div>
        )}

        {/* Signup Form */}
        <form onSubmit={handleSubmit} className="space-y-4">
          {/* NAME */}
          <div>
            <label className="block text-gray-700 font-medium mb-1">Name</label>
            <input
              type="text"
              name="name"
              value={formData.name}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg"
              required
            />
          </div>

          {/* EMAIL */}
          <div>
            <label className="block text-gray-700 font-medium mb-1">Email</label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg"
              required
            />
          </div>

          {/* PASSWORD */}
          <div>
            <label className="block text-gray-700 font-medium mb-1">
              Password
            </label>
            <input
              type="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              className={`w-full px-3 py-2 border rounded-lg focus:ring-indigo-500 focus:border-indigo-500 ${
                passwordError ? "border-red-500" : "border-gray-300"
              }`}
              required
            />
            {passwordError && (
              <p className="text-red-500 text-sm mt-1">{passwordError}</p>
            )}
          </div>

          {/* ROLE */}
          <div>
            <label className="block text-gray-700 font-medium mb-1">Role</label>
            <select
              name="role"
              value={formData.role}
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-lg"
            >
              <option value="STUDENT">Student</option>
              <option value="TUTOR">Tutor</option>
              <option value="ADMIN">Admin</option>
            </select>
          </div>

          {/* SUBMIT BUTTON */}
          <button
            type="submit"
            disabled={loading}
            className={`w-full py-2 font-semibold rounded-lg transition-all ${
              loading ? "bg-gray-400" : "bg-indigo-600 text-white hover:bg-indigo-700"
            }`}
          >
            {loading ? "Creating Account..." : "Sign Up"}
          </button>
        </form>

        {/* Switch to login */}
        <p className="text-center mt-4 text-gray-600">
          Already have an account?{" "}
          <Link to="/login" className="text-indigo-600 font-medium hover:underline">
            Login here
          </Link>
        </p>
      </div>
    </div>
  );
};

export default SignupPage;
