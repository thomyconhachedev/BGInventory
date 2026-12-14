import { useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import Icon from '../ui/Icon';

const NAV = [
  { key: 'dashboard', label: 'Inventario', icon: 'package', path: '/dashboard' },
  { key: 'bodegas', label: 'Bodegas', icon: 'warehouse', soon: true },
  { key: 'entradas', label: 'Entradas', icon: 'download', soon: true },
  { key: 'salidas', label: 'Salidas', icon: 'upload', soon: true },
  { key: 'transferencias', label: 'Transferencias', icon: 'refresh', soon: true },
  { key: 'reportes', label: 'Reportes', icon: 'chart', soon: true },
];

function Logo() {
  return (
    <div className="flex items-center gap-3 px-5 py-5">
      <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br from-primary-500 to-primary-700 shadow-glow">
        <Icon name="boxes" className="h-6 w-6 text-white" strokeWidth={2} />
      </div>
      <div className="leading-tight">
        <p className="text-sm font-extrabold tracking-tight text-white">BG Inventory Pro</p>
        <p className="text-[11px] font-medium text-muted">Inventario General</p>
      </div>
    </div>
  );
}

export default function Sidebar({ open, onClose }) {
  const { pathname } = useLocation();
  const { user, logout } = useAuth();

  const initials = `${user?.nombre?.[0] ?? ''}${user?.apellido?.[0] ?? ''}`.toUpperCase() || 'U';

  return (
    <>
      {/* Backdrop móvil */}
      {open && (
        <div
          className="fixed inset-0 z-30 bg-black/70 backdrop-blur-sm lg:hidden"
          onClick={onClose}
        />
      )}

      <aside
        className={`fixed inset-y-0 left-0 z-40 flex w-64 flex-col border-r border-edge bg-surface transition-transform duration-300 lg:translate-x-0 ${
          open ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex items-center justify-between border-b border-edge">
          <Logo />
          <button className="icon-btn mr-3 lg:hidden" onClick={onClose} aria-label="Cerrar menú">
            <Icon name="x" />
          </button>
        </div>

        <nav className="flex-1 space-y-1 overflow-y-auto px-3 py-4">
          <p className="mb-2 px-3 text-[10px] font-bold uppercase tracking-widest text-muted/70">
            Módulos
          </p>

          {NAV.map((item) => {
            const active = pathname === item.path;
            return (
              <button
                key={item.key}
                onClick={() => !item.soon && onClose?.()}
                disabled={item.soon}
                className={`group flex w-full items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${
                  active
                    ? 'bg-primary-600/20 text-primary-200 ring-1 ring-primary-500/30'
                    : item.soon
                      ? 'cursor-not-allowed text-gray-600'
                      : 'text-gray-400 hover:bg-card-hover hover:text-white'
                }`}
                title={item.soon ? 'Próximamente' : undefined}
              >
                <Icon
                  name={item.icon}
                  className={`h-5 w-5 ${active ? 'text-primary-300' : ''}`}
                />
                <span className="flex-1 text-left">{item.label}</span>
                {item.soon && (
                  <span className="rounded bg-edge px-1.5 py-0.5 text-[9px] font-bold uppercase tracking-wide text-muted/80">
                    Pronto
                  </span>
                )}
                {active && <span className="h-1.5 w-1.5 rounded-full bg-primary-400" />}
              </button>
            );
          })}
        </nav>

        {/* Usuario + cerrar sesión */}
        <div className="border-t border-edge p-3">
          <div className="flex items-center gap-3 rounded-lg bg-card px-3 py-3">
            <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-primary-500 to-primary-700 text-xs font-bold text-white">
              {initials}
            </div>
            <div className="min-w-0 flex-1">
              <p className="truncate text-sm font-semibold text-white">
                {user?.nombre} {user?.apellido}
              </p>
              <p className="truncate text-[11px] text-muted">
                {user?.rolUsuario || 'Usuario'} · @{user?.username}
              </p>
            </div>
            <button
              onClick={logout}
              className="icon-btn text-gray-400 hover:bg-red-500/15 hover:text-red-400"
              title="Cerrar sesión"
              aria-label="Cerrar sesión"
            >
              <Icon name="logout" className="h-5 w-5" />
            </button>
          </div>
        </div>
      </aside>
    </>
  );
}
