import { Link } from 'react-router-dom';
import Icon from '../components/ui/Icon';

export default function NotFound() {
  return (
    <div className="flex flex-col items-center justify-center gap-4 py-24 text-center">
      <div className="flex h-16 w-16 items-center justify-center rounded-2xl bg-primary-500/10 text-primary-300">
        <Icon name="alert" className="h-8 w-8" />
      </div>
      <div>
        <p className="text-4xl font-extrabold text-white">404</p>
        <p className="mt-2 text-sm text-muted">La página que buscas no existe.</p>
      </div>
      <Link to="/dashboard" className="btn-primary">
        <Icon name="home" className="h-4 w-4" />
        Volver al inventario
      </Link>
    </div>
  );
}
