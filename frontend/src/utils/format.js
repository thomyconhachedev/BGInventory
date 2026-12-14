/** Formateadores compartidos */

const clp = new Intl.NumberFormat('es-CL', {
  style: 'currency',
  currency: 'CLP',
  maximumFractionDigits: 0,
});

export const formatCurrency = (value) => clp.format(Number(value) || 0);

export const formatNumber = (value) =>
  new Intl.NumberFormat('es-CL').format(Number(value) || 0);

export const formatDate = (iso) => {
  if (!iso) return '—';
  try {
    return new Date(iso).toLocaleDateString('es-CL', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    });
  } catch {
    return iso;
  }
};

/** SKU visible: usa `codigo` si el backend lo devuelve, si no deriva de id */
export const displaySku = (product) =>
  product?.codigo || `SKU-${String(product?.id ?? 0).padStart(4, '0')}`;

/** Estados de stock para badges */
export const getStockState = (stock, min = 10) => {
  const value = Number(stock) || 0;
  if (value <= 0) return 'agotado';
  if (value <= min) return 'bajo';
  return 'disponible';
};

export const STOCK_BADGES = {
  agotado: 'bg-red-500/10 text-red-400 ring-red-500/30',
  bajo: 'bg-amber-500/10 text-amber-400 ring-amber-500/30',
  disponible: 'bg-emerald-500/10 text-emerald-400 ring-emerald-500/30',
};

export const STOCK_LABELS = {
  agotado: 'Agotado',
  bajo: 'Stock bajo',
  disponible: 'Disponible',
};

export const MIN_STOCK = 10;
