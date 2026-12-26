import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getMyProfile } from '@application/usecases/getUserProfile';
import type { UserProfile } from '@domain/profile/types';
import { isAuthenticated, currentDisplayName } from '@infrastructure/auth/session';
import { getApiErrorMessage } from '@infrastructure/api/errors';
import { WelcomeSection } from '@presentation/components/dashboard/WelcomeSection';
import { Recommendations } from '@presentation/components/dashboard/Recommendations';
import { StorySpherePreview } from '@presentation/components/dashboard/StorySpherePreview';
import { ProfileRecentReviews } from '@presentation/components/profile/ProfileRecentReviews';
import { ProfileLists } from '@presentation/components/profile/ProfileLists';

export function DashboardPage() {
  const authenticated = isAuthenticated();
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(authenticated);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!authenticated) return;
    let cancelled = false;
    getMyProfile()
      .then((result) => {
        if (!cancelled) setProfile(result);
      })
      .catch((err: unknown) => {
        if (!cancelled) setError(getApiErrorMessage(err, 'Could not load your dashboard.'));
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [authenticated]);

  return (
    <div className="space-y-10 pb-10 lg:space-y-12">
      <WelcomeSection displayName={profile?.displayName || currentDisplayName() || 'Reader'} />
      {error ? <p role="alert" className="rounded-lg bg-red-50 px-4 py-3 text-sm text-red-800">{error}</p> : null}

      <div className="grid gap-10 lg:grid-cols-[minmax(0,1.15fr)_minmax(0,0.85fr)] lg:gap-8 xl:gap-10">
        <div className="space-y-10 lg:space-y-12">
          {authenticated && profile ? (
            <>
              <ProfileRecentReviews reviews={profile.recentReviews} />
              <ProfileLists lists={profile.lists} />
              <Link to="/dashboard/library" className="inline-block text-sm font-semibold text-teal hover:text-teal-deep">
                Manage your libraries →
              </Link>
            </>
          ) : (
            <section className="rounded-2xl border border-dashed border-ink/15 bg-white/50 p-6">
              <h2 className="font-display text-xl font-semibold text-ink">Your reading life, in one place</h2>
              <p className="mt-2 text-sm text-ink/55">Sign in to save reviews, create libraries, and build a personal StorySphere.</p>
              <Link to="/login" className="mt-4 inline-block text-sm font-semibold text-teal hover:text-teal-deep">Sign in →</Link>
            </section>
          )}
        </div>

        <div className="space-y-10 lg:space-y-12">
          <StorySpherePreview
            nodes={profile?.sphereNodes ?? []}
            authenticated={authenticated}
            loading={loading}
          />
          <Recommendations />
        </div>
      </div>
    </div>
  );
}
