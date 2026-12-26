import { useEffect, useState } from 'react';
import { NavLink } from 'react-router-dom';
import { getMyRating, isAuthenticated, rateWork } from '@application/usecases/rateWork';
import type { RatingSummary } from '@domain/catalog/types';
import { StarRatingInput } from './StarRatingInput';

type RateWorkPanelProps = {
  kind: 'book' | 'movie';
  workId: number;
  rating: RatingSummary;
  onSummaryChange: (summary: RatingSummary) => void;
};

export function RateWorkPanel({ kind, workId, rating, onSummaryChange }: RateWorkPanelProps) {
  const [authed, setAuthed] = useState(isAuthenticated());
  const [myScore, setMyScore] = useState<number | null>(null);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setAuthed(isAuthenticated());
  }, []);

  useEffect(() => {
    if (!authed) {
      setMyScore(null);
      return;
    }

    let cancelled = false;

    async function loadMine() {
      try {
        const mine = await getMyRating(
          kind === 'book' ? { bookId: workId } : { movieId: workId },
        );
        if (!cancelled) {
          setMyScore(mine?.score ?? null);
          setError(null);
        }
      } catch {
        if (!cancelled) {
          setError('Could not load your rating.');
        }
      }
    }

    void loadMine();
    return () => {
      cancelled = true;
    };
  }, [authed, kind, workId]);

  async function handleRate(score: number) {
    setSaving(true);
    setError(null);
    setMessage(null);
    try {
      const result = await rateWork(
        kind === 'book'
          ? { bookId: workId, movieId: null, score }
          : { bookId: null, movieId: workId, score },
      );
      setMyScore(result.score);
      onSummaryChange(result.summary);
      setMessage(result.created ? 'Rating saved.' : 'Rating updated.');
    } catch {
      setError('Could not save your rating. Please try again.');
    } finally {
      setSaving(false);
    }
  }

  if (!authed) {
    return (
      <div className="rounded-xl border border-ink/8 bg-white/80 px-4 py-3">
        <p className="text-xs font-semibold uppercase tracking-wide text-ink/40">Your rating</p>
        <p className="mt-2 text-sm text-ink/60">
          <NavLink to="/login" className="font-semibold text-teal hover:text-teal-deep">
            Sign in
          </NavLink>{' '}
          to rate this {kind} from 1 to 5 stars.
        </p>
        <p className="mt-2 text-xs text-ink/40">
          Community average:{' '}
          {rating.count > 0 && rating.average != null
            ? `${rating.average.toFixed(1)} / 5 · ${rating.count} ratings`
            : 'none yet'}
        </p>
      </div>
    );
  }

  return (
    <div className="rounded-xl border border-ink/8 bg-white/80 px-4 py-3">
      <StarRatingInput value={myScore} onChange={handleRate} disabled={saving} />
      {message ? <p className="mt-2 text-xs text-teal-deep">{message}</p> : null}
      {error ? <p className="mt-2 text-xs text-red-700">{error}</p> : null}
    </div>
  );
}
