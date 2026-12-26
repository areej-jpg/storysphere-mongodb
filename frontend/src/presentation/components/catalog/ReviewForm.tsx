import { useState, type FormEvent } from 'react';

type ReviewFormProps = {
  initialTitle?: string | null;
  initialBody?: string;
  initialSpoilers?: boolean;
  submitLabel: string;
  onSubmit: (values: { title: string; body: string; containsSpoilers: boolean }) => Promise<void>;
  onCancel?: () => void;
};

export function ReviewForm({
  initialTitle = '',
  initialBody = '',
  initialSpoilers = false,
  submitLabel,
  onSubmit,
  onCancel,
}: ReviewFormProps) {
  const [title, setTitle] = useState(initialTitle ?? '');
  const [body, setBody] = useState(initialBody);
  const [containsSpoilers, setContainsSpoilers] = useState(initialSpoilers);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError(null);
    try {
      await onSubmit({ title, body, containsSpoilers });
    } catch {
      setError('Could not save your review.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-3 rounded-xl border border-ink/8 bg-white/80 p-4">
      <label className="block text-sm">
        <span className="font-medium text-ink/70">Title (optional)</span>
        <input
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          maxLength={200}
          className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 text-ink outline-none focus:border-teal"
        />
      </label>
      <label className="block text-sm">
        <span className="font-medium text-ink/70">Review</span>
        <textarea
          required
          value={body}
          onChange={(e) => setBody(e.target.value)}
          rows={4}
          className="mt-1 w-full rounded-lg border border-ink/15 bg-white px-3 py-2 text-ink outline-none focus:border-teal"
        />
      </label>
      <label className="flex items-center gap-2 text-sm text-ink/70">
        <input
          type="checkbox"
          checked={containsSpoilers}
          onChange={(e) => setContainsSpoilers(e.target.checked)}
        />
        Contains spoilers
      </label>
      {error ? <p className="text-sm text-red-700">{error}</p> : null}
      <div className="flex flex-wrap gap-2">
        <button
          type="submit"
          disabled={saving}
          className="bg-teal px-4 py-2 text-sm font-semibold text-mist transition hover:bg-teal-deep disabled:opacity-60"
        >
          {saving ? 'Saving…' : submitLabel}
        </button>
        {onCancel ? (
          <button
            type="button"
            onClick={onCancel}
            className="border border-ink/20 px-4 py-2 text-sm font-semibold text-ink transition hover:bg-ink/5"
          >
            Cancel
          </button>
        ) : null}
      </div>
    </form>
  );
}
