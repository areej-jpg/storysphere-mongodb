import { useEffect, useState } from 'react';
import { NavLink } from 'react-router-dom';
import {
  getRecommendations,
  isAuthenticated,
} from '@application/usecases/getRecommendations';
import type { RecommendationFeed } from '@domain/recommendation/types';
import { PersonalizedRecommendationRail } from './PersonalizedRecommendationRail';

export function Recommendations() {
  const [authed, setAuthed] = useState(isAuthenticated());
  const [feed, setFeed] = useState<RecommendationFeed | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setAuthed(isAuthenticated());
  }, []);

  useEffect(() => {
    if (!authed) {
      setFeed(null);
      return;
    }

    let cancelled = false;

    async function load() {
      setLoading(true);
      setError(null);
      try {
        const data = await getRecommendations();
        if (!cancelled) setFeed(data);
      } catch {
        if (!cancelled) {
          setError('Could not load recommendations.');
          setFeed(null);
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    void load();
    return () => {
      cancelled = true;
    };
  }, [authed]);

  const hasAny =
    feed &&
    (feed.forYou.length > 0 ||
      feed.byGenre.length > 0 ||
      feed.byAuthors.length > 0 ||
      feed.byDirectors.length > 0 ||
      feed.fromSimilarUsers.length > 0);

  return (
    <section className="animate-fade-up delay-2 space-y-6">
      <div>
        <h2 className="font-display text-xl font-semibold tracking-tight sm:text-2xl">
          Recommendations
        </h2>
        <p className="mt-2 text-sm text-ink-soft/70">
          Picks shaped by genres you rate, authors and directors you love, and people with similar taste.
        </p>
      </div>

      {!authed ? (
        <div className="rounded-xl border border-dashed border-ink/15 bg-mist/40 px-5 py-8 text-center">
          <p className="font-display text-lg font-semibold text-ink">Sign in for personal picks</p>
          <p className="mx-auto mt-2 max-w-sm text-sm leading-relaxed text-ink/55">
            Rate a few books and films, then we will surface neighbors you are likely to care about.
          </p>
          <NavLink
            to="/login"
            className="mt-4 inline-block bg-teal px-4 py-2 text-sm font-semibold text-mist hover:bg-teal-deep"
          >
            Sign in
          </NavLink>
        </div>
      ) : null}

      {authed && loading ? (
        <p className="text-sm text-ink/50">Building your recommendations…</p>
      ) : null}

      {authed && error ? <p className="text-sm text-red-700">{error}</p> : null}

      {authed && !loading && !hasAny ? (
        <div className="rounded-xl border border-dashed border-ink/15 bg-mist/40 px-5 py-8 text-center">
          <p className="font-display text-lg font-semibold text-ink">Rate a few titles</p>
          <p className="mx-auto mt-2 max-w-sm text-sm leading-relaxed text-ink/55">
            Your taste profile is still thin. Score books and movies 4–5 stars to unlock richer picks.
          </p>
          <NavLink
            to="/dashboard/search"
            className="mt-4 inline-block text-sm font-semibold text-teal hover:text-teal-deep"
          >
            Browse the catalog
          </NavLink>
        </div>
      ) : null}

      {feed ? (
        <div className="space-y-8">
          <PersonalizedRecommendationRail
            title="For you"
            subtitle="A blend of genre, creators, and similar readers"
            items={feed.forYou}
          />
          <PersonalizedRecommendationRail
            title="Because of genres you like"
            items={feed.byGenre}
          />
          <PersonalizedRecommendationRail
            title="More from authors you love"
            items={feed.byAuthors}
          />
          <PersonalizedRecommendationRail
            title="More from directors you love"
            items={feed.byDirectors}
          />
          <PersonalizedRecommendationRail
            title="People like you also enjoyed"
            items={feed.fromSimilarUsers}
          />
        </div>
      ) : null}
    </section>
  );
}
