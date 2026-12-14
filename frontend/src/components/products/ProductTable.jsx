import Icon from '../ui/Icon';
import {
  MIN_STOCK,
  STOCK_BADGES,
  STOCK_LABELS,
  displaySku,
  formatCurrency,
  formatNumber,
  getStockState,
} from '../../utils/format';

/**
 * Tabla interactiva de productos con estados hover y acciones rápidas
 * (editar, ajustar stock, +/- directo, eliminar).
 */
export default function ProductTable({
  products,
  loading,
  onEdit,
  onDelete,
  onAdjust,
  onQuickStock,
}) {
  if (loading) {
    return (
      <div className="flex flex-col items-center gap-3 py-20">
        <span className="h-9 w-9 animate-spin rounded-full border-[3px] border-primary-500/25 border-t-primary-400" />
        <p className="text-sm text-muted">Cargando productos...</p>
      </div>
    );
  }

  if (products.length === 0) {
    return (
      <div className="flex flex-col items-center gap-3 px-6 py-20 text-center">
        <div className="flex h-14 w-14 items-center justify-center rounded-full bg-primary-500/10 text-primary-300">
          <Icon name="inbox" className="h-7 w-7" />
        </div>
        <p className="font-semibold text-gray-300">No se encontraron productos</p>
        <p className="max-w-sm text-sm text-muted">
          Ajusta la búsqueda o los filtros, o agrega un nuevo producto al inventario.
        </p>
      </div>
    );
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[900px] text-left text-sm">
        <thead>
          <tr className="border-b border-edge text-[11px] uppercase tracking-wider text-muted">
            <th className="px-4 py-3 font-semibold">Código / SKU</th>
            <th className="px-4 py-3 font-semibold">Producto</th>
            <th className="px-4 py-3 font-semibold">Categoría</th>
            <th className="px-4 py-3 text-right font-semibold">Precio</th>
            <th className="px-4 py-3 text-center font-semibold">Stock</th>
            <th className="px-4 py-3 text-center font-semibold">Estado</th>
            <th className="px-4 py-3 text-right font-semibold">Acciones</th>
          </tr>
        </thead>
        <tbody className="divide-y divide-edge/70">
          {products.map((p) => {
            const stockState = getStockState(p.stock, MIN_STOCK);
            const active = p.activo !== false;

            return (
              <tr
                key={p.id}
                className={`group transition-colors hover:bg-card-hover ${
                  active ? '' : 'opacity-50'
                }`}
              >
                <td className="px-4 py-3">
                  <span className="rounded-md bg-surface px-2 py-1 font-mono text-xs text-primary-300 ring-1 ring-edge">
                    {displaySku(p)}
                  </span>
                </td>

                <td className="px-4 py-3">
                  <p className="font-semibold text-white">{p.nombre}</p>
                  {p.descripcion && (
                    <p className="mt-0.5 max-w-[260px] truncate text-xs text-muted">
                      {p.descripcion}
                    </p>
                  )}
                </td>

                <td className="px-4 py-3">
                  <span className="inline-flex items-center gap-1.5 rounded-full bg-surface px-2.5 py-1 text-xs text-gray-300 ring-1 ring-edge">
                    <Icon name="layers" className="h-3 w-3 text-primary-400" />
                    {p.categoriaNombre || '—'}
                  </span>
                </td>

                <td className="px-4 py-3 text-right font-semibold text-gray-200">
                  {formatCurrency(p.precio)}
                </td>

                <td className="px-4 py-3">
                  <div className="flex items-center justify-center gap-1.5">
                    {/* Ajuste rápido: restar 1 */}
                    <button
                      className="icon-btn h-7 w-7 text-red-400 hover:bg-red-500/15"
                      title="Restar 1 unidad"
                      onClick={() => onQuickStock(p, -1)}
                      disabled={Number(p.stock) <= 0}
                    >
                      <Icon name="minus" className="h-3.5 w-3.5" strokeWidth={2.5} />
                    </button>

                    <span
                      className={`min-w-[3rem] rounded-md px-2 py-1 text-center text-xs font-bold ring-1 ${STOCK_BADGES[stockState]}`}
                      title={STOCK_LABELS[stockState]}
                    >
                      {formatNumber(p.stock)}
                    </span>

                    {/* Ajuste rápido: sumar 1 */}
                    <button
                      className="icon-btn h-7 w-7 text-emerald-400 hover:bg-emerald-500/15"
                      title="Sumar 1 unidad"
                      onClick={() => onQuickStock(p, 1)}
                    >
                      <Icon name="plus" className="h-3.5 w-3.5" strokeWidth={2.5} />
                    </button>
                  </div>
                </td>

                <td className="px-4 py-3 text-center">
                  <span
                    className={`inline-flex items-center gap-1.5 rounded-full px-2.5 py-1 text-[11px] font-semibold ring-1 ${
                      active
                        ? 'bg-emerald-500/10 text-emerald-400 ring-emerald-500/30'
                        : 'bg-gray-500/10 text-gray-400 ring-gray-500/30'
                    }`}
                  >
                    <span
                      className={`h-1.5 w-1.5 rounded-full ${active ? 'bg-emerald-400' : 'bg-gray-500'}`}
                    />
                    {active ? 'Activo' : 'Inactivo'}
                  </span>
                </td>

                <td className="px-4 py-3">
                  <div className="flex items-center justify-end gap-1 opacity-70 transition group-hover:opacity-100">
                    <button
                      className="icon-btn"
                      title="Gestionar stock"
                      onClick={() => onAdjust(p)}
                    >
                      <Icon name="sliders" className="h-4 w-4" />
                    </button>
                    <button className="icon-btn" title="Editar" onClick={() => onEdit(p)}>
                      <Icon name="pencil" className="h-4 w-4" />
                    </button>
                    <button
                      className="icon-btn text-gray-400 hover:bg-red-500/15 hover:text-red-400"
                      title="Eliminar"
                      onClick={() => onDelete(p)}
                    >
                      <Icon name="trash" className="h-4 w-4" />
                    </button>
                  </div>
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
}
