import axios from 'axios';

export const TOKEN_KEY = 'bg_inventory_token';

export const getToken = () => localStorage.getItem(TOKEN_KEY);
export const setToken = (token) => localStorage.setItem(TOKEN_KEY, token);
export const clearToken = () => localStorage.removeItem(TOKEN_KEY);

/**
 * Cliente HTTP centralizado.
 * - Adjunta `Authorization: Bearer <token>` en cada petición.
 * - Maneja errores globales 401/403 (limpia sesión y notifica para redirigir a /login).
 * - Normaliza los mensajes de error del backend ({ status, mensaje, path, timestamp }).
 */
const api = axios.create({
  // El gateway rutea /api/v1/** (ej: /api/v1/auth/login)
  baseURL: import.meta.env.VITE_API_URL || '/api/v1',
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// ---------------------------------------------------------------- request
api.interceptors.request.use(
  (config) => {
    const token = getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Handler global de sesión inválida (lo registra el AuthProvider)
let onUnauthorized = null;
export const setUnauthorizedHandler = (handler) => {
  onUnauthorized = handler;
};

const isAuthEndpoint = (url = '') =>
  url.includes('/auth/login') || url.includes('/auth/register');

const extractMessage = (error) => {
  const status = error.response?.status;
  const data = error.response?.data;
  const backendMsg = data?.mensaje || data?.message || data?.error;

  if (backendMsg) return backendMsg;
  if (error.code === 'ERR_NETWORK' || !error.response)
    return 'No se pudo conectar con el servidor. Verifica que el backend esté activo.';
  if (status === 401) return 'Sesión inválida o expirada, inicia sesión nuevamente.';
  if (status === 403) return 'No tienes permisos para realizar esta acción.';
  if (status === 404) return 'Recurso no encontrado.';
  if (status === 409) return 'El registro ya existe.';
  if (status >= 500) return 'Error interno del servidor, intenta más tarde.';
  return 'Ocurrió un error inesperado.';
};

// ------------------------------------------------------------- response
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    error.friendlyMessage = extractMessage(error);

    // 401/403 en rutas protegidas -> cerrar sesión en cliente y redirigir a Login
    if ((status === 401 || status === 403) && !isAuthEndpoint(error.config?.url)) {
      clearToken();
      onUnauthorized?.();
    }

    return Promise.reject(error);
  }
);

export default api;
