import { NavLink } from 'react-router-dom';
import type { ProfileUser } from '@domain/profile/types';

type ProfilePeopleSectionProps = {
  title: string;
  eyebrow: string;
  people: ProfileUser[];
};

export function ProfilePeopleSection({ title, eyebrow, people }: ProfilePeopleSectionProps) {
  return (
    <section className="animate-fade-up space-y-4">
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal">{eyebrow}</p>
        <h2 className="mt-1 font-display text-xl font-semibold tracking-tight">{title}</h2>
      </div>

      {people.length === 0 ? (
        <p className="text-sm text-ink/50">Nobody here yet.</p>
      ) : (
        <ul className="grid grid-cols-2 gap-3 sm:grid-cols-3">
          {people.map((person) => {
            const name = person.displayName || person.username;
            const initial = name.charAt(0).toUpperCase();
            return (
              <li key={person.id}>
                <NavLink
                  to={`/dashboard/users/${person.id}`}
                  className="flex items-center gap-3 rounded-xl border border-ink/8 bg-white/70 px-3 py-3 transition hover:border-teal/30 hover:bg-white"
                >
                  <div className="h-10 w-10 shrink-0 overflow-hidden rounded-full bg-teal/15">
                    {person.avatarUrl ? (
                      <img src={person.avatarUrl} alt="" className="h-full w-full object-cover" />
                    ) : (
                      <div className="flex h-full w-full items-center justify-center text-sm font-semibold text-teal-deep">
                        {initial}
                      </div>
                    )}
                  </div>
                  <div className="min-w-0">
                    <p className="truncate text-sm font-semibold text-ink">{name}</p>
                    <p className="truncate text-xs text-ink/45">@{person.username}</p>
                  </div>
                </NavLink>
              </li>
            );
          })}
        </ul>
      )}
    </section>
  );
}
