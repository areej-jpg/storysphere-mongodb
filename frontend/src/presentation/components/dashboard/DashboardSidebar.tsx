import { NavLink } from 'react-router-dom';

const navItems = [
  { to: '/dashboard', label: 'Home', end: true },
  { to: '/dashboard/search', label: 'Search' },
  { to: '/dashboard/profile', label: 'Profile' },
  { to: '/dashboard/watch-parties', label: 'Watch Parties' },
  { to: '/dashboard/library', label: 'Library' },
  { to: '/dashboard/discover', label: 'Discover' },
  { to: '/sphere', label: 'Your Sphere' },
  { to: '/dashboard/settings', label: 'Settings' },
] as const;

type DashboardSidebarProps = {
  onNavigate?: () => void;
};

export function DashboardSidebar({ onNavigate }: DashboardSidebarProps) {
  return (
    <nav className="flex h-full flex-col px-3 py-5" aria-label="Dashboard">
      <ul className="flex flex-col gap-1">
        {navItems.map((item) => (
          <li key={item.to}>
            <NavLink
              to={item.to}
              end={'end' in item ? item.end : false}
              onClick={onNavigate}
              className={({ isActive }) =>
                [
                  'block rounded-md px-3 py-2.5 text-sm font-medium transition hover-lift',
                  isActive
                    ? 'bg-teal/10 text-teal-deep'
                    : 'text-ink/65 hover:bg-ink/5 hover:text-ink',
                ].join(' ')
              }
            >
              {item.label}
            </NavLink>
          </li>
        ))}
      </ul>

      <div className="mt-auto border-t border-ink/8 px-3 pt-4">
        <NavLink
          to="/"
          onClick={onNavigate}
          className="text-sm font-medium text-ink/50 transition hover:text-ink"
        >
          ← Back to site
        </NavLink>
      </div>
    </nav>
  );
}
