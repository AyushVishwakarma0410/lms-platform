export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: { extend: {
    fontFamily: { sans: ["Instrument Sans", "system-ui", "sans-serif"], display: ["Fraunces", "Georgia", "serif"] },
    colors: {
      teal: { 50: "#eeecff", 700: "#4034b0", 800: "#2f2689" },
      ink: "#17143a", sun: "#ffc53d", paper: "#faf7f0",
    },
  } },
  plugins: [],
};
