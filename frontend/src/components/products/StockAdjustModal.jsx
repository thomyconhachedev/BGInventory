import { useEffect, useState } from 'react';
import Modal from '../ui/Modal';
import Icon from '../ui/Icon';
import Spinner from '../ui/Spinner';
import { stockService } from '../../api/inventario.service';
import { formatNumber } from '../../utils/format';

/**
 * Gestión rápida de stock:
 *  - Pestaña "Producto": actualiza el stock total del producto (PUT /productos/actualizar/{id}).
 *  - Pestaña "Por bodega": ajuste con delta +/- vía PATCH /stock/ajustar (idProd, idBod, delta).
 */
export default function StockAdjustModal({
  open,
  onClose,
  product,
  bodegas = [],
  onProductUpdated,
}) {
  const [tab, setTab] = useState('producto');
  const [newQty, setNewQty] = useState(0);
  const [bodegaId, setBodegaId] = useState('');
  const [bodegaStock, setBodegaStock] = useState(null);
  const [loadingBodega, setLoadingBodega] = useState(false);
  const [delta, setDelta] = useState(1);
  const [saving, setSaving] = useState(false);

  // Al abrir / cambiar de producto: valores por defecto
  useEffect(() => {
    if (!open || !product) return;
    setTab('producto');
    setNewQty(Number(product.stock) || 0);
    setDelta(1);
    setBodegaId(bodegas[0] ? String(bodegas[0].idBod) : '');
  }, [open, product, bodegas]);

  // Consulta el stock del producto en la bodega seleccionada
  useEffect(() => {
    if (!open || !product || !bodegaId) {
      setBodegaStock(null);
      return;
    }
    let cancelled = false;
    setLoadingBodega(true);
    stockService
      .getByProductoYBodega(product.id, bodegaId)
      .then((data) => !cancelled && setBodegaStock(Number(data?.cantidad) || 0))
      .catch(() => !cancelled && setBodegaStock(0))
      .finally(() => !cancelled && setLoadingBodega(false));
    return () => {
      cancelled = true;
    };
  }, [open, product, bodegaId]);

  if (!product) return null;

  const applyProductQty = async () => {
    setSaving(true);
    try {
      await onProductUpdated({
        nombre: product.nombre,
        descripcion: product.descripcion || null,
        precio: Number(product.precio),
        stock: Number(newQty),
        categoriaId: Number(product.categoriaId),
        proveedorId: Number(product.proveedorId),
        ...(product.codigo ? { codigo: product.codigo } : {}),
      });
      onClose();
    } finally {
      setSaving(false);
    }
  };

  const applyBodegaDelta = async () => {
    if (!bodegaId) return;
    const d = Number(delta);
    if (!d) return;

    setSaving(true);
    try {
      const idBod = Number(bodegaId);
      try {
        await stockService.ajustar({ idProd: product.id, idBod, delta: d });
      } catch (err) {
        // Sin registro previo en esa bodega: se crea con la cantidad resultante
        const status = err.response?.status;
        const base = Number(bodegaStock) || 0;
        if (status === 404 && base + d > 0) {
          await stockService.create({ cantidad: base + d, idProd: product.id, idBod });
        } else {
          throw err;
        }
      }
      // Refrescar cantidad de la bodega
      const data = await stockService.getByProductoYBodega(product.id, idBod);
      setBodegaStock(Number(data?.cantidad) || 0);
      onProductUpdated?.();
      onClose();
    } finally {
      setSaving(false);
    }
  };

  const preview = (Number(bodegaStock) || 0) + Number(delta || 0);

  return (
    <Modal
      open={open}
      onClose={onClose}
      title="Gestión de stock"
      subtitle={`Producto: ${product.nombre}`}
      size="sm"
    >
      {/* Tabs */}
      <div className="mb-5 flex rounded-lg border border-edge bg-surface p-1">
        {[
          { key: 'producto', label: 'Stock del producto' },
          { key: 'bodega', label: 'Por bodega' },
        ].map((t) => (
          <button
            key={t.key}
            onClick={() => setTab(t.key)}
            className={`flex-1 rounded-md px-3 py-2 text-xs font-semibold transition ${
              tab === t.key
                ? 'bg-primary-600 text-white shadow-lg shadow-primary-600/30'
                : 'text-muted hover:text-white'
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'producto' ? (
        <div className="space-y-4">
          <div className="rounded-lg border border-edge bg-surface p-4 text-center">
            <p className="text-xs uppercase tracking-wider text-muted">Stock actual</p>
            <p className="mt-1 text-3xl font-extrabold text-white">{formatNumber(product.stock)}</p>
            <p className="mt-1 text-xs text-muted">unidades en inventario</p>
          </div>

          <div>
            <label className="label-field" htmlFor="new-qty">
              Nueva cantidad
            </label>
            <input
              id="new-qty"
              type="number"
              min="0"
              step="1"
              value={newQty}
              onChange={(e) => setNewQty(e.target.value)}
              className="input-field text-center text-lg font-bold"
            />
          </div>

          <div className="flex justify-center gap-2">
            {[-10, -5, -1, 1, 5, 10].map((step) => (
              <button
                key={step}
                type="button"
                onClick={() =>
                  setNewQty((q) => Math.max(0, (Number(q) || 0) + step))
                }
                className={`rounded-lg border px-2.5 py-1.5 text-xs font-bold transition ${
                  step > 0
                    ? 'border-emerald-500/40 bg-emerald-500/10 text-emerald-400 hover:bg-emerald-500/20'
                    : 'border-red-500/40 bg-red-500/10 text-red-400 hover:bg-red-500/20'
                }`}
              >
                {step > 0 ? `+${step}` : step}
              </button>
            ))}
          </div>

          <div className="flex justify-end gap-3 border-t border-edge pt-4">
            <button type="button" className="btn-secondary" onClick={onClose} disabled={saving}>
              Cancelar
            </button>
            <button
              type="button"
              className="btn-primary"
              onClick={applyProductQty}
              disabled={saving || Number(newQty) < 0 || !Number.isInteger(Number(newQty))}
            >
              {saving && (
                <span className="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white" />
              )}
              Actualizar stock
            </button>
          </div>
        </div>
      ) : (
        <div className="space-y-4">
          <div>
            <label className="label-field" htmlFor="bodega">
              Bodega
            </label>
            <select
              id="bodega"
              value={bodegaId}
              onChange={(e) => setBodegaId(e.target.value)}
              className="input-field"
            >
              {bodegas.length === 0 && <option value="">Sin bodegas disponibles</option>}
              {bodegas.map((b) => (
                <option key={b.idBod} value={b.idBod}>
                  {b.nombreBod}
                </option>
              ))}
            </select>
          </div>

          <div className="rounded-lg border border-edge bg-surface p-4">
            {loadingBodega ? (
              <Spinner label="Consultando stock..." className="py-3" />
            ) : (
              <div className="flex items-center justify-between text-sm">
                <span className="text-muted">Stock en bodega</span>
                <span className="text-lg font-bold text-white">
                  {formatNumber(bodegaStock ?? 0)}
                </span>
              </div>
            )}
            <div className="mt-2 flex items-center justify-between border-t border-edge pt-2 text-sm">
              <span className="text-muted">Nuevo total</span>
              <span
                className={`font-bold ${
                  preview < 0 ? 'text-red-400' : 'text-primary-300'
                }`}
              >
                {formatNumber(preview)}
              </span>
            </div>
          </div>

          <div>
            <label className="label-field" htmlFor="delta">
              Ajuste (delta)
            </label>
            <input
              id="delta"
              type="number"
              step="1"
              value={delta}
              onChange={(e) => setDelta(e.target.value)}
              className="input-field text-center text-lg font-bold"
            />
            <p className="mt-1.5 text-center text-[10px] text-muted">
              Positivo suma · Negativo resta
            </p>
          </div>

          <div className="flex justify-center gap-2">
            {[-20, -5, -1, 1, 5, 20].map((step) => (
              <button
                key={step}
                type="button"
                onClick={() => setDelta((d) => (Number(d) || 0) + step)}
                className={`rounded-lg border px-2.5 py-1.5 text-xs font-bold transition ${
                  step > 0
                    ? 'border-emerald-500/40 bg-emerald-500/10 text-emerald-400 hover:bg-emerald-500/20'
                    : 'border-red-500/40 bg-red-500/10 text-red-400 hover:bg-red-500/20'
                }`}
              >
                {step > 0 ? `+${step}` : step}
              </button>
            ))}
          </div>

          <div className="flex justify-end gap-3 border-t border-edge pt-4">
            <button type="button" className="btn-secondary" onClick={onClose} disabled={saving}>
              Cancelar
            </button>
            <button
              type="button"
              className="btn-primary"
              onClick={applyBodegaDelta}
              disabled={saving || !bodegaId || !Number(delta) || preview < 0}
            >
              {saving && (
                <span className="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white" />
              )}
              Aplicar ajuste
            </button>
          </div>
        </div>
      )}
    </Modal>
  );
}
