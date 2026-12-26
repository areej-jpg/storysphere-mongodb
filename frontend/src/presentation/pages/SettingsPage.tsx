import { useEffect, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { getMyProfile, saveMyProfile } from '@application/usecases/getUserProfile';
import { listGenres } from '@application/usecases/getGenres';
import type { ProfileGenre, UserProfile } from '@domain/profile/types';
import { clearAuthSession } from '@infrastructure/auth/session';
import { getApiErrorMessage } from '@infrastructure/api/errors';
import { ThemeToggle } from '@presentation/components/ui/ThemeToggle';

export function SettingsPage() {
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [genres, setGenres] = useState<ProfileGenre[]>([]);
  const [bio, setBio] = useState('');
  const [avatarUrl, setAvatarUrl] = useState('');
  const [favoriteGenreIds, setFavoriteGenreIds] = useState<number[]>([]);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    let cancelled = false;
    Promise.all([getMyProfile(), listGenres()])
      .then(([currentProfile, availableGenres]) => {
        if (cancelled) return;
        setProfile(currentProfile);
        setGenres(availableGenres);
        setBio(currentProfile.bio ?? '');
        setAvatarUrl(currentProfile.avatarUrl ?? '');
        setFavoriteGenreIds(currentProfile.favoriteGenres.map((genre) => genre.id));
      })
      .catch((err: unknown) => {
        if (!cancelled) setError(getApiErrorMessage(err, 'Could not load your settings.'));
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  function toggleGenre(id: number) {
    setFavoriteGenreIds((current) =>
      current.includes(id) ? current.filter((genreId) => genreId !== id) : [...current, id],
    );
  }

  async function handleSave(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    setSaved(false);
    try {
      const updated = await saveMyProfile({
        bio: bio.trim() || null,
        avatarUrl: avatarUrl.trim() || null,
        favoriteGenreIds,
      });
      setProfile(updated);
      setSaved(true);
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not save your settings.'));
    } finally {
      setBusy(false);
    }
  }

  function handleSignOut() {
    clearAuthSession();
    window.location.assign('/login');
  }

  if (loading) return <p className="py-12 text-sm text-ink/50">Loading your settings…</p>;

  return (
    <div className="mx-auto max-w-3xl space-y-8 pb-12">
      <header>
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Preferences</p>
        <h1 className="mt-2 font-display text-3xl font-semibold tracking-tight text-ink sm:text-4xl">Settings</h1>
        <p className="mt-2 text-sm text-ink-soft/75">Manage your public profile and the way StorySphere looks.</p>
      </header>

      {error ? <p role="alert" className="rounded-lg bg-red-50 px-4 py-3 text-sm text-red-800">{error}</p> : null}

      {profile ? (
        <>
          <form onSubmit={handleSave} className="space-y-6 rounded-2xl border border-ink/8 bg-white/70 p-5 sm:p-7">
            <div>
              <h2 className="font-display text-xl font-semibold text-ink">Profile details</h2>
              <p className="mt-1 text-sm text-ink/50">
                Signed in as <strong className="text-ink/70">{profile.displayName || profile.username}</strong> (@{profile.username})
              </p>
            </div>
            <label className="block text-sm font-medium text-ink/70">
              Avatar image URL
              <input
                type="url"
                maxLength={512}
                value={avatarUrl}
                onChange={(event) => setAvatarUrl(event.target.value)}
                placeholder="https://example.com/portrait.jpg"
                className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
              />
            </label>
            <label className="block text-sm font-medium text-ink/70">
              Bio
              <textarea
                maxLength={2000}
                rows={4}
                value={bio}
                onChange={(event) => setBio(event.target.value)}
                placeholder="Tell readers what kinds of stories you love."
                className="mt-1 w-full resize-y rounded-lg border border-ink/15 bg-white px-3 py-2 outline-none focus:border-teal"
              />
              <span className="mt-1 block text-right text-xs text-ink/40">{bio.length}/2000</span>
            </label>
            <fieldset>
              <legend className="text-sm font-medium text-ink/70">Favorite genres</legend>
              <div className="mt-3 flex flex-wrap gap-2">
                {genres.map((genre) => {
                  const checked = favoriteGenreIds.includes(genre.id);
                  return (
                    <label
                      key={genre.id}
                      className={[
                        'cursor-pointer rounded-full border px-3 py-1.5 text-sm transition',
                        checked ? 'border-teal bg-teal/10 text-teal-deep' : 'border-ink/15 text-ink/60 hover:border-teal/35',
                      ].join(' ')}
                    >
                      <input
                        type="checkbox"
                        checked={checked}
                        onChange={() => toggleGenre(genre.id)}
                        className="sr-only"
                      />
                      {genre.name}
                    </label>
                  );
                })}
              </div>
            </fieldset>
            <div className="flex flex-wrap items-center gap-4">
              <button type="submit" disabled={busy} className="bg-teal px-5 py-2.5 text-sm font-semibold text-mist hover:bg-teal-deep disabled:opacity-50">
                {busy ? 'Saving…' : 'Save profile'}
              </button>
              {saved ? <span role="status" className="text-sm text-teal-deep">Settings saved.</span> : null}
              <Link to="/dashboard/profile" className="text-sm font-semibold text-teal hover:text-teal-deep">
                View profile
              </Link>
            </div>
          </form>

          <section className="flex items-center justify-between gap-4 rounded-2xl border border-ink/8 bg-white/70 p-5 sm:p-7">
            <div>
              <h2 className="font-display text-xl font-semibold text-ink">Appearance</h2>
              <p className="mt-1 text-sm text-ink/50">Your theme preference is saved in this browser.</p>
            </div>
            <ThemeToggle />
          </section>

          <section className="rounded-2xl border border-red-200 bg-red-50/60 p-5 sm:p-7">
            <h2 className="font-display text-xl font-semibold text-ink">Sign out</h2>
            <p className="mt-1 text-sm text-ink/55">This removes the saved access token from this browser.</p>
            <button type="button" onClick={handleSignOut} className="mt-4 border border-red-300 px-4 py-2 text-sm font-semibold text-red-700 hover:bg-red-100">
              Sign out
            </button>
          </section>
        </>
      ) : null}
    </div>
  );
}
