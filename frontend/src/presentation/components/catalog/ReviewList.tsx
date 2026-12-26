import type { Review } from '@domain/catalog/types';

type ReviewListProps = {
  reviews: Review[];
};

export function ReviewList({ reviews }: ReviewListProps) {
  if (!reviews.length) {
    return (
      <section>
        <h2 className="font-display text-xl font-semibold tracking-tight">Reviews</h2>
        <p className="mt-3 text-sm text-ink/50">No reviews yet.</p>
      </section>
    );
  }

  return (
    <section>
      <h2 className="font-display text-xl font-semibold tracking-tight">Reviews</h2>
      <ul className="mt-4 space-y-4">
        {reviews.map((review) => (
          <li key={review.id} className="rounded-xl border border-ink/8 bg-white/70 p-4">
            <div className="flex flex-wrap items-baseline justify-between gap-2">
              <p className="font-semibold text-ink">{review.reviewerName}</p>
              {review.linkedScore != null ? (
                <span className="text-sm font-medium text-teal-deep">
                  {review.linkedScore}/5
                </span>
              ) : null}
            </div>
            {review.title ? (
              <p className="mt-1 font-display text-lg font-semibold text-ink">{review.title}</p>
            ) : null}
            <p className="mt-2 text-sm leading-relaxed text-ink-soft/80">{review.body}</p>
          </li>
        ))}
      </ul>
    </section>
  );
}
