import { NavLink } from 'react-router-dom';
import type { SearchHit, SearchPage } from '@domain/search/types';

type SearchCategorySectionProps = {
  title: string;
  page: SearchPage;
  accent: string;
  onPageChange: (page: number) => void;
  loading?: boolean;
};

export function SearchCategorySection({
  title,
  page,
  accent,
  onPageChange,
  loading = false,
}: SearchCategorySectionProps) {
  const hasResults = page.totalElements > 0;
  const canPrev = page.page > 0;
  const canNext = page.totalPages > 0 && page.page < page.totalPages - 1;

  return (
    <section className="rounded-xl border border-ink/8 bg-white/70 p-5">
      <div className="mb-4 flex flex-wrap items-end justify-between gap-3">
        <div>
          <h2 className="font-display text-xl font-semibold tracking-tight text-ink">{title}</h2>
          <p className="mt-1 text-sm text-ink/50">
            {loading ? 'Searching…' : `${page.totalElements} result${page.totalElements === 1 ? '' : 's'}`}
          </p>
        </div>
        {page.totalPages > 1 ? (
          <div className="flex items-center gap-2 text-sm">
            <button
              type="button"
              disabled={!canPrev || loading}
              onClick={() => onPageChange(page.page - 1)}
              className="border border-ink/15 px-3 py-1.5 font-medium text-ink transition enabled:hover:border-teal enabled:hover:text-teal-deep disabled:cursor-not-allowed disabled:opacity-40"
            >
              Previous
            </button>
            <span className="text-ink/50">
              {page.page + 1} / {page.totalPages}
            </span>
            <button
              type="button"
              disabled={!canNext || loading}
              onClick={() => onPageChange(page.page + 1)}
              className="border border-ink/15 px-3 py-1.5 font-medium text-ink transition enabled:hover:border-teal enabled:hover:text-teal-deep disabled:cursor-not-allowed disabled:opacity-40"
            >
              Next
            </button>
          </div>
        ) : null}
      </div>

      {!hasResults && !loading ? (
        <p className="text-sm text-ink/45">No matches in this category.</p>
      ) : (
        <ul className="divide-y divide-ink/8">
          {page.items.map((hit) => (
            <SearchResultRow key={`${hit.category}-${hit.id}`} hit={hit} accent={accent} />
          ))}
        </ul>
      )}
    </section>
  );
}

function detailPath(hit: SearchHit): string | null {
  if (hit.category === 'BOOK') return `/dashboard/books/${hit.id}`;
  if (hit.category === 'MOVIE') return `/dashboard/movies/${hit.id}`;
  return null;
}

function SearchResultRow({ hit, accent }: { hit: SearchHit; accent: string }) {
  const path = detailPath(hit);
  const content = (
    <>
      <span className={`mt-1 h-2.5 w-2.5 shrink-0 rounded-full ${accent}`} aria-hidden="true" />
      <div className="min-w-0 flex-1">
        <p className="truncate font-semibold text-ink group-hover:text-teal-deep">{hit.title}</p>
        <p className="mt-0.5 truncate text-sm text-ink/50">
          {[hit.subtitle, hit.year].filter(Boolean).join(' · ') || hit.category.toLowerCase()}
        </p>
      </div>
    </>
  );

  return (
    <li className="py-3 first:pt-0 last:pb-0">
      {path ? (
        <NavLink to={path} className="group flex items-start gap-3">
          {content}
        </NavLink>
      ) : (
        <div className="flex items-start gap-3">{content}</div>
      )}
    </li>
  );
}
