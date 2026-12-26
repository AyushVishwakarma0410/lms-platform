const styles = {
  primary: "bg-teal-700 text-white hover:bg-teal-800",
  quiet: "border border-slate-300 text-slate-700 hover:bg-slate-100",
  danger: "text-red-700 hover:bg-red-50",
};
export const Button = ({ variant = "primary", className = "", ...p }) => (
  <button className={`rounded-md px-4 py-2 text-sm font-medium disabled:opacity-50 ${styles[variant]} ${className}`} {...p} />
);
export const Field = ({ label, children, ...p }) => (
  <label className="block text-sm font-medium text-slate-700">
    {label}
    {children || <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" required {...p} />}
  </label>
);
export const Notice = ({ children, ok }) =>
  children ? <p role="status" className={`mb-4 rounded-md p-3 text-sm ${ok ? "bg-teal-50 text-teal-800" : "bg-red-50 text-red-700"}`}>{children}</p> : null;
