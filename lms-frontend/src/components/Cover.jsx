// A generated book-style cover: the same course always gets the same art
const palettes = [["#4034b0", "#ffc53d", "#ff7a59"], ["#0f766e", "#fde68a", "#17143a"], ["#be3455", "#ffd9c7", "#4034b0"], ["#17143a", "#7dd3c0", "#ffc53d"], ["#d97706", "#fff3d6", "#7c2d5e"]];

export default function Cover({ course, className = "h-36" }) {
  const n = course.id;
  const [bg, a, b] = palettes[n % palettes.length];
  return (
    <svg viewBox="0 0 320 144" preserveAspectRatio="xMidYMid slice" className={`w-full ${className}`} aria-hidden="true">
      <rect width="320" height="144" fill={bg} />
      <circle cx={210 + ((n * 37) % 80)} cy={(n * 53) % 100} r="62" fill={a} />
      <path d={`M0 144 Q ${60 + ((n * 29) % 120)} ${30 + ((n * 17) % 60)} 320 144 Z`} fill={b} opacity=".9" />
      <rect x="18" width="3" height="144" fill="#fff" opacity=".35" />
      <text x="34" y="92" fontSize="68" fontWeight="800" fill="#fff" fontFamily="Fraunces, Georgia, serif">{course.title.slice(0, 2)}</text>
    </svg>
  );
}
