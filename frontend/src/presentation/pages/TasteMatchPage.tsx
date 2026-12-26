import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { compareTasteWith } from '@application/usecases/getTasteMatch';
import type { TasteMatch } from '@domain/profile/types';
import { CoverPoster } from '@presentation/components/catalog/CoverPoster';
import { getApiErrorMessage } from '@infrastructure/api/errors';

export function TasteMatchPage() {
  const { userId } = useParams();
  const [match, setMatch] = useState<TasteMatch | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const id = Number(userId);
    if (!Number.isSafeInteger(id) || id <= 0) {
      setError('This profile could not be found.');
      setLoading(false);
      return;
    }
    let cancelled = false;
    compareTasteWith(id)
      .then((result) => {
        if (!cancelled) setMatch(result);
      })
      .catch((err: unknown) => {
        if (!cancelled) setError(getApiErrorMessage(err, 'Could not compare these StorySpheres.'));
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, [userId]);

  if (loading) return <p className="py-12 text-sm text-ink/50">Comparing highly rated stories…</p>;
  if (error || !match) {
    return (
      <div className="py-16 text-center">
        <p role="alert" className="text-sm text-red-700">{error ?? 'No taste comparison is available.'}</p>
        <Link to="/dashboard/discover" className="mt-4 inline-block text-sm font-semibold text-teal">Explore stories</Link>
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-5xl space-y-8 pb-12">
      <header className="rounded-2xl border border-ink/8 bg-gradient-to-br from-teal/[0.09] via-paper to-sand/[0.16] p-6 sm:p-8">
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Taste Match</p>
        <h1 className="mt-2 font-display text-3xl font-semibold tracking-tight text-ink sm:text-4xl">
          Your StorySphere & {match.displayName}&apos;s
        </h1>
        <p className="mt-3 max-w-2xl text-sm leading-relaxed text-ink-soft/75">
          A match compares books and films that both readers rated 4 or 5 stars. Shared titles and genres make the overlap explainable.
        </p>
      </header>

      <section className="grid gap-5 sm:grid-cols-[220px_minmax(0,1fr)]">
        <div
          className="flex min-h-52 flex-col items-center justify-center rounded-2xl border border-teal/15 bg-white/70 p-6 text-center"
          style={{ background: `conic-gradient(#2ec4b6 ${match.matchPercent}%, rgba(31,107,99,.08) 0)` }}
        >
          <div className="flex h-36 w-36 flex-col items-center justify-center rounded-full bg-paper shadow-inner">
            <span className="font-display text-4xl font-semibold text-teal-deep">{match.matchPercent}%</span>
            <span className="text-xs uppercase tracking-wide text-ink/50">taste overlap</span>
          </div>
        </div>
        <div className="rounded-2xl border border-ink/8 bg-white/70 p-6">
          <h2 className="font-display text-xl font-semibold text-ink">What the score means</h2>
          <p className="mt-2 text-sm leading-relaxed text-ink-soft/75">
            The percentage is the Jaccard overlap of each reader&apos;s highly rated books and films: shared titles divided by all distinct highly rated titles between you.
          </p>
          <dl className="mt-5 grid grid-cols-2 gap-4 text-sm">
            <div><dt className="text-ink/45">Your 4–5 star titles</dt><dd className="mt-1 font-semibold text-ink">{match.yourRatedCount}</dd></div>
            <div><dt className="text-ink/45">{match.displayName}&apos;s 4–5 star titles</dt><dd className="mt-1 font-semibold text-ink">{match.theirRatedCount}</dd></div>
          </dl>
          {match.sharedGenres.length > 0 ? (
            <div className="mt-5">
              <h3 className="text-xs font-semibold uppercase tracking-wide text-ink/45">Genres you both enjoy</h3>
              <ul className="mt-2 flex flex-wrap gap-2">
                {match.sharedGenres.map((genre) => (
                  <li key={genre.id} className="rounded-full bg-teal/8 px-3 py-1 text-xs font-medium text-teal-deep">{genre.name}</li>
                ))}
              </ul>
            </div>
          ) : null}
        </div>
      </section>

      <section>
        <h2 className="font-display text-2xl font-semibold text-ink">Stories in both spheres</h2>
        {match.sharedWorks.length === 0 ? (
          <p className="mt-4 rounded-xl border border-dashed border-ink/15 p-6 text-sm text-ink/55">
            There are no shared 4–5 star titles yet. Rate more stories to make this comparison more meaningful.
          </p>
        ) : (
          <ul className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {match.sharedWorks.map((work) => {
              const isMovie = work.kind.toUpperCase() === 'MOVIE';
              const href = isMovie ? `/dashboard/movies/${work.id}` : `/dashboard/books/${work.id}`;
              return (
                <li key={`${work.kind}-${work.id}`} className="flex gap-4 rounded-xl border border-ink/8 bg-white/70 p-4">
                  <Link to={href} className="w-20 shrink-0">
                    <CoverPoster src={work.imageUrl} alt={work.title} kind={isMovie ? 'movie' : 'book'} className="h-28 w-20" />
                  </Link>
                  <div className="min-w-0 self-center">
                    <Link to={href} className="font-semibold text-ink hover:text-teal-deep">{work.title}</Link>
                    <p className="mt-1 text-xs uppercase text-ink/45">{isMovie ? 'Film' : 'Book'}{work.year ? ` · ${work.year}` : ''}</p>
                    <p className="mt-3 text-xs text-ink/55">Your ratings</p>
                    <p className="font-semibold text-teal-deep">{work.yourScore} ★ · {work.theirScore} ★</p>
                  </div>
                </li>
              );
            })}
          </ul>
        )}
      </section>
    </div>
  );
}
