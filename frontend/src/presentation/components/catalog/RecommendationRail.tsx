import { NavLink } from 'react-router-dom';
import type { RelatedWork } from '@domain/catalog/types';
import { CoverPoster } from './CoverPoster';

type RecommendationRailProps = {
  items: RelatedWork[];
};

export function RecommendationRail({ items }: RecommendationRailProps) {
  if (!items.length) {
    return (
      <section>
        <h2 className="font-display text-xl font-semibold tracking-tight">You may also like</h2>
        <p className="mt-3 text-sm text-ink/50">Recommendations will appear as the catalog grows.</p>
      </section>
    );
  }

  return (
    <section>
      <h2 className="font-display text-xl font-semibold tracking-tight">You may also like</h2>
      <ul className="-mx-1 mt-4 flex gap-3 overflow-x-auto px-1 pb-2 [scrollbar-width:thin]">
        {items.map((item) => {
          const kind = item.kind === 'MOVIE' ? 'movie' : 'book';
          const to =
            kind === 'movie'
              ? `/dashboard/movies/${item.id}`
              : `/dashboard/books/${item.id}`;

          return (
            <li key={`${item.kind}-${item.id}`} className="w-32 shrink-0 sm:w-36">
              <NavLink to={to} className="group block">
                <CoverPoster
                  src={item.imageUrl}
                  alt={item.title}
                  kind={kind}
                  className="transition group-hover:border-teal/30"
                />
                <p className="mt-2 truncate text-sm font-semibold text-ink group-hover:text-teal-deep">
                  {item.title}
                </p>
                {item.year ? <p className="text-xs text-ink/45">{item.year}</p> : null}
              </NavLink>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
