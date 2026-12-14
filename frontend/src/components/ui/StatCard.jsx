import Icon from './Icon';

/** Tarjeta de indicador (KPI) del dashboard. */
export default function StatCard({ label, value, hint, icon, tone = 'primary' }) {
  const tones = {
    primary: 'from-primary-600/25 to-primary-500/5 text-primary-300 ring-primary-500/30',
    amber: 'from-amber-600/25 to-amber-500/5 text-amber-300 ring-amber-500/30',
    emerald: 'from-emerald-600/25 to-emerald-500/5 text-emerald-300 ring-emerald-500/30',
    rose: 'from-rose-600/25 to-rose-500/5 text-rose-300 ring-rose-500/30',
  };

  return (
    <div className="card group relative overflow-hidden p-5 transition duration-200 hover:border-primary-500/40 hover:bg-card-hover">
      <div className="pointer-events-none absolute -right-6 -top-6 h-24 w-24 rounded-full bg-primary-600/10 blur-2xl transition group-hover:bg-primary-600/20" />
      <div className="flex items-start justify-between gap-3">
        <div>
          <p className="text-xs font-semibold uppercase tracking-wider text-muted">{label}</p>
          <p className="mt-2 text-2xl font-extrabold text-white">{value}</p>
          {hint && <p className="mt-1 text-xs text-gray-400">{hint}</p>}
        </div>
        <div
          className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-gradient-to-br ring-1 ${tones[tone]}`}
        >
          <Icon name={icon} className="h-5 w-5" />
        </div>
      </div>
    </div>
  );
}
