import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../components/ui/ToastProvider';
import Icon from '../components/ui/Icon';

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function Login() {
  const { login, user } = useAuth();
  const { success, error } = useToast();
  const navigate = useNavigate();
  const location = useLocation();

  const [form, setForm] = useState({ email: '', password: '' });
  const [errors, setErrors] = useState({});
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);

  if (user) return <Navigate to="/dashboard" replace />;

  const validate = () => {
    const errs = {};
    if (!form.email.trim()) errs.email = 'El correo es obligatorio';
    else if (!EMAIL_RE.test(form.email)) errs.email = 'Ingresa un correo válido';
    if (!form.password) errs.password = 'La contraseña es obligatoria';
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
      const me = await login(form);
      success(`Bienvenido/a, ${me?.nombre ?? ''} 👋`);
      navigate(location.state?.from?.pathname || '/dashboard', { replace: true });
    } catch (err) {
      error(err.friendlyMessage || 'No se pudo iniciar sesión');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="relative flex min-h-screen items-center justify-center overflow-hidden bg-background p-4">
      {/* Fondo decorativo */}
      <div className="pointer-events-none absolute -left-32 -top-32 h-96 w-96 rounded-full bg-primary-700/25 blur-[110px]" />
      <div className="pointer-events-none absolute -bottom-40 -right-24 h-[28rem] w-[28rem] rounded-full bg-fuchsia-700/15 blur-[120px]" />
      <div className="pointer-events-none absolute inset-0 bg-[linear-gradient(rgba(124,58,237,0.05)_1px,transparent_1px),linear-gradient(90deg,rgba(124,58,237,0.05)_1px,transparent_1px)] bg-[size:44px_44px]" />

      <div className="relative z-10 grid w-full max-w-4xl overflow-hidden rounded-2xl border border-edge bg-card shadow-2xl shadow-black/60 animate-slide-up lg:grid-cols-2">
        {/* Panel de marca */}
        <div className="hidden flex-col justify-between bg-gradient-to-br from-primary-900/70 via-primary-950/80 to-background p-8 lg:flex">
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-primary-600 shadow-glow">
              <Icon name="boxes" className="h-6 w-6 text-white" strokeWidth={2} />
            </div>
            <div>
              <p className="text-sm font-extrabold text-white">BG Inventory Pro</p>
              <p className="text-[11px] text-primary-200/70">Inventario General</p>
            </div>
          </div>

          <div>
            <h2 className="text-2xl font-extrabold leading-tight text-white">
              Control total de tu inventario,
              <span className="text-primary-300"> en un solo lugar.</span>
            </h2>
            <ul className="mt-5 space-y-3 text-sm text-primary-100/80">
              {[
                'Productos, categorías y proveedores',
                'Ajustes de stock por bodega en tiempo real',
                'Panel con indicadores clave del negocio',
              ].map((t) => (
                <li key={t} className="flex items-center gap-2">
                  <span className="flex h-5 w-5 items-center justify-center rounded-full bg-primary-500/25">
                    <Icon name="check" className="h-3 w-3 text-primary-200" strokeWidth={3} />
                  </span>
                  {t}
                </li>
              ))}
            </ul>
          </div>

          <p className="text-[11px] text-primary-200/50">© 2026 BG Inventory Pro</p>
        </div>

        {/* Formulario */}
        <div className="p-8">
          <div className="mb-7">
            <h1 className="text-xl font-extrabold text-white">Iniciar sesión</h1>
            <p className="mt-1 text-sm text-muted">Ingresa tus credenciales para continuar</p>
          </div>

          <form onSubmit={handleSubmit} noValidate className="space-y-4">
            <div>
              <label className="label-field" htmlFor="email">
                Correo electrónico
              </label>
              <div className="relative">
                <Icon
                  name="users"
                  className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-muted"
                />
                <input
                  id="email"
                  name="email"
                  type="email"
                  autoComplete="email"
                  placeholder="usuario@correo.cl"
                  value={form.email}
                  onChange={handleChange}
                  className={`input-field pl-10 ${errors.email ? 'input-error' : ''}`}
                />
              </div>
              {errors.email && <p className="mt-1.5 text-xs text-red-400">{errors.email}</p>}
            </div>

            <div>
              <label className="label-field" htmlFor="password">
                Contraseña
              </label>
              <div className="relative">
                <Icon
                  name="shield"
                  className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-muted"
                />
                <input
                  id="password"
                  name="password"
                  type={showPassword ? 'text' : 'password'}
                  autoComplete="current-password"
                  placeholder="••••••••"
                  value={form.password}
                  onChange={handleChange}
                  className={`input-field pl-10 pr-11 ${errors.password ? 'input-error' : ''}`}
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

            <button type="submit" className="btn-primary w-full py-3" disabled={loading}>
              {loading ? (
                <>
                  <span className="h-4 w-4 animate-spin rounded-full border-2 border-white/40 border-t-white" />
                  Ingresando...
                </>
              ) : (
                <>
                  Iniciar sesión
                  <Icon name="arrowRight" className="h-4 w-4" />
                </>
              )}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-muted">
            ¿No tienes cuenta?{' '}
            <Link
              to="/register"
              className="font-semibold text-primary-400 transition hover:text-primary-300"
            >
              Regístrate aquí
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
