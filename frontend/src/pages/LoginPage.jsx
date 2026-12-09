import {useState} from 'react';
import {Link, useLocation, useNavigate} from 'react-router-dom';
import {useAuth} from '../context/AuthContext';

export default function LoginPage() {
  const {login} = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({email: '', password: ''});
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (event) => {
    event.preventDefault(); setError(''); setLoading(true);
    try { await login(form); navigate(location.state?.from?.pathname || '/dashboard', {replace: true}); }
    catch (requestError) { setError(requestError.response?.data?.message || 'Unable to sign in. Check your credentials.'); }
    finally { setLoading(false); }
  };

  return <AuthLayout title="Welcome back" subtitle="Sign in to continue to CollabNotes.">
    <form onSubmit={submit} className="space-y-4">
      <Field label="Email" type="email" value={form.email} onChange={(value) => setForm({...form, email: value})} required />
      <Field label="Password" type="password" value={form.password} onChange={(value) => setForm({...form, password: value})} required />
      {error && <p className="rounded-lg bg-rose-950/50 px-3 py-2 text-sm text-rose-300">{error}</p>}
      <button disabled={loading} className="w-full rounded-lg bg-cyan-500 px-4 py-3 font-semibold text-slate-950 disabled:opacity-60">{loading ? 'Signing in…' : 'Sign in'}</button>
    </form>
    <p className="mt-6 text-center text-sm text-slate-400">New here? <Link className="text-cyan-400 hover:text-cyan-300" to="/register">Create an account</Link></p>
  </AuthLayout>;
}

function Field({label, type, value, onChange, required}) { return <label className="block text-sm text-slate-300">{label}<input className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-3 text-slate-100 outline-none focus:border-cyan-400" type={type} value={value} onChange={(event) => onChange(event.target.value)} required={required} /></label>; }
export function AuthLayout({title, subtitle, children}) { return <main className="flex min-h-screen items-center justify-center bg-slate-950 px-6 text-slate-100"><section className="w-full max-w-md rounded-3xl border border-slate-800 bg-slate-900 p-8 shadow-2xl"><Link to="/" className="text-sm font-semibold uppercase tracking-[0.3em] text-cyan-400">CollabNotes</Link><h1 className="mt-8 text-3xl font-bold">{title}</h1><p className="mt-2 text-slate-400">{subtitle}</p><div className="mt-8">{children}</div></section></main>; }
