import type { RatingSummary } from '@domain/catalog/types';

type RatingSummaryCardProps = {
  rating: RatingSummary;
  maxScore?: number;
};

export function RatingSummaryCard({ rating, maxScore = 5 }: RatingSummaryCardProps) {
  const hasRating = rating.count > 0 && rating.average != null;

  return (
    <div className="rounded-xl border border-ink/8 bg-white/80 px-4 py-3">
      <p className="text-xs font-semibold uppercase tracking-wide text-ink/40">Average rating</p>
      {hasRating ? (
        <div className="mt-1 flex items-baseline gap-2">
          <p className="font-display text-3xl font-semibold text-teal-deep">
            {rating.average!.toFixed(1)}
          </p>
          <p className="text-sm text-ink/50">
            / {maxScore} · {rating.count} rating{rating.count === 1 ? '' : 's'}
          </p>
        </div>
      ) : (
        <p className="mt-1 text-sm text-ink/50">No ratings yet</p>
      )}
    </div>
  );
}
