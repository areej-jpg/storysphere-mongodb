import { useState, type FormEvent } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { apiClient } from '@infrastructure/api/axiosClient';
import { persistAuthSession } from '@infrastructure/auth/session';
import { getApiErrorMessage } from '@infrastructure/api/errors';

type AuthResponse = {
  accessToken: string;
  tokenType: string;
  expiresInMs: number;
  user: {
    id: number;
    username: string;
    email: string;
    displayName: string | null;
  };
};

export function LoginPage() {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.post<AuthResponse>('/auth/login', { email, password });
      persistAuthSession({
        accessToken: response.data.accessToken,
        userId: response.data.user.id,
        displayName: response.data.user.displayName || response.data.user.username,
      });
      navigate('/dashboard');
    } catch (err) {
      setError(getApiErrorMessage(err, 'Login failed. Check your email and password.'));
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="relative flex min-h-[100svh] flex-col items-center justify-center bg-paper px-5">
      <div className="glass w-full max-w-md rounded-2xl px-6 py-8 sm:px-8">
        <p className="font-display text-3xl font-semibold text-ink">Log in</p>
        <p className="mt-2 text-sm text-ink-soft/75">
          Sign in to rate and review books and movies on StorySphere.
        </p>

        <form onSubmit={handleSubmit} className="mt-8 space-y-4">
          <label className="block text-left text-sm">
            <span className="font-medium text-ink/70">Email</span>
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 text-ink outline-none focus:border-teal"
            />
          </label>
          <label className="block text-left text-sm">
            <span className="font-medium text-ink/70">Password</span>
            <input
              type="password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 text-ink outline-none focus:border-teal"
            />
          </label>

          {error ? <p className="text-sm text-red-700">{error}</p> : null}

          <button
            type="submit"
            disabled={loading}
            className="hover-lift w-full bg-teal px-5 py-2.5 text-sm font-semibold text-mist transition hover:bg-teal-deep disabled:opacity-60"
          >
            {loading ? 'Signing in…' : 'Sign in'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-ink/50">
          New to StorySphere?{' '}
          <NavLink to="/register" className="font-semibold text-teal hover:text-teal-deep">
            Create an account
          </NavLink>
        </p>
        <p className="mt-3 text-center text-sm text-ink/50">
          <NavLink to="/" className="font-semibold text-teal hover:text-teal-deep">
            Back to home
          </NavLink>
        </p>
      </div>
    </main>
  );
}
