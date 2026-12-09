import {useNavigate} from 'react-router-dom';
import {useAuth} from '../context/AuthContext';

export default function DashboardPage() {
  const {user, logout} = useAuth(); const navigate = useNavigate();
  const signOut = async () => { await logout(); navigate('/login', {replace: true}); };
  return <main className="min-h-screen bg-slate-950 px-6 py-10 text-slate-100"><div className="mx-auto max-w-4xl"><div className="flex items-center justify-between"><div><p className="text-sm font-semibold uppercase tracking-[0.3em] text-cyan-400">Dashboard</p><h1 className="mt-3 text-3xl font-bold">Welcome, {user.fullName}</h1><p className="mt-2 text-slate-400">Your authenticated CollabNotes space is ready.</p></div><button onClick={signOut} className="rounded-lg border border-slate-700 px-4 py-2 text-sm text-slate-300 hover:border-cyan-400 hover:text-cyan-300">Sign out</button></div><div className="mt-10 rounded-2xl border border-slate-800 bg-slate-900 p-6"><p className="text-sm text-slate-400">Signed in as</p><p className="mt-1 text-lg">{user.email}</p><p className="mt-3 text-sm text-emerald-400">Account status: {user.status}</p></div></div></main>;
}
