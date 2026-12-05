import React, { createContext, useContext, useMemo, useState } from 'react';
import { authApi, setAccessToken } from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [session, setSession] = useState(null);
  const login = async (email, password) => {
    const result = await authApi.login({ email, password });
    setAccessToken(result.accessToken);
    setSession({ user: result.user, expiresAt: result.expiresAt });
    return result.user;
  };
  const register = async data => {
    const result = await authApi.register(data);
    setAccessToken(result.accessToken);
    setSession({ user: result.user, expiresAt: result.expiresAt });
    return result.user;
  };
  const logout = async () => {
    try { if (session) await authApi.logout(); }
    finally { setAccessToken(null); setSession(null); }
  };
  const updateUser = user => setSession(current => current ? { ...current, user } : current);
  const value = useMemo(() => ({ user: session?.user || null, expiresAt: session?.expiresAt, login, register, logout, updateUser }), [session]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error('useAuth must be used within AuthProvider');
  return value;
}
