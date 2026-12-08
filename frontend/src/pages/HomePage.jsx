import ConnectionStatus from '../components/ConnectionStatus';
import {useBackendHealth} from '../hooks/useBackendHealth';

export default function HomePage() {
  const connection = useBackendHealth();
  return <main className="flex min-h-screen items-center justify-center bg-slate-950 px-6 text-slate-100">
    <section className="w-full max-w-2xl rounded-3xl border border-slate-800 bg-slate-900 p-10 shadow-2xl">
      <p className="mb-4 text-sm font-semibold uppercase tracking-[0.3em] text-cyan-400">Foundation phase</p>
      <h1 className="text-4xl font-bold tracking-tight sm:text-5xl">CollabNotes</h1>
      <p className="mt-4 text-lg text-slate-300">Collaborative workspace for your ideas.</p>
      <div className="mt-8"><ConnectionStatus {...connection} /></div>
    </section>
  </main>;
}
