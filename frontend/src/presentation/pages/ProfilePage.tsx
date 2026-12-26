import { useCallback, useEffect, useState } from 'react';
import { NavLink, useParams } from 'react-router-dom';
import {
  followProfile,
  getMyProfile,
  getUserProfile,
  unfollowProfile,
} from '@application/usecases/getUserProfile';
import { isAuthenticated } from '@infrastructure/auth/session';
import type { UserProfile } from '@domain/profile/types';
import { ProfileHero } from '@presentation/components/profile/ProfileHero';
import { ProfileStatsStrip } from '@presentation/components/profile/ProfileStatsStrip';
import { ProfileSphereSection } from '@presentation/components/profile/ProfileSphereSection';
import { ProfileRecentReviews } from '@presentation/components/profile/ProfileRecentReviews';
import { ProfileLists } from '@presentation/components/profile/ProfileLists';
import { ProfilePeopleSection } from '@presentation/components/profile/ProfilePeopleSection';
import { ProfileSkeleton } from '@presentation/components/ui/Skeleton';
import { getApiErrorMessage } from '@infrastructure/api/errors';

export function ProfilePage() {
  const { userId: userIdParam } = useParams();
  const isMeRoute = !userIdParam;
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [followBusy, setFollowBusy] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      if (isMeRoute) {
        if (!isAuthenticated()) {
          setError('Sign in to view your profile.');
          setProfile(null);
          return;
        }
        setProfile(await getMyProfile());
      } else {
        const id = Number(userIdParam);
        if (!Number.isFinite(id)) {
          setError('Invalid profile.');
          setProfile(null);
          return;
        }
        setProfile(await getUserProfile(id));
      }
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not load this profile.'));
      setProfile(null);
    } finally {
      setLoading(false);
    }
  }, [isMeRoute, userIdParam]);

  useEffect(() => {
    void load();
  }, [load]);

  async function handleFollowToggle() {
    if (!profile || profile.isOwnProfile || !isAuthenticated()) return;
    setFollowBusy(true);
    try {
      const next = profile.isFollowing
        ? await unfollowProfile(profile.id)
        : await followProfile(profile.id);
      setProfile(next);
    } catch (err) {
      setError(getApiErrorMessage(err, 'Could not update follow status.'));
    } finally {
      setFollowBusy(false);
    }
  }

  if (loading) {
    return <ProfileSkeleton />;
  }

  if (error && !profile) {
    return (
      <div className="py-16 text-center">
        <p className="text-sm text-ink/60">{error}</p>
        {isMeRoute && !isAuthenticated() ? (
          <NavLink to="/login" className="mt-4 inline-block text-sm font-semibold text-teal">
            Log in →
          </NavLink>
        ) : null}
      </div>
    );
  }

  if (!profile) return null;

  const displayName = profile.displayName || profile.username;

  return (
    <div className="mx-auto max-w-5xl space-y-10 pb-12">
      {error ? <p className="text-sm text-red-700">{error}</p> : null}

      <ProfileHero
        profile={profile}
        followBusy={followBusy}
        showTasteMatch={!profile.isOwnProfile && isAuthenticated()}
        onFollowToggle={
          !profile.isOwnProfile && isAuthenticated() ? handleFollowToggle : undefined
        }
      />

      <ProfileStatsStrip stats={profile.stats} />

      <div className="grid gap-10 lg:grid-cols-[minmax(0,1.15fr)_minmax(0,0.85fr)]">
        <div className="space-y-10">
          <ProfileSphereSection displayName={displayName} nodes={profile.sphereNodes} />
          <ProfileRecentReviews reviews={profile.recentReviews} />
        </div>
        <div className="space-y-10">
          <ProfileLists lists={profile.lists} />
          <ProfilePeopleSection
            eyebrow="Social"
            title="Followers"
            people={profile.followers}
          />
          <ProfilePeopleSection
            eyebrow="Social"
            title="Following"
            people={profile.following}
          />
        </div>
      </div>
    </div>
  );
}
