import type { ProfileStats } from '@domain/profile/types';

type ProfileStatsStripProps = {
  stats: ProfileStats;
};

const items: { key: keyof ProfileStats; label: string }[] = [
  { key: 'booksRated', label: 'Books rated' },
  { key: 'moviesRated', label: 'Movies rated' },
  { key: 'reviewsWritten', label: 'Reviews' },
  { key: 'listsCount', label: 'Lists' },
  { key: 'followersCount', label: 'Followers' },
  { key: 'followingCount', label: 'Following' },
];

export function ProfileStatsStrip({ stats }: ProfileStatsStripProps) {
  return (
    <section aria-label="Reading and watching statistics" className="animate-fade-up">
      <ul className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-6">
        {items.map((item) => (
          <li key={item.key} className="border-b border-ink/10 pb-3 pt-1">
            <p className="font-display text-2xl font-semibold tracking-tight text-ink">
              {stats[item.key]}
            </p>
            <p className="mt-1 text-xs font-medium uppercase tracking-wide text-ink/45">
              {item.label}
            </p>
          </li>
        ))}
      </ul>
    </section>
  );
}
