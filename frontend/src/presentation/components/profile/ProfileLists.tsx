import { NavLink } from 'react-router-dom';
import { CoverPoster } from '@presentation/components/catalog/CoverPoster';
import type { LibrarySummary } from '@domain/profile/types';

type ProfileListsProps = {
  lists: LibrarySummary[];
};

export function ProfileLists({ lists }: ProfileListsProps) {
  return (
    <section className="animate-fade-up space-y-4">
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">Custom lists</p>
        <h2 className="mt-1 font-display text-xl font-semibold tracking-tight">Collections</h2>
      </div>

      {lists.length === 0 ? (
        <p className="text-sm text-ink/50">No lists to show.</p>
      ) : (
        <ul className="space-y-4">
          {lists.map((list) => (
            <li
              key={list.id}
              className="rounded-xl border border-ink/8 bg-white/70 px-4 py-4 transition hover:border-teal/25"
            >
              <div className="flex flex-wrap items-baseline justify-between gap-2">
                <h3 className="font-display text-lg font-semibold text-ink">{list.name}</h3>
                <p className="text-xs font-medium uppercase tracking-wide text-ink/40">
                  {list.itemCount} {list.itemCount === 1 ? 'item' : 'items'}
                  {!list.isPublic ? ' · Private' : ''}
                </p>
              </div>
              {list.description ? (
                <p className="mt-1 text-sm text-ink/55">{list.description}</p>
              ) : null}

              {list.previewItems.length > 0 ? (
                <ul className="mt-4 flex gap-2">
                  {list.previewItems.map((item) => {
                    const isMovie = item.kind.toUpperCase() === 'MOVIE';
                    const to = isMovie
                      ? `/dashboard/movies/${item.workId}`
                      : `/dashboard/books/${item.workId}`;
                    return (
                      <li key={`${list.id}-${item.kind}-${item.workId}`}>
                        <NavLink to={to} title={item.title}>
                          <CoverPoster
                            src={item.imageUrl}
                            alt={item.title}
                            kind={isMovie ? 'movie' : 'book'}
                            className="h-20 w-14"
                          />
                        </NavLink>
                      </li>
                    );
                  })}
                </ul>
              ) : null}
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
