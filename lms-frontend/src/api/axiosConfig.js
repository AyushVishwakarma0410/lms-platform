import axios from 'axios';

// 1. Create the Axios instance
const api = axios.create({
  /**
   * IMPORTANT: We set the baseURL to '/api'.
   * This ensures the request goes to: http://localhost:5173/api/...
   * The Vite proxy (which we set up in vite.config.js) will catch '/api'
   * and forward it to http://localhost:8080/api/...
   */
  baseURL: '/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// 2. Add the JWT Interceptor
// This runs before every request to dynamically insert the Authorization header.
api.interceptors.request.use(
  (config) => {
    // Get the token from where it was stored after successful login.
    // Ensure the key 'jwtToken' matches what you use in your login logic!
    const token = localStorage.getItem('jwtToken');

    // Attach the Bearer token if it exists
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 3. Optional: Response interceptor for handling global errors (like 401)
api.interceptors.response.use(
  (response) => {
    return response;
  },
  (error) => {
    // If the server responds with 401 (Unauthorized), the token might be bad/expired.
    if (error.response && error.response.status === 401) {
      console.warn('Authentication failed (401). Token might be expired.');
      // You would typically add logout logic here
      // localStorage.removeItem('jwtToken');
      // window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);


// 4. Export the configured instance
export default api;