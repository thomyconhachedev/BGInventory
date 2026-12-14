import api from './client';

/**
 * Normaliza las respuestas HATEOAS de Spring:
 *  - Colección: { content: [...], _links } -> [...]
 *  - Lista plana: [...]                     -> [...]
 *  - Objeto: { ...campos, _links }          -> { ...campos }
 */
export const unwrap = (data) => {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.content)) return data.content;
  // Spring HATEOAS: { _embedded: { <nombreLista>: [...] }, _links }
  if (data && data._embedded && typeof data._embedded === 'object') {
    const lista = Object.values(data._embedded).find(Array.isArray);
    return lista || [];
  }
  if (data && typeof data === 'object') {
    const { _links, ...rest } = data;
    return rest;
  }
  return data;
};

/**
 * Productos (MS-PRODUCTOS - /api/v1/productos)
 */
export const productosService = {
  list: async () => {
    const { data } = await api.get('/productos/obtenerProductos');
    return unwrap(data);
  },

  getById: async (id) => {
    const { data } = await api.get(`/productos/buscarId/${id}`);
    return unwrap(data);
  },

  search: async (nombre) => {
    const { data } = await api.get('/productos/buscar', { params: { nombre } });
    return unwrap(data);
  },

  // ProductoRequestDTO: { nombre, descripcion, precio, stock, categoriaId, proveedorId }
  create: async (payload) => {
    const { data } = await api.post('/productos/crear', payload);
    return unwrap(data);
  },

  update: async (id, payload) => {
    const { data } = await api.put(`/productos/actualizar/${id}`, payload);
    return unwrap(data);
  },

  remove: async (id) => {
    await api.delete(`/productos/eliminarProducto/${id}`);
  },
};

export default productosService;
