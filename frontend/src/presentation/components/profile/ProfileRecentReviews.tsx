import { NavLink } from 'react-router-dom';
import { CoverPoster } from '@presentation/components/catalog/CoverPoster';
import type { ProfileRecentReview } from '@domain/profile/types';

type ProfileRecentReviewsProps = {
  reviews: ProfileRecentReview[];
};

export function ProfileRecentReviews({ reviews }: ProfileRecentReviewsProps) {
  return (
    <section className="animate-fade-up space-y-4">
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Recent reviews</p>
        <h2 className="mt-1 font-display text-xl font-semibold tracking-tight">Stories and thoughts</h2>
      </div>

      {reviews.length === 0 ? (
        <p className="text-sm text-ink/50">No published reviews yet.</p>
      ) : (
        <ul className="flex gap-4 overflow-x-auto pb-2">
          {reviews.map((review) => {
            const isMovie = review.kind.toUpperCase() === 'MOVIE';
            const to = isMovie
              ? `/dashboard/movies/${review.workId}`
              : `/dashboard/books/${review.workId}`;
            return (
              <li key={review.reviewId} className="w-44 shrink-0 sm:w-52">
                <NavLink to={to} className="group block">
                  <CoverPoster
                    src={review.coverUrl}
                    alt={review.workTitle}
                    kind={isMovie ? 'movie' : 'book'}
                    className="w-full transition group-hover:-translate-y-0.5"
                  />
                  <p className="mt-2 truncate font-semibold text-ink">{review.workTitle}</p>
                  <p className="mt-1 line-clamp-2 text-xs leading-relaxed text-ink/55">
                    {review.title || review.body}
                  </p>
                </NavLink>
              </li>
            );
          })}
        </ul>
      )}
    </section>
  );
}
