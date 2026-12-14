import { useEffect, useState } from 'react';
import { useLocation } from 'react-router-dom';
import api from '../../api/client';
import Icon from '../ui/Icon';

const TITLES = {
  '/dashboard': { title: 'Inventario General', subtitle: 'Panel de control y productos' },
};

/**
 * Ping real al gateway (OPTIONS a una ruta pública, sin efectos).
 * online  -> el servidor respondió (cualquier status HTTP)
 * offline -> falló la red (backend apagado / proxy caído)
 */
function useApiStatus() {
  const [status, setStatus] = useState('checking');

  useEffect(() => {
    let cancelled = false;
    const check = async () => {
      try {
        await api.options('/auth/login');
        if (!cancelled) setStatus('online');
      } catch (err) {
        if (cancelled) return;
        setStatus(err.response ? 'online' : 'offline');
      }
    };
    check();
    const id = setInterval(check, 30000);
    return () => {
      cancelled = true;
      clearInterval(id);
    };
  }, []);

  return status;
}

const STATUS = {
  checking: {
    label: 'Conectando...',
    className: 'border-gray-500/30 bg-gray-500/10 text-gray-400',
    dot: 'bg-gray-400',
  },
  online: {
    label: 'API en línea',
    className: 'border-emerald-500/30 bg-emerald-500/10 text-emerald-400',
    dot: 'bg-emerald-400',
  },
  offline: {
    label: 'API sin conexión',
    className: 'border-red-500/30 bg-red-500/10 text-red-400',
    dot: 'bg-red-400',
  },
};

export default function Topbar({ onMenu }) {
  const { pathname } = useLocation();
  const apiStatus = useApiStatus();
  const { title, subtitle } = TITLES[pathname] || { title: 'BG Inventory Pro', subtitle: '' };
  const status = STATUS[apiStatus];

  return (
    <header className="sticky top-0 z-20 flex h-16 items-center gap-3 border-b border-edge bg-background/85 px-4 backdrop-blur-lg sm:px-6">
      <button className="icon-btn lg:hidden" onClick={onMenu} aria-label="Abrir menú">
        <Icon name="menu" />
      </button>

      <div className="min-w-0">
        <h1 className="truncate text-base font-bold text-white sm:text-lg">{title}</h1>
        {subtitle && <p className="hidden truncate text-xs text-muted sm:block">{subtitle}</p>}
      </div>

      <div className="ml-auto flex items-center gap-2">
        <span
          title={`Estado del API Gateway: ${status.label}`}
          className={`hidden items-center gap-2 rounded-full border px-3 py-1 text-[11px] font-semibold sm:inline-flex ${status.className}`}
        >
          <span className="relative flex h-2 w-2">
            <span
              className={`absolute inline-flex h-full w-full animate-ping rounded-full opacity-60 ${status.dot}`}
            />
            <span className={`relative inline-flex h-2 w-2 rounded-full ${status.dot}`} />
          </span>
          {status.label}
        </span>
      </div>
    </header>
  );
}
