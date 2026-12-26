import { NavLink } from 'react-router-dom';
import type { Adaptation } from '@domain/catalog/types';
import { CoverPoster } from './CoverPoster';

type AdaptationLinksProps = {
  adaptations: Adaptation[];
  currentKind: 'book' | 'movie';
};

function formatType(type: string) {
  return type.replaceAll('_', ' ');
}

export function AdaptationLinks({ adaptations, currentKind }: AdaptationLinksProps) {
  if (!adaptations.length) {
    return null;
  }

  const heading = currentKind === 'book' ? 'Film adaptations' : 'Based on the book';
  const support =
    currentKind === 'book'
      ? 'Jump to the screen version of this story.'
      : 'Read the source that inspired this film.';

  return (
    <section className="rounded-2xl border border-ink/8 glass px-5 py-6 sm:px-6">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">
            Story bridge
          </p>
          <h2 className="mt-1 font-display text-xl font-semibold tracking-tight sm:text-2xl">
            {heading}
          </h2>
          <p className="mt-1 max-w-xl text-sm text-ink/55">{support}</p>
        </div>
      </div>

      <ul className="mt-5 space-y-3">
        {adaptations.map((adaptation) => {
          const targetIsMovie = currentKind === 'book';
          const to = targetIsMovie
            ? `/dashboard/movies/${adaptation.movieId}`
            : `/dashboard/books/${adaptation.bookId}`;
          const title = targetIsMovie ? adaptation.movieTitle : adaptation.bookTitle;
          const year = targetIsMovie
            ? adaptation.movieYear ?? adaptation.adaptedYear
            : adaptation.bookYear ?? adaptation.adaptedYear;
          const imageUrl = targetIsMovie ? adaptation.moviePosterUrl : adaptation.bookCoverUrl;
          const targetKind = targetIsMovie ? 'movie' : 'book';
          const cta = targetIsMovie ? 'Watch the film' : 'Read the book';

          return (
            <li key={adaptation.id}>
              <NavLink
                to={to}
                className="group hover-lift flex items-center gap-4 rounded-xl border border-ink/8 bg-paper/80 px-3 py-3 transition hover:border-teal/35 sm:px-4"
              >
                <CoverPoster
                  src={imageUrl}
                  alt={title}
                  kind={targetKind}
                  className="h-20 w-14 shrink-0 sm:h-24 sm:w-16"
                />
                <div className="min-w-0 flex-1">
                  <p className="text-xs font-semibold uppercase tracking-wide text-ink/40">
                    {formatType(adaptation.adaptationType)}
                    {year != null ? ` · ${year}` : ''}
                  </p>
                  <p className="mt-1 truncate font-display text-lg font-semibold text-ink">
                    {title}
                  </p>
                  {adaptation.fidelityNotes ? (
                    <p className="mt-1 line-clamp-2 text-sm text-ink/55">
                      {adaptation.fidelityNotes}
                    </p>
                  ) : null}
                </div>
                <span className="hidden shrink-0 text-sm font-semibold text-teal transition group-hover:translate-x-0.5 sm:inline">
                  {cta} →
                </span>
              </NavLink>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
