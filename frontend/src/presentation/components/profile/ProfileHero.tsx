import type { ProfileGenre, UserProfile } from '@domain/profile/types';
import { NavLink } from 'react-router-dom';

type ProfileHeroProps = {
  profile: UserProfile;
  followBusy?: boolean;
  onFollowToggle?: () => void;
  showTasteMatch?: boolean;
};

export function ProfileHero({ profile, followBusy, onFollowToggle, showTasteMatch = false }: ProfileHeroProps) {
  const name = profile.displayName || profile.username;
  const initial = name.charAt(0).toUpperCase();

  return (
    <header className="animate-fade-up relative overflow-hidden rounded-2xl border border-ink/8 bg-gradient-to-br from-teal/[0.08] via-paper to-sand/[0.14] px-5 py-8 sm:px-8 sm:py-10">
      <div className="pointer-events-none absolute -right-16 -top-20 h-56 w-56 rounded-full bg-teal/10 blur-3xl" />
      <div className="relative flex flex-col gap-6 sm:flex-row sm:items-start">
        <div className="mx-auto h-28 w-28 shrink-0 overflow-hidden rounded-full border-2 border-white/80 bg-teal/20 shadow-sm sm:mx-0 sm:h-32 sm:w-32">
          {profile.avatarUrl ? (
            <img
              src={profile.avatarUrl}
              alt=""
              className="h-full w-full object-cover"
              loading="lazy"
            />
          ) : (
            <div className="flex h-full w-full items-center justify-center font-display text-4xl font-semibold text-teal-deep">
              {initial}
            </div>
          )}
        </div>

        <div className="min-w-0 flex-1 text-center sm:text-left">
          <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">StorySphere profile</p>
          <h1 className="mt-2 font-display text-3xl font-semibold tracking-tight text-ink sm:text-4xl">
            {name}
          </h1>
          <p className="mt-1 text-sm text-ink/50">@{profile.username}</p>

          {profile.bio ? (
            <p className="mx-auto mt-4 max-w-2xl text-base leading-relaxed text-ink-soft/85 sm:mx-0">
              {profile.bio}
            </p>
          ) : null}

          {profile.favoriteGenres.length > 0 ? (
            <ul className="mt-5 flex flex-wrap justify-center gap-2 sm:justify-start">
              {profile.favoriteGenres.map((genre: ProfileGenre) => (
                <li
                  key={genre.id}
                  className="rounded-md bg-white/70 px-2.5 py-1 text-xs font-medium text-ink/70"
                >
                  {genre.name}
                </li>
              ))}
            </ul>
          ) : null}

          {!profile.isOwnProfile && (onFollowToggle || showTasteMatch) ? (
            <div className="mt-6">
              <div className="flex flex-wrap justify-center gap-2 sm:justify-start">
                {onFollowToggle ? (
                  <button
                    type="button"
                    disabled={followBusy}
                    onClick={onFollowToggle}
                    className={[
                      'px-5 py-2.5 text-sm font-semibold transition disabled:opacity-60',
                      profile.isFollowing
                        ? 'border border-ink/15 bg-white text-ink hover:border-teal/40'
                        : 'bg-teal text-mist hover:bg-teal-deep',
                    ].join(' ')}
                  >
                    {followBusy ? 'Updating…' : profile.isFollowing ? 'Following' : 'Follow'}
                  </button>
                ) : null}
                {showTasteMatch ? (
                  <NavLink
                    to={`/dashboard/users/${profile.id}/match`}
                    className="border border-teal/25 px-5 py-2.5 text-sm font-semibold text-teal-deep transition hover:bg-teal/5"
                  >
                    Compare taste
                  </NavLink>
                ) : null}
              </div>
            </div>
          ) : null}
        </div>
      </div>
    </header>
  );
}
