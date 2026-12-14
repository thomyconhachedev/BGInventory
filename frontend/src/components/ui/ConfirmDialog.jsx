import Modal from './Modal';
import Icon from './Icon';

/** Diálogo de confirmación (ej: eliminar producto). */
export default function ConfirmDialog({
  open,
  onClose,
  onConfirm,
  title = 'Confirmar acción',
  message,
  confirmLabel = 'Confirmar',
  cancelLabel = 'Cancelar',
  danger = true,
  loading = false,
}) {
  return (
    <Modal open={open} onClose={onClose} title={title} size="sm">
      <div className="flex items-start gap-4">
        <div
          className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-full ${
            danger ? 'bg-red-500/15 text-red-400' : 'bg-primary-500/15 text-primary-300'
          }`}
        >
          <Icon name={danger ? 'alert' : 'info'} className="h-6 w-6" />
        </div>
        <div className="text-sm text-gray-300">{message}</div>
      </div>

      <div className="mt-6 flex justify-end gap-3">
        <button type="button" className="btn-secondary" onClick={onClose} disabled={loading}>
          {cancelLabel}
        </button>
        <button
          type="button"
          className={danger ? 'btn-danger' : 'btn-primary'}
          onClick={onConfirm}
          disabled={loading}
        >
          {loading && (
            <span className="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white" />
          )}
          {confirmLabel}
        </button>
      </div>
    </Modal>
  );
}
