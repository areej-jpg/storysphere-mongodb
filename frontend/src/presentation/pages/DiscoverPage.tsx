import { useEffect, useState } from 'react';
import { getDiscoveryFeed } from '@application/usecases/getRecommendations';
import type { RecommendationFeed } from '@domain/recommendation/types';
import { GlobalSearchBar } from '@presentation/components/search/GlobalSearchBar';
import { PersonalizedRecommendationRail } from '@presentation/components/dashboard/PersonalizedRecommendationRail';
import { getApiErrorMessage } from '@infrastructure/api/errors';

export function DiscoverPage() {
  const [feed, setFeed] = useState<RecommendationFeed | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    getDiscoveryFeed()
      .then((result) => {
        if (!cancelled) setFeed(result);
      })
      .catch((err: unknown) => {
        if (!cancelled) setError(getApiErrorMessage(err, 'Could not load discovery picks.'));
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  return (
    <div className="mx-auto max-w-6xl space-y-8 pb-12">
      <header>
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Discover</p>
        <h1 className="mt-2 font-display text-3xl font-semibold tracking-tight text-ink sm:text-4xl">
          Find your next story
        </h1>
        <p className="mt-2 max-w-2xl text-sm leading-relaxed text-ink-soft/75">
          Start with what the StorySphere community is rating, then follow a book across the page-to-screen connections.
        </p>
      </header>

      <GlobalSearchBar className="max-w-2xl" />

      {loading ? <p className="text-sm text-ink/50">Finding community favorites…</p> : null}
      {error ? <p role="alert" className="rounded-lg bg-red-50 px-4 py-3 text-sm text-red-800">{error}</p> : null}
      {feed ? (
        <PersonalizedRecommendationRail
          title="Popular with StorySphere readers"
          subtitle="Highly rated books and films from the shared catalog."
          items={feed.forYou}
          showReason={false}
        />
      ) : null}
      {!loading && feed?.forYou.length === 0 ? (
        <p className="rounded-xl border border-dashed border-ink/15 p-6 text-sm text-ink/55">
          There are no community ratings yet. Explore the catalog and leave the first one.
        </p>
      ) : null}
      <section className="rounded-2xl border border-ink/8 bg-gradient-to-br from-teal/[0.08] to-sand/[0.12] p-6">
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Across page & screen</p>
        <h2 className="mt-2 font-display text-xl font-semibold text-ink">Follow an adaptation</h2>
        <p className="mt-2 max-w-2xl text-sm leading-relaxed text-ink-soft/75">
          Open a book or film to see its connected adaptation, compare ratings, and read what the community noticed in each telling.
        </p>
      </section>
    </div>
  );
}
