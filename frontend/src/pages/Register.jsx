import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../components/ui/ToastProvider';
import Icon from '../components/ui/Icon';

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const USER_RE = /^[a-zA-Z0-9._-]{3,30}$/;

const INITIAL = {
  nombre: '',
  apellido: '',
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
};

export default function Register() {
  const { register } = useAuth();
  const { success, error } = useToast();
  const navigate = useNavigate();

  const [form, setForm] = useState(INITIAL);
  const [errors, setErrors] = useState({});
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);

  const validate = () => {
    const errs = {};
    if (!form.nombre.trim()) errs.nombre = 'El nombre es obligatorio';
    else if (form.nombre.trim().length < 2) errs.nombre = 'Mínimo 2 caracteres';

    if (!form.apellido.trim()) errs.apellido = 'El apellido es obligatorio';
    else if (form.apellido.trim().length < 2) errs.apellido = 'Mínimo 2 caracteres';

    if (!form.username.trim()) errs.username = 'El usuario es obligatorio';
    else if (!USER_RE.test(form.username)) errs.username = '3-30 caracteres (letras, números, . _ -)';

    if (!form.email.trim()) errs.email = 'El correo es obligatorio';
    else if (!EMAIL_RE.test(form.email)) errs.email = 'Ingresa un correo válido';

    if (!form.password) errs.password = 'La contraseña es obligatoria';
    else if (form.password.length < 8) errs.password = 'Debe tener al menos 8 caracteres';

    if (form.confirmPassword !== form.password)
      errs.confirmPassword = 'Las contraseñas no coinciden';

    setErrors(errs);
    return Object.keys(errs).length === 0;
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((f) => ({ ...f, [name]: value }));
    setErrors((err) => ({ ...err, [name]: undefined }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validate()) return;

    setLoading(true);
    try {
      await register({
        nombre: form.nombre.trim(),
        apellido: form.apellido.trim(),
        username: form.username.trim(),
        email: form.email.trim(),
        password: form.password,
      });
      success('Cuenta creada correctamente 🎉');
      navigate('/dashboard', { replace: true });
    } catch (err) {
      error(err.friendlyMessage || 'No se pudo crear la cuenta');
    } finally {
      setLoading(false);
    }
  };

  const field = (name, label, props = {}) => (
    <div>
      <label className="label-field" htmlFor={name}>
        {label}
      </label>
      <input
        id={name}
        name={name}
        value={form[name]}
        onChange={handleChange}
        className={`input-field ${errors[name] ? 'input-error' : ''}`}
        {...props}
      />
      {errors[name] && <p className="mt-1.5 text-xs text-red-400">{errors[name]}</p>}
    </div>
  );

  return (
    <div className="relative flex min-h-screen items-center justify-center overflow-hidden bg-background p-4 py-8">
      <div className="pointer-events-none absolute -right-28 -top-28 h-96 w-96 rounded-full bg-primary-700/25 blur-[110px]" />
      <div className="pointer-events-none absolute -bottom-36 -left-24 h-[26rem] w-[26rem] rounded-full bg-fuchsia-700/15 blur-[120px]" />

      <div className="relative z-10 w-full max-w-lg rounded-2xl border border-edge bg-card p-8 shadow-2xl shadow-black/60 animate-slide-up">
        <div className="mb-6 flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-gradient-to-br from-primary-500 to-primary-700 shadow-glow">
            <Icon name="boxes" className="h-6 w-6 text-white" strokeWidth={2} />
          </div>
          <div>
            <h1 className="text-xl font-extrabold text-white">Crear cuenta</h1>
            <p className="text-sm text-muted">Únete a BG Inventory Pro</p>
          </div>
        </div>

        <form onSubmit={handleSubmit} noValidate className="space-y-4">
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            {field('nombre', 'Nombre', {
              placeholder: 'Kiara',
              autoComplete: 'given-name',
              maxLength: 50,
            })}
            {field('apellido', 'Apellido', {
              placeholder: 'Cruz',
              autoComplete: 'family-name',
              maxLength: 50,
            })}
          </div>

          {field('username', 'Usuario', {
            placeholder: 'Kiara',
            autoComplete: 'username',
            maxLength: 30,
          })}

          <div>
            <label className="label-field" htmlFor="email">
              Correo electrónico
            </label>
            <input
              id="email"
              name="email"
              type="email"
              autoComplete="email"
              placeholder="kiara@correo.cl"
              value={form.email}
              onChange={handleChange}
              className={`input-field ${errors.email ? 'input-error' : ''}`}
            />
            {errors.email && <p className="mt-1.5 text-xs text-red-400">{errors.email}</p>}
          </div>

          <div>
            <label className="label-field" htmlFor="password">
              Contraseña
            </label>
            <div className="relative">
              <input
                id="password"
                name="password"
                type={showPassword ? 'text' : 'password'}
                autoComplete="new-password"
                placeholder="Mínimo 8 caracteres"
                value={form.password}
                onChange={handleChange}
                className={`input-field pr-11 ${errors.password ? 'input-error' : ''}`}
              />
              <button
                type="button"
                onClick={() => setShowPassword((v) => !v)}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-muted transition hover:text-white"
                aria-label="Mostrar u ocultar contraseña"
              >
                <Icon name={showPassword ? 'eyeOff' : 'eye'} className="h-4 w-4" />
              </button>
            </div>
            {errors.password && <p className="mt-1.5 text-xs text-red-400">{errors.password}</p>}
          </div>

          <div>
            <label className="label-field" htmlFor="confirmPassword">
              Confirmar contraseña
            </label>
            <input
              id="confirmPassword"
              name="confirmPassword"
              type={showPassword ? 'text' : 'password'}
              autoComplete="new-password"
              placeholder="Repite tu contraseña"
              value={form.confirmPassword}
              onChange={handleChange}
              className={`input-field ${errors.confirmPassword ? 'input-error' : ''}`}
            />
            {errors.confirmPassword && (
              <p className="mt-1.5 text-xs text-red-400">{errors.confirmPassword}</p>
            )}
          </div>

          <button type="submit" className="btn-primary w-full py-3" disabled={loading}>
            {loading ? (
              <>
                <span className="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white" />
                Creando cuenta...
              </>
            ) : (
              <>
                <Icon name="userPlus" className="h-4 w-4" />
                Crear cuenta
              </>
            )}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-muted">
          ¿Ya tienes cuenta?{' '}
          <Link
            to="/login"
            className="font-semibold text-primary-400 transition hover:text-primary-300"
          >
            Inicia sesión
          </Link>
        </p>
      </div>
    </div>
  );
}
