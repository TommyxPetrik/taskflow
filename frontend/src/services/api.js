import axios from "axios";

const backendUrl = import.meta.env.VITE_BACKEND_URL?.replace(/\/+$/, "") || "";

const api = axios.create({
  baseURL: backendUrl ? `${backendUrl}/api` : "/api",
  headers: {
    "Content-Type": "application/json",
  },
});
let unauthorizedHandler = null;

export const setUnauthorizedHandler = (handler) => {
  unauthorizedHandler = handler;
};

api.interceptors.request.use((config) => {
  if (config.url === "/auth/login" || config.url === "/auth/register") {
    config.headers.delete("Authorization");
    return config;
  }

  const token = sessionStorage.getItem("accessToken");

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

api.interceptors.response.use(
  (response) => response,

  (error) => {
    const token = sessionStorage.getItem("accessToken");

    const sentToken = error.config?.headers?.Authorization;

    if (
      error.response?.status === 401 &&
      token &&
      sentToken === `Bearer ${token}`
    ) {
      unauthorizedHandler?.();
    }

    return Promise.reject(error);
  },
);

export default api;
