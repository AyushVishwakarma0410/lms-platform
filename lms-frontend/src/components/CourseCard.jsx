import { Link } from "react-router-dom";
import Cover from "./Cover";

export default function CourseCard({ course, tag }) {
  return (
    <Link to={`/courses/${course.id}`} className="card lift block">
      <Cover course={course} />
      <div className="p-5">
        {tag && <span className="rounded-full bg-sun px-3 py-1 text-xs font-semibold">{tag}</span>}
        <h2 className="mt-2 text-xl font-semibold">{course.title}</h2>
        <p className="line-clamp-2 text-sm text-ink/70">{course.description}</p>
        <p className="mt-3 text-sm font-medium text-teal-700">{course.instructor}</p>
      </div>
    </Link>
  );
}
