const statusStyles = {loading: 'bg-amber-100 text-amber-800', connected: 'bg-emerald-100 text-emerald-800', disconnected: 'bg-rose-100 text-rose-800'};

export default function ConnectionStatus({status, message}) {
  const label = status === 'loading' ? 'Loading' : status === 'connected' ? 'Connected' : 'Disconnected';
  return <div className={`inline-flex items-center gap-2 rounded-full px-4 py-2 text-sm font-medium ${statusStyles[status]}`}>
    <span className="h-2 w-2 rounded-full bg-current" aria-hidden="true" />
    <span>{label}</span><span className="font-normal opacity-80">— {message}</span>
  </div>;
}
