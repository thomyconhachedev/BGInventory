import Icon from './Icon';

/** Paginación de tabla con números de página. */
export default function Pagination({
  page,
  pageSize,
  totalItems,
  onPageChange,
  onPageSizeChange,
  pageSizes = [5, 10, 25, 50],
}) {
  const totalPages = Math.max(1, Math.ceil(totalItems / pageSize));
  const start = totalItems === 0 ? 0 : (page - 1) * pageSize + 1;
  const end = Math.min(page * pageSize, totalItems);

  // Ventana compacta: 1 ... p-1 p p+1 ... N
  const pages = [];
  const radius = 1;
  for (let i = 1; i <= totalPages; i++) {
    if (i === 1 || i === totalPages || Math.abs(i - page) <= radius) {
      pages.push(i);
    } else if (pages[pages.length - 1] !== '…') {
      pages.push('…');
    }
  }

  if (totalItems === 0) return null;

  return (
    <div className="flex flex-col items-center justify-between gap-3 border-t border-edge px-4 py-3 sm:flex-row">
      <div className="flex items-center gap-3 text-xs text-muted">
        <span>
          Mostrando <span className="font-semibold text-gray-300">{start}</span>–
          <span className="font-semibold text-gray-300">{end}</span> de{' '}
          <span className="font-semibold text-gray-300">{totalItems}</span>
        </span>
        {onPageSizeChange && (
          <label className="flex items-center gap-1.5">
            por página
            <select
              value={pageSize}
              onChange={(e) => onPageSizeChange(Number(e.target.value))}
              className="rounded-md border border-edge bg-surface px-2 py-1 text-xs text-gray-200 outline-none focus:border-primary-500"
            >
              {pageSizes.map((s) => (
                <option key={s} value={s}>
                  {s}
                </option>
              ))}
            </select>
          </label>
        )}
      </div>

      <div className="flex items-center gap-1">
        <button
          className="icon-btn"
          disabled={page <= 1}
          onClick={() => onPageChange(page - 1)}
          aria-label="Página anterior"
        >
          <Icon name="chevronLeft" className="h-4 w-4" />
        </button>

        {pages.map((p, idx) =>
          p === '…' ? (
            <span key={`gap-${idx}`} className="px-1 text-xs text-muted">
              …
            </span>
          ) : (
            <button
              key={p}
              onClick={() => onPageChange(p)}
              className={`h-8 min-w-8 rounded-lg px-2 text-xs font-semibold transition ${
                p === page
                  ? 'bg-primary-600 text-white shadow-lg shadow-primary-600/30'
                  : 'text-gray-400 hover:bg-card-hover hover:text-white'
              }`}
            >
              {p}
            </button>
          )
        )}

        <button
          className="icon-btn"
          disabled={page >= totalPages}
          onClick={() => onPageChange(page + 1)}
          aria-label="Página siguiente"
        >
          <Icon name="chevronRight" className="h-4 w-4" />
        </button>
      </div>
    </div>
  );
}
