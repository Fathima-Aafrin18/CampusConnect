import React, { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { GraduationCap, ShieldCheck } from 'lucide-react';
import { useAuth } from '../contexts/AuthContext';
import { messageFromError } from '../services/api';

export default function AuthPage({ register = false }) {
  const { user, login, register: createAccount } = useAuth();
  const navigate = useNavigate();
  const [values, setValues] = useState({ fullName: '', email: '', password: '', registerNumber: '', department: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  if (user) return <Navigate to="/" replace/>;
  const update = event => setValues(current => ({ ...current, [event.target.name]: event.target.value }));
  const submit = async event => {
    event.preventDefault(); setError(''); setBusy(true);
    try {
      if (register) await createAccount(values);
      else await login(values.email, values.password);
      navigate('/');
    } catch (e) { setError(messageFromError(e)); }
    finally { setBusy(false); }
  };
  return <div className="auth-page"><main className="auth-card"><Link to="/login" className="auth-brand"><span className="brand-icon"><GraduationCap size={22}/></span><strong>CampusConnect</strong></Link><div className="auth-heading"><span className="form-icon"><ShieldCheck size={19}/></span><div><h1>{register ? 'Create student account' : 'Sign in'}</h1><p>{register ? 'Register to use CampusConnect.' : 'Sign in to continue to CampusConnect.'}</p></div></div>{error && <div className="auth-error" role="alert">{error}</div>}<form onSubmit={submit} className="auth-form">{register && <><label>Full name<input required maxLength="120" name="fullName" value={values.fullName} onChange={update} autoComplete="name"/></label><label>Department<input required maxLength="255" name="department" value={values.department} onChange={update}/></label><label>Register number<input required minLength="5" maxLength="20" name="registerNumber" value={values.registerNumber} onChange={update}/></label></>}<label>Email<input required type="email" maxLength="254" name="email" value={values.email} onChange={update} autoComplete="email"/></label><label>Password<input required type="password" minLength={register ? 12 : undefined} name="password" value={values.password} onChange={update} autoComplete={register ? 'new-password' : 'current-password'}/>{register && <small>Use at least 12 characters.</small>}</label><button className="button primary" type="submit" disabled={busy}>{busy ? 'Please wait…' : register ? 'Create account' : 'Sign in'}</button></form><p className="auth-switch">{register ? 'Already registered?' : 'New to CampusConnect?'} <Link to={register ? '/login' : '/register'}>{register ? 'Sign in' : 'Create a student account'}</Link></p></main></div>;
}
