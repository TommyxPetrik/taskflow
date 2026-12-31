import { useCallback, useEffect, useState } from "react";

import { AuthContext } from "./AuthContext";
import { authService } from "../services/authService";
import { setUnauthorizedHandler } from "../services/api";

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);

  const [loading, setLoading] = useState(true);

  const logout = useCallback(() => {
    sessionStorage.removeItem("accessToken");

    setUser(null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(logout);

    return () => setUnauthorizedHandler(null);
  }, [logout]);

  useEffect(() => {
    let active = true;

    const initializeAuth = async () => {
      const token = sessionStorage.getItem("accessToken");

      try {
        if (token) {
          const currentUser = await authService.getCurrentUser();

          if (active) {
            setUser(currentUser);
          }
        }
      } catch {
        if (active) {
          logout();
        }
      } finally {
        if (active) {
          setLoading(false);
        }
      }
    };

    initializeAuth();

    return () => {
      active = false;
    };
  }, [logout]);

  const login = async (email, password) => {
    const data = await authService.login({
      email,
      password,
    });

    sessionStorage.setItem("accessToken", data.accessToken);

    setUser(data.user);

    return data.user;
  };

  const register = async (data) => {
    return await authService.register(data);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        isAuthenticated: user !== null,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
