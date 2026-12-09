import {createContext, useContext, useEffect, useMemo, useState} from 'react';
import api, {clearAccessToken, setAccessToken} from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({children}) {
  const [user, setUser] = useState(null);
  const [initializing, setInitializing] = useState(true);

  const clearSession = () => { clearAccessToken(); setUser(null); };

  const refreshSession = async () => {
    try {
      const {data} = await api.post('/auth/refresh');
      setAccessToken(data.accessToken);
      const profile = await api.get('/users/me');
      setUser(profile.data);
      return profile.data;
    } catch (error) {
      clearSession();
      return null;
    }
  };

  useEffect(() => {
    refreshSession().finally(() => setInitializing(false));
  }, []);

  const login = async (credentials) => {
    const {data} = await api.post('/auth/login', credentials);
    setAccessToken(data.accessToken);
    setUser(data.user);
    return data.user;
  };

  const register = async (details) => (await api.post('/auth/register', details)).data;

  const logout = async () => {
    try { await api.post('/auth/logout'); } finally { clearSession(); }
  };

  const value = useMemo(() => ({user, initializing, login, register, logout, refreshSession}), [user, initializing]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside AuthProvider');
  return context;
}
