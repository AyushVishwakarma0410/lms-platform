import { createContext, useContext, useState } from "react";
const Auth = createContext(null);
export const useAuth = () => useContext(Auth);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem("user")));
  const signIn = ({ password, ...safe }) => {
    localStorage.setItem("user", JSON.stringify(safe));
    setUser(safe);
  };
  const signOut = () => { localStorage.removeItem("user"); setUser(null); };
  return <Auth.Provider value={{ user, signIn, signOut }}>{children}</Auth.Provider>;
}
