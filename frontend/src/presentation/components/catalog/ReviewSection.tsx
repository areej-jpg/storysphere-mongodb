import { useCallback, useEffect, useState } from 'react';
import { NavLink } from 'react-router-dom';
import {
  createReview,
  currentUserId,
  editComment,
  getMyReview,
  isAuthenticated,
  listReviews,
  postComment,
  removeComment,
  removeReview,
  toggleLike,
  updateReview,
} from '@application/usecases/manageReviews';
import type { ReviewDetail } from '@domain/review/types';
import { ReviewCard } from './ReviewCard';
import { ReviewForm } from './ReviewForm';

type ReviewSectionProps = {
  kind: 'book' | 'movie';
  workId: number;
};

export function ReviewSection({ kind, workId }: ReviewSectionProps) {
  const [reviews, setReviews] = useState<ReviewDetail[]>([]);
  const [myReview, setMyReview] = useState<ReviewDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [showForm, setShowForm] = useState(false);
  const authed = isAuthenticated();
  const userId = currentUserId();

  const targetParams = kind === 'book' ? { bookId: workId } : { movieId: workId };

  const reload = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const list = await listReviews(targetParams);
      setReviews(list);
      if (authed) {
        setMyReview(await getMyReview(targetParams));
      } else {
        setMyReview(null);
      }
    } catch {
      setError('Could not load reviews.');
      setReviews([]);
    } finally {
      setLoading(false);
    }
  }, [authed, kind, workId]);

  useEffect(() => {
    void reload();
  }, [reload]);

  function replaceReview(updated: ReviewDetail) {
    setReviews((current) => current.map((item) => (item.id === updated.id ? updated : item)));
    if (myReview?.id === updated.id) setMyReview(updated);
  }

  if (loading) {
    return <p className="text-sm text-ink/50">Loading reviews…</p>;
  }

  return (
    <section>
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h2 className="font-display text-xl font-semibold tracking-tight">Reviews</h2>
          <p className="mt-1 text-sm text-ink/50">
            Shown in chronological order · {reviews.length} review
            {reviews.length === 1 ? '' : 's'}
          </p>
        </div>
        {authed && !myReview && !showForm ? (
          <button
            type="button"
            onClick={() => setShowForm(true)}
            className="bg-teal px-4 py-2 text-sm font-semibold text-mist hover:bg-teal-deep"
          >
            Write a review
          </button>
        ) : null}
        {!authed ? (
          <p className="text-sm text-ink/55">
            <NavLink to="/login" className="font-semibold text-teal hover:text-teal-deep">
              Sign in
            </NavLink>{' '}
            to write, like, or comment.
          </p>
        ) : null}
      </div>

      {error ? <p className="mt-3 text-sm text-red-700">{error}</p> : null}

      {showForm && !myReview ? (
        <div className="mt-4">
          <ReviewForm
            submitLabel="Publish review"
            onCancel={() => setShowForm(false)}
            onSubmit={async (values) => {
              await createReview({
                ...targetParams,
                title: values.title,
                body: values.body,
                containsSpoilers: values.containsSpoilers,
              });
              setShowForm(false);
              await reload();
            }}
          />
        </div>
      ) : null}

      {!reviews.length && !showForm ? (
        <p className="mt-4 text-sm text-ink/50">No reviews yet. Be the first to share your take.</p>
      ) : (
        <ul className="mt-4 space-y-4">
          {reviews.map((review) => (
            <ReviewCard
              key={review.id}
              review={review}
              currentUserId={userId}
              authenticated={authed}
              onLike={async (item) => replaceReview(await toggleLike(item))}
              onEdit={async (item, values) => {
                replaceReview(
                  await updateReview(item.id, {
                    title: values.title,
                    body: values.body,
                    containsSpoilers: values.containsSpoilers,
                  }),
                );
              }}
              onDelete={async (item) => {
                await removeReview(item.id);
                await reload();
              }}
              onAddComment={async (reviewId, body) => {
                const comment = await postComment(reviewId, body);
                setReviews((current) =>
                  current.map((item) =>
                    item.id === reviewId
                      ? { ...item, comments: [...item.comments, comment] }
                      : item,
                  ),
                );
              }}
              onEditComment={async (commentId, body) => {
                const updated = await editComment(commentId, body);
                setReviews((current) =>
                  current.map((item) => ({
                    ...item,
                    comments: item.comments.map((c) => (c.id === commentId ? updated : c)),
                  })),
                );
              }}
              onDeleteComment={async (commentId) => {
                await removeComment(commentId);
                setReviews((current) =>
                  current.map((item) => ({
                    ...item,
                    comments: item.comments.filter((c) => c.id !== commentId),
                  })),
                );
              }}
            />
          ))}
        </ul>
      )}
    </section>
  );
}
