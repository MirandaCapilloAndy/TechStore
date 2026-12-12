import {
  createContext,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from "react";
import {
  api,
  errorMessage,
  setToken,
  UNAUTHORIZED_EVENT,
} from "../data/api";

export type Role = "CLIENT" | "ADMIN";

export type User = {
  id: string;
  name: string;
  lastName: string;
  email: string;
  phone: string;
  company: string;
  role: Role;
};

export type RegisterData = {
  name: string;
  lastName: string;
  email: string;
  phone: string;
  company: string;
  password: string;
};

type AuthContextType = {
  user: User | null;
  /** Devuelve un mensaje de error, o null si todo salió bien. */
  login: (email: string, password: string) => Promise<string | null>;
  register: (data: RegisterData) => Promise<string | null>;
  logout: () => void;
};

type AuthResponse = {
  token: string;
  user: Omit<User, "id"> & { id: number };
};

const SESSION = "techstore-session-v1";

const AuthContext = createContext<AuthContextType | null>(null);

function getSession(): User | null {
  try {
    return JSON.parse(
      sessionStorage.getItem(SESSION) || "null"
    ) as User | null;
  } catch {
    return null;
  }
}

export function AuthProvider({
  children,
}: {
  children: ReactNode;
}) {
  const [user, setUser] = useState<User | null>(getSession);

  function startSession(response: AuthResponse) {
    const safe: User = { ...response.user, id: String(response.user.id) };

    setToken(response.token);
    sessionStorage.setItem(SESSION, JSON.stringify(safe));
    setUser(safe);
  }

  function logout() {
    setToken(null);
    sessionStorage.removeItem(SESSION);
    setUser(null);
  }

  /* Si el servidor responde 401 (token vencido), se cierra la sesión */
  useEffect(() => {
    window.addEventListener(UNAUTHORIZED_EVENT, logout);
    return () => window.removeEventListener(UNAUTHORIZED_EVENT, logout);
  }, []);

  async function login(email: string, password: string) {
    try {
      startSession(
        await api<AuthResponse>("POST", "/api/auth/login", {
          email: email.trim(),
          password,
        })
      );
      return null;
    } catch (e) {
      return errorMessage(e);
    }
  }

  async function register(data: RegisterData) {
    try {
      startSession(
        await api<AuthResponse>("POST", "/api/auth/register", {
          ...data,
          email: data.email.trim().toLowerCase(),
        })
      );
      return null;
    } catch (e) {
      return errorMessage(e);
    }
  }

  return (
    <AuthContext.Provider
      value={{ user, login, register, logout }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("AuthProvider faltante");
  }

  return context;
}
