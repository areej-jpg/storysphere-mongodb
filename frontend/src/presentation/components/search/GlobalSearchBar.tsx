import { type FormEvent, useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';

type GlobalSearchBarProps = {
  initialQuery?: string;
  compact?: boolean;
  autoFocus?: boolean;
  className?: string;
  onSubmitExtra?: () => void;
};

export function GlobalSearchBar({
  initialQuery = '',
  compact = false,
  autoFocus = false,
  className = '',
  onSubmitExtra,
}: GlobalSearchBarProps) {
  const navigate = useNavigate();
  const [query, setQuery] = useState(initialQuery);

  useEffect(() => {
    setQuery(initialQuery);
  }, [initialQuery]);

  function handleSubmit(event: FormEvent) {
    event.preventDefault();
    const q = query.trim();
    if (!q) return;
    onSubmitExtra?.();
    navigate(`/dashboard/search?q=${encodeURIComponent(q)}`);
  }

  return (
    <form
      onSubmit={handleSubmit}
      className={[
        'flex items-center gap-2 rounded-md border border-ink/10 bg-white/70 text-ink',
        compact ? 'px-3 py-2' : 'px-3 py-2.5',
        className,
      ].join(' ')}
      role="search"
    >
      <SearchIcon />
      <input
        type="search"
        value={query}
        onChange={(event) => setQuery(event.target.value)}
        placeholder="Search books, movies, authors, directors…"
        className="min-w-0 flex-1 bg-transparent text-sm text-ink outline-none placeholder:text-ink/40"
        aria-label="Global search"
        autoFocus={autoFocus}
      />
      <button
        type="submit"
        className={[
          'shrink-0 font-semibold text-mist transition hover:bg-teal-deep bg-teal',
          compact ? 'rounded px-2.5 py-1 text-xs' : 'rounded px-3 py-1 text-xs',
        ].join(' ')}
      >
        Search
      </button>
    </form>
  );
}

function SearchIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 16 16" fill="none" aria-hidden="true" className="shrink-0 text-ink/45">
      <circle cx="7" cy="7" r="4.5" stroke="currentColor" strokeWidth="1.4" />
      <path d="M10.5 10.5L14 14" stroke="currentColor" strokeWidth="1.4" strokeLinecap="round" />
    </svg>
  );
}
