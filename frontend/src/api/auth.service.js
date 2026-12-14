import api from './client';

/**
 * Autenticación (Auth MS - /api/v1/auth)
 * POST /login    -> { token }
 * POST /register -> { token }
 * GET  /me       -> datos del usuario autenticado (requiere Bearer)
 */
export const authService = {
  login: async ({ email, password }) => {
    const { data } = await api.post('/auth/login', { email, password });
    return data; // { token }
  },

  register: async ({ nombre, apellido, username, email, password }) => {
    const { data } = await api.post('/auth/register', {
      nombre,
      apellido,
      username,
      email,
      password,
    });
    return data; // { token }
  },

  me: async () => {
    const { data } = await api.get('/auth/me');
    return data; // { id, nombre, apellido, username, email, rolUsuario }
  },
};

export default authService;
