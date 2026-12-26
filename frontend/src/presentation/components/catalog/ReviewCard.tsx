import { useState, type FormEvent } from 'react';
import type { ReviewComment, ReviewDetail } from '@domain/review/types';
import { ReviewForm } from './ReviewForm';

type ReviewCardProps = {
  review: ReviewDetail;
  currentUserId: number | null;
  authenticated: boolean;
  onLike: (review: ReviewDetail) => Promise<void>;
  onEdit: (
    review: ReviewDetail,
    values: { title: string; body: string; containsSpoilers: boolean },
  ) => Promise<void>;
  onDelete: (review: ReviewDetail) => Promise<void>;
  onAddComment: (reviewId: number, body: string) => Promise<void>;
  onEditComment: (commentId: number, body: string) => Promise<void>;
  onDeleteComment: (commentId: number) => Promise<void>;
};

function formatWhen(iso: string | null): string {
  if (!iso) return '';
  try {
    return new Date(iso).toLocaleString(undefined, {
      dateStyle: 'medium',
      timeStyle: 'short',
    });
  } catch {
    return iso;
  }
}

export function ReviewCard({
  review,
  currentUserId,
  authenticated,
  onLike,
  onEdit,
  onDelete,
  onAddComment,
  onEditComment,
  onDeleteComment,
}: ReviewCardProps) {
  const isOwner = currentUserId != null && currentUserId === review.userId;
  const [editing, setEditing] = useState(false);
  const [commentBody, setCommentBody] = useState('');
  const [busy, setBusy] = useState(false);

  async function handleLike() {
    if (!authenticated || busy) return;
    setBusy(true);
    try {
      await onLike(review);
    } finally {
      setBusy(false);
    }
  }

  async function handleDelete() {
    if (!window.confirm('Delete this review?')) return;
    await onDelete(review);
  }

  async function handleComment(event: FormEvent) {
    event.preventDefault();
    if (!commentBody.trim()) return;
    setBusy(true);
    try {
      await onAddComment(review.id, commentBody.trim());
      setCommentBody('');
    } finally {
      setBusy(false);
    }
  }

  if (editing) {
    return (
      <ReviewForm
        initialTitle={review.title}
        initialBody={review.body}
        initialSpoilers={review.containsSpoilers}
        submitLabel="Save changes"
        onCancel={() => setEditing(false)}
        onSubmit={async (values) => {
          await onEdit(review, values);
          setEditing(false);
        }}
      />
    );
  }

  return (
    <li className="rounded-xl border border-ink/8 bg-white/70 p-4">
      <div className="flex flex-wrap items-baseline justify-between gap-2">
        <div>
          <p className="font-semibold text-ink">{review.reviewerName}</p>
          <p className="text-xs text-ink/45">{formatWhen(review.createdAt)}</p>
        </div>
        <div className="flex items-center gap-3 text-sm">
          {review.linkedScore != null ? (
            <span className="font-medium text-teal-deep">{review.linkedScore}/5</span>
          ) : null}
          {review.containsSpoilers ? (
            <span className="text-xs font-semibold uppercase tracking-wide text-amber-700">
              Spoilers
            </span>
          ) : null}
        </div>
      </div>

      {review.title ? (
        <p className="mt-2 font-display text-lg font-semibold text-ink">{review.title}</p>
      ) : null}
      <p className="mt-2 text-sm leading-relaxed text-ink-soft/80">{review.body}</p>

      <div className="mt-3 flex flex-wrap items-center gap-3">
        <button
          type="button"
          disabled={!authenticated || busy}
          onClick={() => void handleLike()}
          className={[
            'text-sm font-semibold transition',
            review.likedByMe ? 'text-teal-deep' : 'text-ink/50 hover:text-teal',
            !authenticated ? 'cursor-not-allowed opacity-60' : '',
          ].join(' ')}
        >
          {review.likedByMe ? 'Liked' : 'Like'} · {review.likeCount}
        </button>
        {isOwner ? (
          <>
            <button
              type="button"
              onClick={() => setEditing(true)}
              className="text-sm font-semibold text-ink/55 hover:text-teal"
            >
              Edit
            </button>
            <button
              type="button"
              onClick={() => void handleDelete()}
              className="text-sm font-semibold text-red-700/80 hover:text-red-700"
            >
              Delete
            </button>
          </>
        ) : null}
      </div>

      <div className="mt-4 border-t border-ink/8 pt-3">
        <p className="text-xs font-semibold uppercase tracking-wide text-ink/40">
          Comments · {review.comments.length}
        </p>
        <ul className="mt-2 space-y-2">
          {review.comments.map((comment) => (
            <CommentRow
              key={comment.id}
              comment={comment}
              canManage={currentUserId === comment.userId}
              onEdit={onEditComment}
              onDelete={onDeleteComment}
            />
          ))}
        </ul>
        {authenticated ? (
          <form onSubmit={handleComment} className="mt-3 flex gap-2">
            <input
              value={commentBody}
              onChange={(e) => setCommentBody(e.target.value)}
              placeholder="Add a comment…"
              className="min-w-0 flex-1 rounded-lg border border-ink/15 bg-white px-3 py-2 text-sm outline-none focus:border-teal"
            />
            <button
              type="submit"
              disabled={busy || !commentBody.trim()}
              className="bg-ink/90 px-3 py-2 text-sm font-semibold text-mist disabled:opacity-50"
            >
              Post
            </button>
          </form>
        ) : null}
      </div>
    </li>
  );
}

function CommentRow({
  comment,
  canManage,
  onEdit,
  onDelete,
}: {
  comment: ReviewComment;
  canManage: boolean;
  onEdit: (commentId: number, body: string) => Promise<void>;
  onDelete: (commentId: number) => Promise<void>;
}) {
  const [editing, setEditing] = useState(false);
  const [body, setBody] = useState(comment.body);

  if (editing) {
    return (
      <li className="rounded-lg bg-paper/60 p-2">
        <textarea
          value={body}
          onChange={(e) => setBody(e.target.value)}
          rows={2}
          className="w-full rounded border border-ink/15 px-2 py-1 text-sm outline-none focus:border-teal"
        />
        <div className="mt-1 flex gap-2">
          <button
            type="button"
            className="text-xs font-semibold text-teal"
            onClick={() =>
              void onEdit(comment.id, body).then(() => setEditing(false))
            }
          >
            Save
          </button>
          <button
            type="button"
            className="text-xs font-semibold text-ink/50"
            onClick={() => {
              setBody(comment.body);
              setEditing(false);
            }}
          >
            Cancel
          </button>
        </div>
      </li>
    );
  }

  return (
    <li className="rounded-lg bg-paper/60 px-3 py-2">
      <div className="flex flex-wrap items-baseline justify-between gap-2">
        <p className="text-sm font-semibold text-ink">{comment.authorName}</p>
        <p className="text-xs text-ink/40">{formatWhen(comment.createdAt)}</p>
      </div>
      <p className="mt-1 text-sm text-ink-soft/80">{comment.body}</p>
      {canManage ? (
        <div className="mt-1 flex gap-2">
          <button
            type="button"
            className="text-xs font-semibold text-ink/50 hover:text-teal"
            onClick={() => setEditing(true)}
          >
            Edit
          </button>
          <button
            type="button"
            className="text-xs font-semibold text-red-700/70 hover:text-red-700"
            onClick={() => void onDelete(comment.id)}
          >
            Delete
          </button>
        </div>
      ) : null}
    </li>
  );
}
