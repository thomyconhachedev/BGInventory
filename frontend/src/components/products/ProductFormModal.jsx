import { useEffect, useState } from 'react';
import Modal from '../ui/Modal';
import Icon from '../ui/Icon';

const EMPTY = {
  codigo: '',
  nombre: '',
  descripcion: '',
  precio: '',
  stock: '',
  categoriaId: '',
  proveedorId: '',
};

/**
 * Modal de creación/edición de productos.
 * Payload enviado al backend (ProductoRequestDTO):
 * { nombre, descripcion, precio, stock, categoriaId, proveedorId }
 * `codigo` se envía como extra (el MS actual aún no lo persiste).
 */
export default function ProductFormModal({
  open,
  onClose,
  product,
  categorias = [],
  proveedores = [],
  onSave,
  saving = false,
}) {
  const isEdit = Boolean(product);
  const [form, setForm] = useState(EMPTY);
  const [errors, setErrors] = useState({});

  useEffect(() => {
    if (!open) return;
    setErrors({});
    setForm(
      product
        ? {
            codigo: product.codigo || '',
            nombre: product.nombre || '',
            descripcion: product.descripcion || '',
            precio: product.precio ?? '',
            stock: product.stock ?? 0,
            categoriaId: product.categoriaId ?? '',
            proveedorId: product.proveedorId ?? '',
          }
        : EMPTY
    );
  }, [open, product]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((f) => ({ ...f, [name]: value }));
    setErrors((err) => ({ ...err, [name]: undefined }));
  };

  const validate = () => {
    const errs = {};
    const nombre = form.nombre.trim();

    if (!nombre) errs.nombre = 'El nombre es obligatorio';
    else if (nombre.length < 2) errs.nombre = 'Mínimo 2 caracteres';
    else if (nombre.length > 150) errs.nombre = 'Máximo 150 caracteres';

    if (form.descripcion.length > 255) errs.descripcion = 'Máximo 255 caracteres';

    const precio = Number(form.precio);
    if (form.precio === '' || Number.isNaN(precio)) errs.precio = 'Precio obligatorio';
    else if (precio < 0.01) errs.precio = 'Debe ser mayor a 0';

    const stock = Number(form.stock);
    if (form.stock === '' || !Number.isInteger(stock) || stock < 0)
      errs.stock = 'Stock inválido (entero ≥ 0)';

    if (!form.categoriaId) errs.categoriaId = 'Selecciona una categoría';
    if (!form.proveedorId) errs.proveedorId = 'Selecciona un proveedor';

    setErrors(errs);
    return Object.keys(errs).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;

    const payload = {
      nombre: form.nombre.trim(),
      descripcion: form.descripcion.trim() || null,
      precio: Number(form.precio),
      stock: Number(form.stock),
      categoriaId: Number(form.categoriaId),
      proveedorId: Number(form.proveedorId),
    };
    // Campo extra (futuro soporte de SKU en el backend)
    if (form.codigo.trim()) payload.codigo = form.codigo.trim();

    await onSave(payload);
  };

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={isEdit ? 'Editar producto' : 'Nuevo producto'}
      subtitle={
        isEdit
          ? `Actualiza la información de "${product?.nombre}"`
          : 'Completa los datos para agregar un producto al inventario'
      }
      size="md"
    >
      <form onSubmit={handleSubmit} noValidate className="space-y-4">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div className="sm:col-span-2">
            <label className="label-field" htmlFor="p-nombre">
              Nombre *
            </label>
            <input
              id="p-nombre"
              name="nombre"
              value={form.nombre}
              onChange={handleChange}
              placeholder="Laptop HP ProBook"
              maxLength={150}
              className={`input-field ${errors.nombre ? 'input-error' : ''}`}
            />
            {errors.nombre && <p className="mt-1.5 text-xs text-red-400">{errors.nombre}</p>}
          </div>

          <div>
            <label className="label-field" htmlFor="p-codigo">
              Código / SKU
            </label>
            <input
              id="p-codigo"
              name="codigo"
              value={form.codigo}
              onChange={handleChange}
              placeholder="SKU-0001"
              maxLength={50}
              className="input-field"
            />
            <p className="mt-1 text-[10px] text-muted/80">
              Opcional · si el backend no lo guarda se usará SKU-{'{id}'}
            </p>
          </div>

          <div>
            <label className="label-field" htmlFor="p-precio">
              Precio ($) *
            </label>
            <input
              id="p-precio"
              name="precio"
              type="number"
              min="0.01"
              step="0.01"
              value={form.precio}
              onChange={handleChange}
              placeholder="850000"
              className={`input-field ${errors.precio ? 'input-error' : ''}`}
            />
            {errors.precio && <p className="mt-1.5 text-xs text-red-400">{errors.precio}</p>}
          </div>

          <div>
            <label className="label-field" htmlFor="p-stock">
              {isEdit ? 'Stock actual' : 'Stock inicial'} *
            </label>
            <input
              id="p-stock"
              name="stock"
              type="number"
              min="0"
              step="1"
              value={form.stock}
              onChange={handleChange}
              placeholder="50"
              className={`input-field ${errors.stock ? 'input-error' : ''}`}
            />
            {errors.stock && <p className="mt-1.5 text-xs text-red-400">{errors.stock}</p>}
          </div>

          <div>
            <label className="label-field" htmlFor="p-estado">
              Estado
            </label>
            <input
              id="p-estado"
              readOnly
              value={product ? (product.activo ? 'Activo' : 'Inactivo') : 'Activo (por defecto)'}
              className="input-field cursor-not-allowed opacity-70"
            />
            <p className="mt-1 text-[10px] text-muted/80">
              El estado lo gestiona el backend (baja lógica)
            </p>
          </div>

          <div>
            <label className="label-field" htmlFor="p-categoria">
              Categoría *
            </label>
            <select
              id="p-categoria"
              name="categoriaId"
              value={form.categoriaId}
              onChange={handleChange}
              className={`input-field ${errors.categoriaId ? 'input-error' : ''}`}
            >
              <option value="">Selecciona...</option>
              {categorias.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.ruta || c.nombre}
                </option>
              ))}
            </select>
            {errors.categoriaId && (
              <p className="mt-1.5 text-xs text-red-400">{errors.categoriaId}</p>
            )}
          </div>

          <div>
            <label className="label-field" htmlFor="p-proveedor">
              Proveedor *
            </label>
            <select
              id="p-proveedor"
              name="proveedorId"
              value={form.proveedorId}
              onChange={handleChange}
              className={`input-field ${errors.proveedorId ? 'input-error' : ''}`}
            >
              <option value="">Selecciona...</option>
              {proveedores.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nombre}
                </option>
              ))}
            </select>
            {errors.proveedorId && (
              <p className="mt-1.5 text-xs text-red-400">{errors.proveedorId}</p>
            )}
          </div>

          <div className="sm:col-span-2">
            <label className="label-field" htmlFor="p-descripcion">
              Descripción
            </label>
            <textarea
              id="p-descripcion"
              name="descripcion"
              rows={3}
              maxLength={255}
              value={form.descripcion}
              onChange={handleChange}
              placeholder="Descripción breve del producto..."
              className={`input-field resize-none ${errors.descripcion ? 'input-error' : ''}`}
            />
            <div className="mt-1 flex justify-between text-[10px] text-muted/80">
              <span>{errors.descripcion || ''}</span>
              <span>{form.descripcion.length}/255</span>
            </div>
          </div>
        </div>

        <div className="flex justify-end gap-3 border-t border-edge pt-4">
          <button type="button" className="btn-secondary" onClick={onClose} disabled={saving}>
            Cancelar
          </button>
          <button type="submit" className="btn-primary" disabled={saving}>
            {saving ? (
              <span className="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white" />
            ) : (
              <Icon name="check" className="h-4 w-4" />
            )}
            {isEdit ? 'Guardar cambios' : 'Crear producto'}
          </button>
        </div>
      </form>
    </Modal>
  );
}
