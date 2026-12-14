import { useCallback, useEffect, useMemo, useState } from 'react';
import productosService from '../api/productos.service';
import {
  bodegasService,
  categoriasService,
  proveedoresService,
} from '../api/inventario.service';
import ProductTable from '../components/products/ProductTable';
import ProductFormModal from '../components/products/ProductFormModal';
import StockAdjustModal from '../components/products/StockAdjustModal';
import ConfirmDialog from '../components/ui/ConfirmDialog';
import Pagination from '../components/ui/Pagination';
import StatCard from '../components/ui/StatCard';
import Icon from '../components/ui/Icon';
import { useToast } from '../components/ui/ToastProvider';
import { MIN_STOCK, formatCurrency, formatNumber, getStockState } from '../utils/format';

const ALL = 'todos';

export default function Dashboard() {
  const toast = useToast();

  // ---------------------------------------------------------- datos
  const [products, setProducts] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [proveedores, setProveedores] = useState([]);
  const [bodegas, setBodegas] = useState([]);
  const [loading, setLoading] = useState(true);

  // ---------------------------------------------------------- filtros
  const [search, setSearch] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');
  const [categoriaFilter, setCategoriaFilter] = useState(ALL);
  const [stockFilter, setStockFilter] = useState(ALL);
  const [statusFilter, setStatusFilter] = useState('activo');

  // ---------------------------------------------------------- paginación
  const [page, setPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);

  // ---------------------------------------------------------- modales
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [saving, setSaving] = useState(false);
  const [stockTarget, setStockTarget] = useState(null);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  // Búsqueda en tiempo real (debounce 300ms)
  useEffect(() => {
    const t = setTimeout(() => {
      setDebouncedSearch(search.trim().toLowerCase());
      setPage(1);
    }, 300);
    return () => clearTimeout(t);
  }, [search]);

  // ------------------------------------------------------------ carga
  const loadProducts = useCallback(async () => {
    try {
      const data = await productosService.list();
      setProducts(Array.isArray(data) ? data : []);
    } catch (err) {
      toast.error(err.friendlyMessage || 'No se pudieron cargar los productos');
    }
  }, [toast]);

  const loadCatalogs = useCallback(async () => {
    const asArray = (v) => (Array.isArray(v) ? v : []);
    const [cats, provs, bods] = await Promise.allSettled([
      categoriasService.list(),
      proveedoresService.list(),
      bodegasService.listActive(),
    ]);
    if (cats.status === 'fulfilled') setCategorias(asArray(cats.value));
    if (provs.status === 'fulfilled') setProveedores(asArray(provs.value));
    if (bods.status === 'fulfilled') setBodegas(asArray(bods.value));
  }, []);

  const refresh = useCallback(async () => {
    setLoading(true);
    await Promise.all([loadProducts(), loadCatalogs()]);
    setLoading(false);
  }, [loadProducts, loadCatalogs]);

  useEffect(() => {
    refresh();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // ------------------------------------------------------- filtrado
  const filtered = useMemo(() => {
    return products.filter((p) => {
      // Búsqueda por nombre, código/SKU, descripción o id
      if (debouncedSearch) {
        const haystack = [
          p.nombre,
          p.descripcion,
          p.codigo,
          `sku-${p.id}`,
          String(p.id),
        ]
          .filter(Boolean)
          .join(' ')
          .toLowerCase();
        if (!haystack.includes(debouncedSearch)) return false;
      }

      if (categoriaFilter !== ALL && String(p.categoriaId) !== categoriaFilter) return false;

      if (statusFilter !== ALL) {
        const isActive = p.activo !== false;
        if ((statusFilter === 'activo') !== isActive) return false;
      }

      if (stockFilter !== ALL) {
        const state = getStockState(p.stock, MIN_STOCK);
        if (stockFilter !== state) return false;
      }

      return true;
    });
  }, [products, debouncedSearch, categoriaFilter, stockFilter, statusFilter]);

  // Reset de página si los filtros reducen el rango
  useEffect(() => {
    const maxPage = Math.max(1, Math.ceil(filtered.length / pageSize));
    if (page > maxPage) setPage(maxPage);
  }, [filtered.length, pageSize, page]);

  const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));
  const pageItems = filtered.slice((page - 1) * pageSize, page * pageSize);

  // ------------------------------------------------------------ KPIs
  const stats = useMemo(() => {
    const active = products.filter((p) => p.activo !== false);
    const low = active.filter(
      (p) => getStockState(p.stock, MIN_STOCK) === 'bajo'
    ).length;
    const out = active.filter((p) => getStockState(p.stock) === 'agotado').length;
    const value = active.reduce((acc, p) => acc + (Number(p.precio) || 0) * (Number(p.stock) || 0), 0);
    return { total: active.length, low, out, value, cats: categorias.length };
  }, [products, categorias]);

  // ------------------------------------------------------- CRUD
  const openCreate = () => {
    setEditing(null);
    setFormOpen(true);
  };

  const openEdit = (p) => {
    setEditing(p);
    setFormOpen(true);
  };

  const handleSave = async (payload) => {
    setSaving(true);
    try {
      if (editing) {
        await productosService.update(editing.id, payload);
        toast.success('Producto actualizado correctamente');
      } else {
        await productosService.create(payload);
        toast.success('Producto creado correctamente');
      }
      setFormOpen(false);
      await loadProducts();
    } catch (err) {
      toast.error(err.friendlyMessage || 'No se pudo guardar el producto');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await productosService.remove(deleteTarget.id);
      toast.success(`"${deleteTarget.nombre}" eliminado`);
      setDeleteTarget(null);
      await loadProducts();
    } catch (err) {
      toast.error(err.friendlyMessage || 'No se pudo eliminar el producto');
    } finally {
      setDeleting(false);
    }
  };

  // +/- directo desde la tabla (actualiza stock vía PUT)
  const handleQuickStock = async (product, delta) => {
    const current = Number(product.stock) || 0;
    const next = Math.max(0, current + delta);
    if (next === current) return;
    try {
      await productosService.update(product.id, {
        nombre: product.nombre,
        descripcion: product.descripcion || null,
        precio: Number(product.precio),
        stock: next,
        categoriaId: Number(product.categoriaId),
        proveedorId: Number(product.proveedorId),
        ...(product.codigo ? { codigo: product.codigo } : {}),
      });
      setProducts((prev) =>
        prev.map((p) => (p.id === product.id ? { ...p, stock: next } : p))
      );
      toast.success(
        `Stock de "${product.nombre}": ${formatNumber(current)} → ${formatNumber(next)}`
      );
    } catch (err) {
      toast.error(err.friendlyMessage || 'No se pudo actualizar el stock');
    }
  };

  // Callback desde StockAdjustModal
  const handleProductUpdated = async (payload) => {
    if (payload && stockTarget) {
      await productosService.update(stockTarget.id, payload);
      toast.success(`Stock de "${stockTarget.nombre}" actualizado`);
      setStockTarget(null);
      await loadProducts();
    } else {
      await loadProducts();
    }
  };

  const hasFilters =
    debouncedSearch || categoriaFilter !== ALL || stockFilter !== ALL || statusFilter !== 'activo';

  const clearFilters = () => {
    setSearch('');
    setDebouncedSearch('');
    setCategoriaFilter(ALL);
    setStockFilter(ALL);
    setStatusFilter('activo');
    setPage(1);
  };

  const stockSelectClass =
    'w-full rounded-lg border border-edge bg-surface px-3 py-2.5 text-sm text-gray-200 outline-none transition focus:border-primary-500 sm:w-auto';

  return (
    <div className="space-y-6">
      {/* ---------------------------------------------------- KPIs */}
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          label="Productos totales"
          value={formatNumber(stats.total)}
          hint={`${formatNumber(products.length - stats.total)} inactivos`}
          icon="package"
          tone="primary"
        />
        <StatCard
          label="Stock bajo"
          value={formatNumber(stats.low)}
          hint={`${formatNumber(stats.out)} agotados · umbral ≤ ${MIN_STOCK}`}
          icon="alert"
          tone="amber"
        />
        <StatCard
          label="Categorías"
          value={formatNumber(stats.cats)}
          hint="Categorías registradas"
          icon="layers"
          tone="emerald"
        />
        <StatCard
          label="Valor de inventario"
          value={formatCurrency(stats.value)}
          hint="Σ precio × stock"
          icon="trend"
          tone="rose"
        />
      </div>

      {/* ------------------------------------------------- Tabla */}
      <section className="card overflow-hidden">
        {/* Toolbar: búsqueda + filtros + nueva */}
        <div className="flex flex-col gap-3 border-b border-edge p-4 xl:flex-row xl:items-center">
          <div className="relative min-w-0 flex-1">
            <Icon
              name="search"
              className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-muted"
            />
            <input
              type="search"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Buscar por nombre, código/SKU o descripción..."
              className="input-field pl-10"
              aria-label="Buscar productos"
            />
            {search && (
              <button
                onClick={() => setSearch('')}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-muted hover:text-white"
                aria-label="Limpiar búsqueda"
              >
                <Icon name="x" className="h-4 w-4" />
              </button>
            )}
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <select
              value={categoriaFilter}
              onChange={(e) => {
                setCategoriaFilter(e.target.value);
                setPage(1);
              }}
              className={stockSelectClass}
              aria-label="Filtrar por categoría"
            >
              <option value={ALL}>Todas las categorías</option>
              {categorias.map((c) => (
                <option key={c.id} value={String(c.id)}>
                  {c.nombre}
                </option>
              ))}
            </select>

            <select
              value={stockFilter}
              onChange={(e) => {
                setStockFilter(e.target.value);
                setPage(1);
              }}
              className={stockSelectClass}
              aria-label="Filtrar por estado de stock"
            >
              <option value={ALL}>Todo el stock</option>
              <option value="disponible">Disponible</option>
              <option value="bajo">Stock bajo</option>
              <option value="agotado">Agotado</option>
            </select>

            <select
              value={statusFilter}
              onChange={(e) => {
                setStatusFilter(e.target.value);
                setPage(1);
              }}
              className={stockSelectClass}
              aria-label="Filtrar por estado"
            >
              <option value="activo">Activos</option>
              <option value={ALL}>Activos e inactivos</option>
              <option value="inactivo">Inactivos</option>
            </select>

            {hasFilters && (
              <button className="btn-ghost" onClick={clearFilters} title="Limpiar filtros">
                <Icon name="x" className="h-4 w-4" />
                Limpiar
              </button>
            )}

            <button
              className="icon-btn border border-edge"
              onClick={refresh}
              title="Recargar datos"
              aria-label="Recargar"
            >
              <Icon name="refresh" className="h-4 w-4" />
            </button>

            <button className="btn-primary ml-auto" onClick={openCreate}>
              <Icon name="plus" className="h-4 w-4" strokeWidth={2.5} />
              Nuevo producto
            </button>
          </div>
        </div>

        {/* Resultados */}
        <ProductTable
          products={pageItems}
          loading={loading}
          onEdit={openEdit}
          onDelete={setDeleteTarget}
          onAdjust={setStockTarget}
          onQuickStock={handleQuickStock}
        />

        <Pagination
          page={page}
          pageSize={pageSize}
          totalItems={filtered.length}
          onPageChange={setPage}
          onPageSizeChange={(size) => {
            setPageSize(size);
            setPage(1);
          }}
        />
      </section>

      {/* -------------------------------------------------- Modales */}
      <ProductFormModal
        open={formOpen}
        onClose={() => setFormOpen(false)}
        product={editing}
        categorias={categorias}
        proveedores={proveedores}
        onSave={handleSave}
        saving={saving}
      />

      <StockAdjustModal
        open={Boolean(stockTarget)}
        onClose={() => setStockTarget(null)}
        product={stockTarget}
        bodegas={bodegas}
        onProductUpdated={handleProductUpdated}
      />

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        onClose={() => setDeleteTarget(null)}
        onConfirm={handleDelete}
        loading={deleting}
        title="Eliminar producto"
        confirmLabel="Sí, eliminar"
        message={
          <>
            ¿Estás seguro de eliminar{' '}
            <span className="font-semibold text-white">"{deleteTarget?.nombre}"</span>?
            <br />
            <span className="text-xs text-muted">
              Se realiza una baja lógica y no podrás verlo en el inventario.
            </span>
          </>
        }
      />
    </div>
  );
}
