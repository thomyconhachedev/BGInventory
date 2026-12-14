import api from './client';
import { unwrap } from './productos.service';

/** Categorías (MS-CATEGORIAS - /api/v1/categorias) */
export const categoriasService = {
  list: async () => {
    const { data } = await api.get('/categorias/obtenerCategorias');
    return unwrap(data);
  },
};

/** Proveedores (MS-PROVEEDORES - /api/v1/proveedores) */
export const proveedoresService = {
  list: async () => {
    const { data } = await api.get('/proveedores/obtenerProveedores');
    return unwrap(data);
  },
};

/** Bodegas (/api/v1/bodegas) */
export const bodegasService = {
  listActive: async () => {
    const { data } = await api.get('/bodegas/allBodegasActivas');
    return unwrap(data);
  },
};

/**
 * Stock por bodega (/api/v1/stock)
 * - Ajuste: PATCH /ajustar { idProd, idBod, delta } (delta +/-)
 */
export const stockService = {
  getByProductoYBodega: async (idProd, idBod) => {
    const { data } = await api.get(`/stock/idBodega/${idBod}/idProducto/${idProd}`);
    return data; // { id, cantidad, idProd, idBod, activo }
  },

  ajustar: async ({ idProd, idBod, delta }) => {
    const { data } = await api.patch('/stock/ajustar', { idProd, idBod, delta });
    return data;
  },

  create: async ({ cantidad, idProd, idBod }) => {
    const { data } = await api.post('/stock/create', { cantidad, idProd, idBod });
    return data;
  },
};

export default { categoriasService, proveedoresService, bodegasService, stockService };
