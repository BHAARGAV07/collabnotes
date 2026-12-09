import {useState} from 'react';
import {Link, useNavigate} from 'react-router-dom';
import {useAuth} from '../context/AuthContext';
import {AuthLayout} from './LoginPage';

export default function RegisterPage() {
  const {register} = useAuth(); const navigate = useNavigate();
  const [form, setForm] = useState({fullName: '', email: '', password: '', confirmPassword: ''});
  const [error, setError] = useState(''); const [loading, setLoading] = useState(false);
  const update = (key) => (value) => setForm({...form, [key]: value});
  const submit = async (event) => {
    event.preventDefault(); setError('');
    if (form.password !== form.confirmPassword) { setError('Passwords do not match.'); return; }
    if (!/(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}/.test(form.password)) { setError('Password must be at least 8 characters and include uppercase, lowercase, and a number.'); return; }
    setLoading(true);
    try { await register({fullName: form.fullName, email: form.email, password: form.password}); navigate('/login', {state: {registered: true}}); }
    catch (requestError) { setError(requestError.response?.data?.message || 'Unable to create your account.'); }
    finally { setLoading(false); }
  };
  return <AuthLayout title="Create your account" subtitle="Start organizing ideas with CollabNotes."><form onSubmit={submit} className="space-y-4">
    <Field label="Full name" type="text" value={form.fullName} onChange={update('fullName')} required />
    <Field label="Email" type="email" value={form.email} onChange={update('email')} required />
    <Field label="Password" type="password" value={form.password} onChange={update('password')} required />
    <Field label="Confirm password" type="password" value={form.confirmPassword} onChange={update('confirmPassword')} required />
    {error && <p className="rounded-lg bg-rose-950/50 px-3 py-2 text-sm text-rose-300">{error}</p>}
    <button disabled={loading} className="w-full rounded-lg bg-cyan-500 px-4 py-3 font-semibold text-slate-950 disabled:opacity-60">{loading ? 'Creating account…' : 'Create account'}</button>
  </form><p className="mt-6 text-center text-sm text-slate-400">Already registered? <Link className="text-cyan-400 hover:text-cyan-300" to="/login">Sign in</Link></p></AuthLayout>;
}

function Field({label, type, value, onChange, required}) { return <label className="block text-sm text-slate-300">{label}<input className="mt-1 w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-3 text-slate-100 outline-none focus:border-cyan-400" type={type} value={value} onChange={(event) => onChange(event.target.value)} required={required} /></label>; }
