export default function Spinner({ label, className = '' }) {
  return (
    <div className={`flex flex-col items-center justify-center gap-3 ${className}`}>
      <span className="h-9 w-9 animate-spin rounded-full border-[3px] border-primary-500/25 border-t-primary-400" />
      {label && <p className="text-sm text-muted">{label}</p>}
    </div>
  );
}
