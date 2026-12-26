import { NavLink } from 'react-router-dom';
import type { RecommendationItem } from '@domain/recommendation/types';
import { CoverPoster } from '@presentation/components/catalog/CoverPoster';

type RecommendationRailProps = {
  title: string;
  subtitle?: string;
  items: RecommendationItem[];
  showReason?: boolean;
};

export function PersonalizedRecommendationRail({
  title,
  subtitle,
  items,
  showReason = true,
}: RecommendationRailProps) {
  if (!items.length) {
    return null;
  }

  return (
    <section>
      <h3 className="font-display text-lg font-semibold tracking-tight text-ink">{title}</h3>
      {subtitle ? <p className="mt-1 text-sm text-ink/50">{subtitle}</p> : null}
      <ul className="-mx-1 mt-3 flex gap-3 overflow-x-auto px-1 pb-2 [scrollbar-width:thin]">
        {items.map((item) => {
          const kind = item.kind === 'MOVIE' ? 'movie' : 'book';
          const to =
            kind === 'movie'
              ? `/dashboard/movies/${item.id}`
              : `/dashboard/books/${item.id}`;

          return (
            <li key={`${item.strategy}-${item.kind}-${item.id}`} className="w-32 shrink-0 sm:w-36">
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
                {showReason && item.reason ? (
                  <p className="mt-1 line-clamp-2 text-[11px] leading-snug text-ink/45">
                    {item.reason}
                  </p>
                ) : null}
              </NavLink>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
