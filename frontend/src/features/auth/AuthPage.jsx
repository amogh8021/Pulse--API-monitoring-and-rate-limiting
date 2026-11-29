import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, setSession } from '../../api';
import Brand from '../../components/Brand.jsx';

export default function AuthPage({ register }) {
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();
  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError('');
    const payload = Object.fromEntries(new FormData(event.currentTarget));
    try {
      if (register) await api('/auth/register', 'POST', payload);
      setSession(await api('/auth/login', 'POST', payload));
      navigate('/workspace', { replace: true });
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <main className="auth">
      <Brand />
      <form className="panel form" onSubmit={submit}>
        <h1>{register ? 'Create your account' : 'Sign in to Pulse'}</h1>
        <label>
          Email
          <input name="email" type="email" autoComplete="email" required />
        </label>
        <label>
          Password
          <input
            name="password"
            type="password"
            minLength={8}
            maxLength={72}
            autoComplete={register ? 'new-password' : 'current-password'}
            required
          />
        </label>
        {error && (
          <p className="error" role="alert">
            {error}
          </p>
        )}
        <button className="primary" disabled={busy}>
          {register ? 'Create account' : 'Sign in'}
        </button>
        <Link to={register ? '/login' : '/register'}>
          {register ? 'Already have an account? Sign in' : 'New to Pulse? Create an account'}
        </Link>
      </form>
    </main>
  );
}
