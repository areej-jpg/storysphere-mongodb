import { useState, type FormEvent } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { apiClient } from '@infrastructure/api/axiosClient';
import { getApiErrorMessage } from '@infrastructure/api/errors';
import { persistAuthSession } from '@infrastructure/auth/session';

type AuthResponse = {
  accessToken: string;
  user: {
    id: number;
    username: string;
    displayName: string | null;
  };
};

export function RegisterPage() {
  const navigate = useNavigate();
  const [username, setUsername] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (password !== confirmPassword) {
      setError('Passwords do not match.');
      return;
    }

    setBusy(true);
    setError(null);
    try {
      const response = await apiClient.post<AuthResponse>('/auth/register', {
        username,
        displayName: displayName.trim() || null,
        email,
        password,
      });
      persistAuthSession({
        accessToken: response.data.accessToken,
        userId: response.data.user.id,
        displayName: response.data.user.displayName || response.data.user.username,
      });
      navigate('/dashboard');
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not create your account.'));
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="flex min-h-[100svh] items-center justify-center bg-paper px-5 py-10">
      <div className="glass w-full max-w-lg rounded-2xl px-6 py-8 sm:px-8">
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Join the orbit</p>
        <h1 className="mt-2 font-display text-3xl font-semibold text-ink">Create your account</h1>
        <p className="mt-2 text-sm text-ink-soft/75">
          Build a personal sphere of the books and films that stay with you.
        </p>

        <form onSubmit={handleSubmit} className="mt-7 space-y-4">
          <label className="block text-sm">
            <span className="font-medium text-ink/70">Username</span>
            <input
              required
              minLength={3}
              maxLength={50}
              pattern="[A-Za-z0-9_]+"
              autoComplete="username"
              value={username}
              onChange={(event) => setUsername(event.target.value)}
              className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
            />
            <span className="mt-1 block text-xs text-ink/45">Letters, numbers, and underscores.</span>
          </label>
          <label className="block text-sm">
            <span className="font-medium text-ink/70">Display name <span className="font-normal text-ink/40">(optional)</span></span>
            <input
              maxLength={100}
              autoComplete="name"
              value={displayName}
              onChange={(event) => setDisplayName(event.target.value)}
              className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
            />
          </label>
          <label className="block text-sm">
            <span className="font-medium text-ink/70">Email</span>
            <input
              required
              type="email"
              maxLength={255}
              autoComplete="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
            />
          </label>
          <div className="grid gap-4 sm:grid-cols-2">
            <label className="block text-sm">
              <span className="font-medium text-ink/70">Password</span>
              <input
                required
                type="password"
                minLength={8}
                maxLength={72}
                autoComplete="new-password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
              />
            </label>
            <label className="block text-sm">
              <span className="font-medium text-ink/70">Confirm password</span>
              <input
                required
                type="password"
                minLength={8}
                maxLength={72}
                autoComplete="new-password"
                value={confirmPassword}
                onChange={(event) => setConfirmPassword(event.target.value)}
                className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
              />
            </label>
          </div>
          {error ? <p role="alert" className="text-sm text-red-700">{error}</p> : null}
          <button
            type="submit"
            disabled={busy}
            className="w-full bg-teal px-5 py-2.5 text-sm font-semibold text-mist transition hover:bg-teal-deep disabled:opacity-60"
          >
            {busy ? 'Creating account…' : 'Create account'}
          </button>
        </form>

        <p className="mt-6 text-center text-sm text-ink/55">
          Already have an account?{' '}
          <NavLink to="/login" className="font-semibold text-teal hover:text-teal-deep">Sign in</NavLink>
        </p>
        <p className="mt-3 text-center text-sm">
          <NavLink to="/" className="text-ink/50 hover:text-ink">Back to home</NavLink>
        </p>
      </div>
    </main>
  );
}
